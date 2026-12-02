package com.eventhub.eventhub.service;

import com.eventhub.eventhub.model.Booking;
import com.eventhub.eventhub.model.Payment;
import com.eventhub.eventhub.model.enums.PaymentMethod;

/**
 * Payment processing contract.
 *
 * // OOAD: Polymorphism & Realization (PaymentService <|.. SimulatedPaymentGateway)
 * // OOAD: Single Responsibility Principle (SRP)
 */
public interface PaymentService {

    Payment processPayment(Booking booking, double amount, PaymentMethod method);
}
