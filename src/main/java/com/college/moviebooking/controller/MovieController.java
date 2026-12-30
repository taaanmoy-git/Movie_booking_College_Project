package com.college.moviebooking.controller;

import com.college.moviebooking.model.Movie;
import com.college.moviebooking.repository.MovieRepository;
import com.college.moviebooking.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

    private final MovieRepository movieRepository;
    private final BookingService bookingService;

    public MovieController(MovieRepository movieRepository, BookingService bookingService) {
        this.movieRepository = movieRepository;
        this.bookingService = bookingService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Movie> getMovieById(@PathVariable("id") Long movieId) {

        Movie data = movieRepository.findById(movieId)
                .orElseThrow(() -> new IllegalArgumentException("Movie not found by id"+ movieId));
        return ResponseEntity.ok(data);
    }
    @GetMapping
    public ResponseEntity<List<Movie>> getAllMovies() {
        return ResponseEntity.ok(movieRepository.findAll());
    }

    @GetMapping("/{id}/seats")
    public ResponseEntity<List<Map<String, Object>>> getSeats(@PathVariable("id") Long movieId) {
        return ResponseEntity.ok(bookingService.getSeats(movieId));
    }
}
