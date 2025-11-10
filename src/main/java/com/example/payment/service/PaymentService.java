package com.example.payment.service;

import com.example.payment.model.PaymentTransaction;
import com.example.payment.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentTransactionRepository repository;

    public PaymentTransaction initiatePayment(String tenantId, UUID dealerId, BigDecimal amount,
                                              PaymentTransaction.PaymentMethod method, String idempotencyKey) {

        return repository.findByRequestIdAndTenantId(idempotencyKey, tenantId)
                .orElseGet(() -> {
                    PaymentTransaction tx = PaymentTransaction.builder()
                            .tenantId(tenantId)
                            .dealerId(dealerId)
                            .amount(amount)
                            .method(method)
                            .status(PaymentTransaction.PaymentStatus.PENDING)
                            .requestId(idempotencyKey)
                            .build();
                    return repository.save(tx);
                });
    }

    public PaymentTransaction getPayment(String tenantId, UUID id) {
        return repository.findById(id)
                .filter(tx -> tx.getTenantId().equals(tenantId))
                .orElseThrow(() -> new RuntimeException("Transaction not found or forbidden"));
    }

    public void markPaymentSuccess(PaymentTransaction tx) {
        tx.setStatus(PaymentTransaction.PaymentStatus.SUCCESS);
        repository.save(tx);
    }
}
