package com.college.moviebooking.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.time.LocalDateTime;

/**
 * Stores cancelled booking details for auditing purposes.
 * Records are inserted by BookingService during cancellation.
 */
@Entity
@Table(name = "booking_cancellation_audit")
public class BookingCancellationAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "audit_id")
    private Long auditId;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Column(name = "movie_id", nullable = false)
    private Long movieId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "seat_no", nullable = false)
    private int seatNo;

    @Column(name = "action", nullable = false)
    @Check(constraints = "action = 'CANCELLED'")
    private String action;

    @Column(name = "booked_by", nullable = false)
    private String bookedBy;

    @Column(name = "cancelled_at", nullable = false)
    private LocalDateTime cancelledAt;

    @Column(name = "cancelled_by", nullable = false)
    private String cancelledBy;

    // Default constructor required by JPA
    public BookingCancellationAudit() {
    }

    // Parameterized constructor
    public BookingCancellationAudit(Long bookingId,
                                    Long movieId,
                                    Long userId,
                                    int seatNo,
                                    String bookedBy,
                                    String cancelledBy) {

        this.bookingId = bookingId;
        this.movieId = movieId;
        this.userId = userId;
        this.seatNo = seatNo;
        this.action = "CANCELLED";
        this.bookedBy = bookedBy;
        this.cancelledAt = LocalDateTime.now();
        this.cancelledBy = cancelledBy;
    }

    public Long getAuditId() {
        return auditId;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public Long getMovieId() {
        return movieId;
    }

    public Long getUserId() {
        return userId;
    }

    public int getSeatNo() {
        return seatNo;
    }

    public String getAction() {
        return action;
    }

    public String getBookedBy() {
        return bookedBy;
    }

    public LocalDateTime getCancelledAt() {
        return cancelledAt;
    }

    public String getCancelledBy() {
        return cancelledBy;
    }
}