package com.eventhub.eventhub.dto;

import com.eventhub.eventhub.model.enums.PaymentMethod;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Request payload for creating an individual or group booking using Attendee UIDs.
 */
public class BookingRequest {

    @NotNull(message = "Event ID is required.")
    private Long eventId;

    @Min(value = 1, message = "Seat count must be at least 1.")
    private int seatCount;

    private List<String> additionalUids = new ArrayList<>();

    @NotNull(message = "Payment method is required.")
    private PaymentMethod paymentMethod;

    private String paymentReference;

    private String cardExpiry;

    private String cardCvv;

    public BookingRequest() {
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public int getSeatCount() {
        return seatCount;
    }

    public void setSeatCount(int seatCount) {
        this.seatCount = seatCount;
    }

    public List<String> getAdditionalUids() {
        return additionalUids;
    }

    public void setAdditionalUids(List<String> additionalUids) {
        this.additionalUids = additionalUids;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public String getCardExpiry() {
        return cardExpiry;
    }

    public void setCardExpiry(String cardExpiry) {
        this.cardExpiry = cardExpiry;
    }

    public String getCardCvv() {
        return cardCvv;
    }

    public void setCardCvv(String cardCvv) {
        this.cardCvv = cardCvv;
    }
}
