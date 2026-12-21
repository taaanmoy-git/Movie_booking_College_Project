package com.college.moviebooking.controller;

import com.college.moviebooking.model.Booking;
import com.college.moviebooking.service.BookingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    /** Body: { "userId": 2, "movieId": 1, "seatNos": [3, 4] } */
    @PostMapping("/bookings")
    public List<Booking> book(@RequestBody BookingRequest request) {
        return bookingService.book(request.userId, request.movieId, request.seatNos);
    }

    @GetMapping("/bookings/user/{userId}")
    public List<Booking> myBookings(@PathVariable Long userId) {
        return bookingService.getUserBookings(userId);
    }

    @DeleteMapping("/bookings/{id}")
    public Map<String, String> cancel(@PathVariable Long id, @RequestParam Long userId) {
        bookingService.cancel(id, userId);
        return Map.of("message", "Booking cancelled");
    }

    @GetMapping("/admin/bookings")
    public List<Booking> allBookings(@RequestParam Long adminId) {
        return bookingService.getAllBookings(adminId);
    }

    public static class BookingRequest {
        public Long userId;
        public Long movieId;
        public List<Integer> seatNos;
    }
}
