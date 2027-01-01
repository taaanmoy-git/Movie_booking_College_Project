package com.college.moviebooking.controller;

import com.college.moviebooking.dto.BookingCancellationAuditDTO;
import com.college.moviebooking.dto.BookingRequestDTO;
import com.college.moviebooking.model.Booking;
import com.college.moviebooking.model.BookingCancellationAudit;
import com.college.moviebooking.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<List<Booking>> book(@RequestBody BookingRequestDTO request) {
        List<Booking> data = bookingService.book(request.userId, request.movieId, request.seatNos);
        return new ResponseEntity<>(data, HttpStatus.OK);
    }

    @GetMapping("/bookings/user/{userId}")
    public ResponseEntity<List<Booking>> myBookings(@PathVariable Long userId) {
        return ResponseEntity.ok(bookingService.getUserBookings(userId)) ;
    }

    @DeleteMapping("/bookings/{id}")
    public ResponseEntity<Map<String, String>> cancel(@PathVariable("id") Long bookingId, @RequestParam Long userId) {
        bookingService.cancel(bookingId, userId);
        return ResponseEntity.ok(Map.of("message", "Booking cancelled"));
    }

    @GetMapping("/admin/allbookings")
    public ResponseEntity<List<Booking>> allBookings(@RequestParam Long adminId) {
        return new ResponseEntity<>(bookingService.getAllBookings(adminId), HttpStatus.OK);
    }

    @GetMapping("/admin/allcanceledbookings")
    public ResponseEntity<List<BookingCancellationAuditDTO>> allCanceledBookings(@RequestParam Long adminId) {
        return new ResponseEntity<>(bookingService.getAllCanceledBookings(adminId),HttpStatus.OK);
    }
}
