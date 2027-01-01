package com.college.moviebooking.model;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.time.LocalDateTime;

/**
 * Stores deleted booking details for auditing purposes.
 * Records are automatically inserted by the database trigger.
 */
@Entity
@Table(name = "booking_audit")
public class BookingAudit {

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
    @Check(constraints = "action = 'DELETE'")
    private String action;

    @Column(name = "deleted_at", nullable = false)
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by", nullable = false)
    private String deletedBy;

    public BookingAudit() {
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

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public String getDeletedBy() {
        return deletedBy;
    }
}