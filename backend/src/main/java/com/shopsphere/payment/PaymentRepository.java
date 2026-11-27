package com.shopsphere.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByTransactionId(String transactionId);

    Optional<Payment> findByOrderId(Long orderId);

    List<Payment> findAllByOrderByCreatedAtDesc();

    List<Payment> findByStatusOrderByCreatedAtDesc(PaymentStatus status);

    boolean existsByOrderId(Long orderId);

    // CUSTOMER: Get payment history
    List<Payment> findByOrderUserIdOrderByCreatedAtDesc(Long userId);

    // CUSTOMER: Get payment by transaction ID and owner
    Optional<Payment> findByTransactionIdAndOrderUserId(
            String transactionId,
            Long userId
    );
}