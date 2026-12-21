package com.college.moviebooking.repository;

import com.college.moviebooking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface
BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByMovieId(Long movieId);

    List<Booking> findByUserId(Long userId);

    boolean existsByMovieIdAndSeatNo(Long movieId, int seatNo);
}
