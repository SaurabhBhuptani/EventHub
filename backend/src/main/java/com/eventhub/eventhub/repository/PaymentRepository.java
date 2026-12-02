package com.eventhub.eventhub.repository;

import com.eventhub.eventhub.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    boolean existsByTransactionId(String transactionId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.booking.event.id = :eventId AND p.status = 'SUCCESS'")
    double sumCollectedRevenueByEventId(@Param("eventId") Long eventId);
}
