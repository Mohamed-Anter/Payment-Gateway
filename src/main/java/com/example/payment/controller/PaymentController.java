package com.example.payment.controller;

import com.example.payment.model.PaymentTransaction;
import com.example.payment.service.PaymentService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;

    @PostMapping("/initiate")
    public ResponseEntity<PaymentTransaction> initiate(
            @RequestHeader(value = "X-Tenant-Id", required = false) String tenantId,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @RequestBody InitiateRequest request) {

        if (tenantId == null) return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        if (idempotencyKey == null) return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

        PaymentTransaction tx = service.initiatePayment(
                tenantId,
                request.getDealerId(),
                request.getAmount(),
                request.getMethod(),
                idempotencyKey
        );
        return ResponseEntity.ok(tx);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentTransaction> status(
            @RequestHeader(value = "X-Tenant-Id", required = false) String tenantId,
            @PathVariable UUID id) {

        if (tenantId == null) return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

        try {
            PaymentTransaction tx = service.getPayment(tenantId, id);
            return ResponseEntity.ok(tx);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
    }

    @Data
    public static class InitiateRequest {
        private UUID dealerId;
        private BigDecimal amount;
        private PaymentTransaction.PaymentMethod method;
    }
}
