package com.example.payment.scheduler;

import com.example.payment.model.PaymentTransaction;
import com.example.payment.repository.PaymentTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class PaymentCompletionScheduler {

    private final PaymentTransactionRepository repository;

    @Scheduled(fixedRate = 5000)
    public void completePendingPayments() {
        List<PaymentTransaction> pending = repository.findAll().stream()
                .filter(tx -> tx.getStatus() == PaymentTransaction.PaymentStatus.PENDING)
                .toList();

        pending.forEach(tx -> {
            tx.setStatus(PaymentTransaction.PaymentStatus.SUCCESS);
            repository.save(tx);
        });
    }
}
