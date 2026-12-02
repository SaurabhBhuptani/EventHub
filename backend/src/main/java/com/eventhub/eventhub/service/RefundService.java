package com.eventhub.eventhub.service;

import com.eventhub.eventhub.dto.RefundResponse;
import com.eventhub.eventhub.model.Booking;
import com.eventhub.eventhub.model.Refund;
import com.eventhub.eventhub.model.enums.RefundReason;
import com.eventhub.eventhub.repository.RefundRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Handles refund issuance and attendee refund history queries.
 *
 * // OOAD: Single Responsibility Principle (SRP)
 */
@Service
public class RefundService {

    private final RefundRepository refundRepository;

    public RefundService(RefundRepository refundRepository) {
        this.refundRepository = refundRepository;
    }

    @Transactional
    public Refund issueRefund(Booking booking, int refundPercentage, RefundReason reason) {
        double refundAmount = Math.round(booking.getTotalAmount() * refundPercentage) / 100.0;
        Refund refund = new Refund(
                booking,
                booking.getInitiator(),
                booking.getEvent(),
                booking.getTotalAmount(),
                refundPercentage,
                refundAmount,
                reason
        );
        return refundRepository.save(refund);
    }

    @Transactional(readOnly = true)
    public List<RefundResponse> getAttendeeRefunds(Long attendeeId) {
        return refundRepository.findByAttendeeIdOrderByRefundedAtDesc(attendeeId).stream()
                .map(this::toRefundResponse)
                .toList();
    }

    private RefundResponse toRefundResponse(Refund refund) {
        RefundResponse dto = new RefundResponse();
        dto.setId(refund.getId());
        dto.setBookingId(refund.getBooking().getId());
        dto.setBookingReference(refund.getBooking().getBookingReference());
        dto.setEventId(refund.getEvent().getId());
        dto.setEventTitle(refund.getEvent().getTitle());
        dto.setOriginalAmount(refund.getOriginalAmount());
        dto.setRefundPercentage(refund.getRefundPercentage());
        dto.setRefundAmount(refund.getRefundAmount());
        dto.setReason(refund.getReason());
        dto.setReasonDisplay(refund.getReason() == RefundReason.EVENT_CANCELLED_BY_ORGANIZER
                ? "Event Cancelled by Organizer (100%)"
                : "Booking Cancelled by Attendee");
        dto.setStatus(refund.getStatus());
        dto.setRefundedAt(refund.getRefundedAt());
        return dto;
    }
}
