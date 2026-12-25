package com.hybridpayment.payment.controller;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.hybridpayment.payment.dto.PaymentRequest;
import com.hybridpayment.payment.dto.PaymentResponse;
import com.hybridpayment.payment.mappers.PaymentMapper;
import com.hybridpayment.payment.service.IPaymentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final IPaymentService paymentService;
    private final PaymentMapper paymentMapper;

    public PaymentController(IPaymentService paymentService, PaymentMapper paymentMapper) {
        this.paymentService = paymentService;
        this.paymentMapper = paymentMapper;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentMapper.toResponse(
            paymentService.createPayment(paymentMapper.toEntity(request))
        );
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
            .path("/{paymentReferenceId}")
            .buildAndExpand(response.paymentReferenceId())
            .toUri();

        return ResponseEntity.created(location).body(response);
    }

    
}
