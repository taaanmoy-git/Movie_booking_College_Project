package com.college.moviebooking.model;

import jakarta.persistence.*;

/**
 * One booking = one seat of one movie. The unique constraint stops double booking.
 */
@Entity
@Table(name = "bookings",
        uniqueConstraints = @UniqueConstraint(columnNames = {"movie_id", "seat_no"}))
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "booking_id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "movie_id", nullable = false)
    private Movie movie;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "seat_no", nullable = false)
    private int seatNo;

    public Booking() {
    }

    public Booking(Movie movie, User user, int seatNo) {
        this.movie = movie;
        this.user = user;
        this.seatNo = seatNo;
    }

    public Long getId() {
        return id;
    }

    public Movie getMovie() {
        return movie;
    }

    public User getUser() {
        return user;
    }

    public int getSeatNo() {
        return seatNo;
    }
}
