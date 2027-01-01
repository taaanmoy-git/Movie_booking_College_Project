package com.college.moviebooking.repository;

import com.college.moviebooking.model.BookingCancellationAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingCancellationAuditRepository
        extends JpaRepository<BookingCancellationAudit, Long> {

}