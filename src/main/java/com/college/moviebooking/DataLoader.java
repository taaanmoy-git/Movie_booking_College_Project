package com.college.moviebooking;

import com.college.moviebooking.model.Movie;
import com.college.moviebooking.model.Role;
import com.college.moviebooking.model.User;
import com.college.moviebooking.repository.MovieRepository;
import com.college.moviebooking.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

// Adds the 5 movies and one admin user when the database is empty.
@Component
public class DataLoader implements CommandLineRunner {

    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public DataLoader(MovieRepository movieRepository, UserRepository userRepository) {
        this.movieRepository = movieRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        if (movieRepository.count() == 0) {
            movieRepository.save(new Movie("Space Adventure", "English"));
            movieRepository.save(new Movie("Love in Paris", "English"));
            movieRepository.save(new Movie("Mystery Night", "Hindi"));
            movieRepository.save(new Movie("Comedy Express", "Hindi"));
            movieRepository.save(new Movie("Action Hero", "Bengali"));
        }
        if (userRepository.findByEmail("admin@movie.com").isEmpty()) {
            // admin
            User admin = new User();
            admin.setName("admin");
            admin.setEmail("admin@movie.com");
            admin.setPassword(encoder.encode("admin"));
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);

            //user1
            User user1 = new User();
            admin.setName("Tanmoy Saha");
            admin.setEmail("tanmoy@movie.com");
            admin.setPassword(encoder.encode("tanmoy"));
            admin.setRole(Role.USER);
            userRepository.save(user1);
        }
    }
}
