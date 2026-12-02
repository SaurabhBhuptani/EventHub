package com.eventhub.eventhub.service.impl;

import com.eventhub.eventhub.exception.BusinessException;
import com.eventhub.eventhub.model.Booking;
import com.eventhub.eventhub.model.Payment;
import com.eventhub.eventhub.model.enums.PaymentMethod;
import com.eventhub.eventhub.model.enums.PaymentStatus;
import com.eventhub.eventhub.repository.PaymentRepository;
import com.eventhub.eventhub.service.PaymentService;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

/**
 * Simulated payment gateway handling FREE, CARD, and UPI transactions.
 *
 * // OOAD: Polymorphism & Realization (implements PaymentService)
 */
@Service
public class SimulatedPaymentGateway implements PaymentService {

    private static final String ALPHANUM = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final PaymentRepository paymentRepository;

    public SimulatedPaymentGateway(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @Override
    public Payment processPayment(Booking booking, double amount, PaymentMethod method) {
        if (amount < 0) {
            throw new BusinessException("Payment amount cannot be negative.");
        }

        PaymentMethod effectiveMethod = method;
        if (amount == 0.0) {
            effectiveMethod = PaymentMethod.FREE;
        } else if (method == null || method == PaymentMethod.FREE) {
            throw new BusinessException("Paid events require CARD or UPI payment method.");
        }

        String txnId = generateUniqueTransactionId();
        return new Payment(booking, txnId, amount, effectiveMethod, PaymentStatus.SUCCESS);
    }

    private String generateUniqueTransactionId() {
        String candidate;
        do {
            StringBuilder sb = new StringBuilder("TXN-");
            for (int i = 0; i < 6; i++) {
                sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
            }
            candidate = sb.toString();
        } while (paymentRepository.existsByTransactionId(candidate));
        return candidate;
    }
}
