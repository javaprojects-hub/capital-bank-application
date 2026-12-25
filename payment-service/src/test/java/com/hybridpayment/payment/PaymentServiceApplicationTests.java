package com.hybridpayment.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import com.hybridpayment.payment.entity.Payment;
import com.hybridpayment.payment.enums.PaymentStatus;
import com.hybridpayment.payment.exceptions.PaymentNotFoundException;
import com.hybridpayment.payment.repository.PaymentRepository;
import com.hybridpayment.payment.service.impl.PaymentServiceImpl;

class PaymentServiceApplicationTests {

	@Test
	void createPaymentGeneratesReferenceAndInitialStatus() {
		PaymentRepository repository = mock(PaymentRepository.class);
		PaymentServiceImpl service = new PaymentServiceImpl(repository);
		Payment payment = new Payment();
		when(repository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Payment created = service.createPayment(payment);

		assertNotNull(created.getPaymentReferenceId());
		assertEquals(PaymentStatus.CREATED, created.getPaymentStatus());
		verify(repository).save(payment);
	}

	@Test
	void getPaymentByReferenceIdThrowsWhenPaymentDoesNotExist() {
		PaymentRepository repository = mock(PaymentRepository.class);
		PaymentServiceImpl service = new PaymentServiceImpl(repository);
		when(repository.findByPaymentReferenceId("missing")).thenReturn(java.util.Optional.empty());

		assertThrows(
			PaymentNotFoundException.class,
			() -> service.getPaymentByReferenceId("missing")
		);
	}
}
