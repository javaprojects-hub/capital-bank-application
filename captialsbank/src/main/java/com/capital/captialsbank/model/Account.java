package com.capital.captialsbank.model;

import com.capital.captialsbank.constants.AccountStatus;
import com.capital.captialsbank.constants.AccountType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"account_number", "user_id" })
        }
)
@Getter
@Setter
@ToString
@EqualsAndHashCode
@RequiredArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;

    private BigDecimal balance;

    private BigDecimal availableBalance;

    private String currency = "INR";

    @Enumerated(EnumType.STRING)
    private AccountType accountType;

    @Enumerated(EnumType.STRING)
    private AccountStatus accountStatus;

    private LocalDateTime openedAt;
    private LocalDateTime closedAt;

    private String ifscCode;
    private String branchCode;

    private BigDecimal dailyWithdrawalLimit;
    private BigDecimal minimumBalance;

    private LocalDate withdrawalDate;
    private BigDecimal dailyWithdrawnAmount = BigDecimal.ZERO;

    @Column(unique = true)
    private String lastTransactionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
