package com.college.moviebooking.service;

import com.college.moviebooking.dto.BookingCancellationAuditDTO;
import com.college.moviebooking.model.*;
import com.college.moviebooking.repository.BookingCancellationAuditRepository;
import com.college.moviebooking.repository.BookingRepository;
import com.college.moviebooking.repository.MovieRepository;
import com.college.moviebooking.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class BookingService {

    public static final int TOTAL_SEATS = 20;
    private static final Logger log = LoggerFactory.getLogger(BookingService.class);
    private final BookingRepository bookingRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;

    private final BookingCancellationAuditRepository bookingCancellationAuditRepository;

    public BookingService(BookingRepository bookingRepository, MovieRepository movieRepository, UserRepository userRepository, BookingCancellationAuditRepository bookingCancellationAuditRepository) {
        this.bookingRepository = bookingRepository;
        this.movieRepository = movieRepository;
        this.userRepository = userRepository;
        this.bookingCancellationAuditRepository = bookingCancellationAuditRepository;
    }

    /**
     * Returns seats 1..20 of a movie, each marked booked or free.
     */
    public List<Map<String, Object>> getSeats(Long movieId) {
        log.info("inside booking service method getSeats");
        // Validate movie existence
        if (!movieRepository.existsById(movieId)) {
            throw new IllegalArgumentException("Movie not found with ID: " + movieId);
        }
        // Get all booked seat numbers
        Set<Integer> booked = bookingRepository.findByMovieId(movieId).stream().map(Booking::getSeatNo).collect(Collectors.toSet());
        // Generate all seats with booking status
        List<Map<String, Object>> seats = new ArrayList<>();
        for (int i = 1; i <= TOTAL_SEATS; i++) {
            Map<String, Object> seat = new LinkedHashMap<>();
            seat.put("seatNo", i);
            seat.put("booked", booked.contains(i));
            seats.add(seat);
        }
        /* Data Example Inside The List
         * [
         *     {"seatNo": 1, "booked": false},
         *     {"seatNo": 2, "booked": false},
         *     {"seatNo": 3, "booked": true},
         *     {"seatNo": 4, "booked": true},
         *     {"seatNo": 5, "booked": false},
         *     {"seatNo": 6, "booked": false},
         *     {"seatNo": 7, "booked": true}
         * ]
         */
        return seats;
    }

    @Transactional
    public List<Booking> book(Long userId, Long movieId, List<Integer> seatNos) {
        if (seatNos == null || seatNos.isEmpty()) {
            throw new IllegalArgumentException("Select at least one seat");
        }
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        Movie movie = movieRepository.findById(movieId).orElseThrow(() -> new IllegalArgumentException("Movie not found"));

        List<Booking> saved = new ArrayList<>();
        for (int seatNo : new LinkedHashSet<>(seatNos)) {
            if (seatNo < 1 || seatNo > TOTAL_SEATS) {
                throw new IllegalArgumentException("Seat number must be between 1 and " + TOTAL_SEATS);
            }
            if (bookingRepository.existsByMovieIdAndSeatNo(movieId, seatNo)) {
                throw new IllegalArgumentException("Seat " + seatNo + " is already booked");
            }
            try {
                // Booking class data: public Booking(Movie movie, User user, int seatNo)
                saved.add(bookingRepository.saveAndFlush(new Booking(movie, user, seatNo)));
            } catch (DataIntegrityViolationException e) {
                // two users clicked the same seat at the same time
                throw new IllegalArgumentException("Seat " + seatNo + " is already booked");
            }
        }
        return saved;
    }

    public List<Booking> getUserBookings(Long userId) {
        log.info("Fetching bookings for userId: {}", userId);
        // Validate user ID
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        // Check whether the user exists
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("User not found");
        }
        // Retrieve bookings from the database
        List<Booking> bookings = bookingRepository.findByUserId(userId);
        // Check whether bookings exist
        if (bookings.isEmpty()) {
            throw new IllegalArgumentException("No bookings found");
        }
        log.info("Successfully fetched {} bookings for userId: {}", bookings.size(), userId);
        return bookings;
    }

    @Transactional
    public void cancel(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        // Check whether the user exists
        User user = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        // Check whether the user delete only his own booking, exception admin
        if (user.getRole() != Role.ADMIN && !booking.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("You can cancel only your own bookings");
        }
        // Prepare cancellation audit data
        BookingCancellationAudit audit = new BookingCancellationAudit(booking.getId(), booking.getMovie().getId(), booking.getUser().getId(), booking.getSeatNo(),booking.getUser().getName(), "user_id:" + user.getId() + ", name:" + user.getName() + ", role:" + user.getRole());
        bookingRepository.delete(booking);
        // Save cancelled booking details into audit table
        bookingCancellationAuditRepository.save(audit);
    }

    public List<Booking> getAllBookings(Long adminId) {
        User admin = userRepository.findById(adminId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        // Validate admin role using enum comparison
        if (admin.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only admin can view all bookings");
        }
        // Retrieve all booking records from the database
        List<Booking> bookings = bookingRepository.findAll();
        // Check whether bookings exist
        if (bookings.isEmpty()) {
            throw new IllegalArgumentException("No bookings found");
        }
        log.info("Successfully fetched {} bookings for adminId: {}", bookings.size(), adminId);
        return bookings;
    }

    public List<BookingCancellationAuditDTO> getAllCanceledBookings(Long adminId) {
        User admin = userRepository.findById(adminId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        // Validate admin role using enum comparison
        if (admin.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("Only admin can view all cancelled bookings");
        }
        // Retrieve all cancelled booking records from the database
        List<BookingCancellationAudit> bookingCancellationAudits = bookingCancellationAuditRepository.findAll();
        // Check whether cancelled bookings exist
        if (bookingCancellationAudits.isEmpty()) {
            throw new IllegalArgumentException("No cancelled bookings found");
        }
        log.info("Successfully fetched {} cancelled bookings for adminId: {}", bookingCancellationAudits.size(), adminId);
        // Create DTO list
        List<BookingCancellationAuditDTO> result = new ArrayList<>();
        for (BookingCancellationAudit b : bookingCancellationAudits) {
            String movieName = movieRepository.findById(b.getMovieId()).map(Movie::getTitle).orElse(null);
            String userEmail = userRepository.findById(b.getUserId()).map(User::getEmail).orElse(null);

            // Create DTO object
            BookingCancellationAuditDTO dto = new BookingCancellationAuditDTO(b.getAuditId(), b.getBookingId(), movieName, b.getSeatNo(), b.getBookedBy(), userEmail, b.getCancelledAt(), b.getCancelledBy());

            result.add(dto);
        }
        return result;
    }
}
