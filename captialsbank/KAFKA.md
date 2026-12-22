# Account Service Kafka and Outbox Guide

This document describes the Kafka integration implemented in the `account-service`.

## 1. Design overview

The service uses the **Transactional Outbox Pattern**.

When an account or money transaction is committed to MySQL, the service also writes an outbox record in the same database transaction. A scheduled dispatcher later publishes that record to Kafka.

This prevents the two common distributed-system failures:

- Account is created in MySQL but its Kafka event is never sent.
- Kafka event is sent but MySQL transaction later rolls back.

```text
Controller
   |
   v
AccountServiceImpl
   |
   +--> Commit account/balance changes in MySQL
   |
   +--> Insert OutboxEvent in the same transaction
              |
              v
      OutboxDispatcher (scheduled)
              |
              v
      Kafka broker acknowledgement
              |
              v
      Outbox status = PUBLISHED
```

## 2. Kafka topics

| Topic | Event | Partition key | Retention |
|---|---|---|---|
| `account-created` | Account was created | Account number | 7 days |
| `money-deposited` | Money was deposited | Account number | 30 days |
| `money-withdrawn` | Money was withdrawn | Account number | 30 days |
| `account-created.DLT` | Terminal account-event failure | Account number | 365 days |
| `money-deposited.DLT` | Terminal deposit-event failure | Account number | 365 days |
| `money-withdrawn.DLT` | Terminal withdrawal-event failure | Account number | 365 days |

The topic definitions are in [KafkaTopicConfig.java](/D:/banking-service/capital-bank-application/captialsbank/src/main/java/com/capital/captialsbank/config/KafkaTopicConfig.java).

## 3. Partitioning and ordering

All account events use the **account number** as the Kafka partition key.

### Real-time example

For account `CAP21221234567890`:

```text
account-number = Kafka key
CAP21221234567890 -> money-deposited
CAP21221234567890 -> money-withdrawn
```

Kafka sends both records to the same partition. This preserves the order of events for that account.

Do not use a random event ID or database outbox ID as the partition key because events for the same account could arrive out of order.

## 4. Event contracts

### Account created

Topic:

```text
account-created
```

Example payload:

```json
{
  "eventId": "09a4ff3e-9f6c-4df7-a1b4-8a5b85ef30b1",
  "accountNumber": "CAP21221234567890",
  "accountType": "SAVINGS",
  "createdAt": "2026-12-22T13:10:12.979"
}
```

Personal information such as mobile number and email is not included in this event.

### Money deposited

Topic:

```text
money-deposited
```

Example payload:

```json
{
  "eventId": "babbd26d-a15c-4d4a-a5ee-2cc456f2ee12",
  "accountNumber": "CAP21221234567890",
  "amount": 1500.75,
  "availableBalance": 16500.75,
  "status": "Money is deposited successfully",
  "createdAt": "2026-12-22T13:12:30.451"
}
```

The Java event uses `BigDecimal`, not `double`, so money values do not lose decimal precision.

### Money withdrawn

Topic:

```text
money-withdrawn
```

Example payload:

```json
{
  "eventId": "775bca25-c6ef-43da-9e88-0fbc56ee6bd7",
  "accountNumber": "CAP21221234567890",
  "amount": 500.25,
  "availableBalance": 16000.50,
  "status": "Money is withdrawn successfully",
  "createdAt": "2026-12-22T13:15:44.120"
}
```

## 5. Outbox record lifecycle

An [OutboxEvent](/D:/banking-service/capital-bank-application/captialsbank/src/main/java/com/capital/captialsbank/model/OutboxEvent.java) moves through these states:

| State | Meaning |
|---|---|
| `NEW` | Ready or waiting for retry |
| `PROCESSING` | Claimed by one account-service instance |
| `PUBLISHED` | Kafka acknowledgement received |
| `FAILED` | Terminal failure after retry limit |

The claim process sets:

- `PROCESSING`
- `lockedBy`
- `leaseUntil`

The lease is two minutes. If the publishing instance crashes, another instance can reclaim the event after the lease expires.

### Example database row

```text
id                         = 183
eventId                    = babbd26d-a15c-4d4a-a5ee-2cc456f2ee12
aggregateType              = DEPOSIT
aggregateId                = CAP21221234567890
eventType                  = Money-Deposit
topic                      = money-deposited
partitionKey               = CAP21221234567890
eventVersion               = 1
status                     = PUBLISHED
retryCount                 = 0
createdAt                  = 2026-12-22 13:12:30
publishedAt                = 2026-12-22 13:12:31
```

## 6. How publishing works

The [OutboxDispatcher](/D:/banking-service/capital-bank-application/captialsbank/src/main/java/com/capital/captialsbank/service/OutboxDispatcher.java) runs every 1000 milliseconds by default.

For every claimed event it:

1. Reads the JSON payload.
2. Sends it to the persisted Kafka topic.
3. Uses the persisted account number as the Kafka key.
4. Waits up to 30 seconds for acknowledgement.
5. Marks `PUBLISHED` only after successful acknowledgement.
6. Requeues or fails the event if publishing fails.

### Successful real-time flow

```text
13:12:30.100  Deposit committed in MySQL
13:12:30.101  Outbox row inserted with status NEW
13:12:30.500  Dispatcher claims row
13:12:30.501  Kafka receive confirmation returned
13:12:30.502  Outbox row becomes PUBLISHED
```

### Kafka unavailable

```text
13:12:30.100  Deposit committed
13:12:30.101  Outbox row inserted
13:12:31.000  Dispatcher cannot reach Kafka
13:12:31.001  status becomes NEW
13:12:31.002  retryCount increments
13:12:36.000  Dispatcher retries after backoff
```

## 7. Retry policy

The [OutboxUpdateService](/D:/banking-service/capital-bank-application/captialsbank/src/main/java/com/capital/captialsbank/service/OutboxUpdateService.java) uses exponential backoff:

```text
5 seconds
10 seconds
20 seconds
40 seconds
80 seconds
160 seconds
320 seconds
640 seconds
1280 seconds
Max 3600 seconds
```

Retry delays include jitter to prevent a retry storm across service instances.

The event becomes `FAILED` after 10 unsuccessful retry attempts.

Terminal-failure events are published to the matching `.DLT` topic:

- `account-created.DLT`
- `money-deposited.DLT`
- `money-withdrawn.DLT`

## 8. Claiming and concurrency

[OutboxClaimService.java](/D:/banking-service/capital-bank-application/captialsbank/src/main/java/com/capital/captialsbank/service/OutboxClaimService.java) uses:

- `FOR UPDATE SKIP LOCKED`
- A two-minute lease
- A validated batch size between 1 and 500

This allows multiple account-service instances to dispatch events concurrently without processing the same outbox row twice.

The default dispatch batch is 100 events.

## 9. Configuration

Development configuration is in [application-dev.yml](/D:/banking-service/capital-bank-application/captialsbank/src/main/resources/application-dev.yml).

### Environment variables

| Variable | Purpose |
|---|---|
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka broker addresses |
| `KAFKA_SECURITY_PROTOCOL` | PLAINTEXT, SSL, SASL_PLAINTEXT, or SASL_SSL |
| `KAFKA_SASL_MECHANISM` | SASL mechanism |
| `KAFKA_SASL_JAAS_CONFIG` | SASL credentials |
| `KAFKA_SSL_TRUSTSTORE_LOCATION` | TLS truststore |
| `KAFKA_SSL_TRUSTSTORE_PASSWORD` | TLS truststore password |
| `KAFKA_TOPIC_REPLICATION_FACTOR` | Topic replication factor |
| `OUTBOX_BATCH_SIZE` | Dispatcher batch size |
| `OUTBOX_FIXED_DELAY_MS` | Dispatcher interval |

Example development environment:

```powershell
$env:KAFKA_BOOTSTRAP_SERVERS="localhost:9092"
$env:KAFKA_SECURITY_PROTOCOL="PLAINTEXT"
$env:KAFKA_TOPIC_REPLICATION_FACTOR="1"
$env:OUTBOX_BATCH_SIZE="100"
$env:OUTBOX_FIXED_DELAY_MS="1000"
```

Example production environment:

```powershell
$env:KAFKA_BOOTSTRAP_SERVERS="kafka-1:9093,kafka-2:9093,kafka-3:9093"
$env:KAFKA_SECURITY_PROTOCOL="SASL_SSL"
$env:KAFKA_SASL_MECHANISM="SCRAM-SHA-512"
$env:KAFKA_TOPIC_REPLICATION_FACTOR="3"
```

Never place broker passwords in source control or in this document. Supply them through environment variables or a secret manager.

## 10. Producer settings

The producer uses:

- `acks=all`
- Idempotent delivery
- Five maximum in-flight requests
- 120-second delivery timeout
- Thirty-second acknowledgement wait in the outbox publisher
- JSON serialization

These settings prevent message loss for normal broker failures and reduce duplicate delivery.

## 11. Monitoring and operations

Monitor:

- Number of `NEW` events.
- Number of `PROCESSING` events with expired leases.
- Number of `FAILED` events.
- `retryCount` distribution.
- Oldest `NEW` event age.
- Kafka publish latency.
- Kafka broker errors.
- DLT record count.

Useful SQL:

```sql
SELECT status, COUNT(*) AS event_count
FROM outbox_events
GROUP BY status;
```

```sql
SELECT id, event_id, topic, retry_count, last_error, created_at
FROM outbox_events
WHERE status = 'FAILED'
ORDER BY created_at DESC;
```

```sql
SELECT id, event_id, topic, locked_by, lease_until
FROM outbox_events
WHERE status = 'PROCESSING'
  AND lease_until < CURRENT_TIMESTAMP;
```

## 12. Consumer contract

Consumers should:

1. Read `eventId`.
2. Store processed event IDs once successfully handled.
3. Process the event only once semantically.
4. Commit Kafka offsets only after the database operation succeeds.
5. Route malformed or permanently invalid messages to the consumer dead-letter queue.

Kafka delivery may repeat a record after a network timeout. Consumers must therefore remain idempotent.

## 13. Current limitations

The implementation should later be extended with:

- Schema Registry or versioned JSON Schema.
- Kafka producer and outbox metrics.
- Distributed tracing headers.
- Alerting for continuously failing or ageing outbox records.
- A management endpoint or job to replay DLT events.
- Database migration tooling such as Flyway.
- Integration tests using an embedded or Testcontainers Kafka broker.
