package com.college.moviebooking.dto;

import com.college.moviebooking.model.BookingCancellationAudit;

import java.time.LocalDateTime;

public class BookingCancellationAuditDTO {

    private final Long auditId;
    private final Long bookingId;
    private final String movieName;
    private final int seatNo;
    private final String bookedBy;
    private final String userEmail;
    private final LocalDateTime cancelledAt;
    private final String cancelledBy;

    public BookingCancellationAuditDTO(BookingCancellationAudit audit, String movieName, String userEmail) {
        this.auditId = audit.getAuditId();
        this.bookingId = audit.getBookingId();
        this.movieName = movieName;
        this.seatNo = audit.getSeatNo();
        this.bookedBy = audit.getBookedBy();
        this.userEmail = userEmail;
        this.cancelledAt = audit.getCancelledAt();
        this.cancelledBy = audit.getCancelledBy();
    }

    public BookingCancellationAuditDTO(Long auditId, Long bookingId, String movieName, int seatNo, String bookedBy, String userEmail, LocalDateTime cancelledAt, String cancelledBy) {
        this.auditId = auditId;
        this.bookingId = bookingId;
        this.movieName = movieName;
        this.seatNo = seatNo;
        this.bookedBy = bookedBy;
        this.userEmail = userEmail;
        this.cancelledAt = cancelledAt;
        this.cancelledBy = cancelledBy;
    }

    public Long getAuditId() {
        return auditId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public String getMovieName() {
        return movieName;
    }

    public int getSeatNo() {
        return seatNo;
    }

    public String getBookedBy() {
        return bookedBy;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public String getCancelledBy() {
        return cancelledBy;
    }
}