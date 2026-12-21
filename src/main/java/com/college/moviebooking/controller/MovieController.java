package com.college.moviebooking.controller;

import com.college.moviebooking.model.Movie;
import com.college.moviebooking.repository.MovieRepository;
import com.college.moviebooking.service.BookingService;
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

    @GetMapping
    public List<Movie> getMovies() {
        return movieRepository.findAll();
    }

    @GetMapping("/{id}/seats")
    public List<Map<String, Object>> getSeats(@PathVariable Long id) {
        return bookingService.getSeats(id);
    }
}
