package com.college.moviebooking.repository;

import com.college.moviebooking.model.BookingAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface BookingAuditRepository extends JpaRepository<BookingAudit, Long> {

    @Query(value = """
            SELECT COUNT(*) FROM information_schema.TRIGGERS
            WHERE TRIGGER_SCHEMA = DATABASE() AND TRIGGER_NAME = :triggerName
            """, nativeQuery = true)
    long checkTrigger(@Param("triggerName") String triggerName );

    @Modifying
    @Transactional
    @Query(value = """
            CREATE TRIGGER trg_booking_canceled
            AFTER DELETE ON bookings
            FOR EACH ROW
            INSERT INTO booking_audit (
                booking_id,
                movie_id,
                user_id,
                seat_no,
                action,
                deleted_at,
                deleted_by
            )
            VALUES (
                OLD.booking_id,
                OLD.movie_id,
                OLD.user_id,
                OLD.seat_no,
                'DELETE',
                CURRENT_TIMESTAMP,
                USER()
            )
            """, nativeQuery = true)
    void createBookingTrigger();
}