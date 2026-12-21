package com.college.moviebooking.service;

import com.college.moviebooking.model.Booking;
import com.college.moviebooking.model.Movie;
import com.college.moviebooking.model.User;
import com.college.moviebooking.repository.BookingRepository;
import com.college.moviebooking.repository.MovieRepository;
import com.college.moviebooking.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class BookingService {

    public static final int TOTAL_SEATS = 20;

    private final BookingRepository bookingRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository,
                          MovieRepository movieRepository,
                          UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.movieRepository = movieRepository;
        this.userRepository = userRepository;
    }

    /** Returns seats 1..20 of a movie, each marked booked or free. */
    public List<Map<String, Object>> getSeats(Long movieId) {
        Set<Integer> booked = new HashSet<>();
        for (Booking b : bookingRepository.findByMovieId(movieId)) {
            booked.add(b.getSeatNo());
        }
        List<Map<String, Object>> seats = new ArrayList<>();
        for (int i = 1; i <= TOTAL_SEATS; i++) {
            Map<String, Object> seat = new LinkedHashMap<>();
            seat.put("seatNo", i);
            seat.put("booked", booked.contains(i));
            seats.add(seat);
        }
        return seats;
    }

    @Transactional
    public List<Booking> book(Long userId, Long movieId, List<Integer> seatNos) {
        if (seatNos == null || seatNos.isEmpty()) {
            throw new IllegalArgumentException("Select at least one seat");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found"));

        List<Booking> saved = new ArrayList<>();
        for (int seatNo : new LinkedHashSet<>(seatNos)) {
            if (seatNo < 1 || seatNo > TOTAL_SEATS) {
                throw new IllegalArgumentException("Seat number must be between 1 and " + TOTAL_SEATS);
            }
            if (bookingRepository.existsByMovieIdAndSeatNo(movieId, seatNo)) {
                throw new IllegalArgumentException("Seat " + seatNo + " is already booked");
            }
            try {
                saved.add(bookingRepository.saveAndFlush(new Booking(movie, user, seatNo)));
            } catch (DataIntegrityViolationException e) {
                // two users clicked the same seat at the same time
                throw new IllegalArgumentException("Seat " + seatNo + " is already booked");
            }
        }
        return saved;
    }

    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findByUserId(userId);
    }

    public void cancel(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (!booking.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You can cancel only your own bookings");
        }
        bookingRepository.delete(booking);
    }

    public List<Booking> getAllBookings(Long adminId) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!"ADMIN".equals(admin.getRole())) {
            throw new IllegalArgumentException("Only admin can view all bookings");
        }
        return bookingRepository.findAll();
    }
}
