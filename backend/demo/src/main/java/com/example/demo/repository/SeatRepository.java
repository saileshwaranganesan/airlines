package com.example.demo.repository;

import com.example.demo.entity.Seat;
import com.example.demo.enums.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {
    
    @Query(
        value = """
            SELECT * FROM seats 
            WHERE flight_id = :flightId 
            AND seat_number = :seatNumber
            """,
        nativeQuery = true
    )
    Optional<Seat> findSeatByFlightAndNumber(@Param("flightId") Long flightId, @Param("seatNumber") String seatNumber);
    
    @Query(
        value = """
            SELECT * FROM seats 
            WHERE flight_id = :flightId 
            AND status = 'AVAILABLE'
            """,
        nativeQuery = true
    )
    List<Seat> findAvailableSeatsByFlight(@Param("flightId") Long flightId);
    
    @Query(
        value = """
            SELECT COUNT(*) FROM seats 
            WHERE flight_id = :flightId 
            AND status = 'AVAILABLE'
            """,
        nativeQuery = true
    )
    Long countAvailableSeatsByFlight(@Param("flightId") Long flightId);
    
    @Query(
        value = """
            SELECT * FROM seats 
            WHERE flight_id = :flightId 
            AND status = 'BOOKED'
            """,
        nativeQuery = true
    )
    List<Seat> findBookedSeatsByFlight(@Param("flightId") Long flightId);
    
    @Modifying
    @Transactional
    @Query(
        value = """
            UPDATE seats 
            SET status = :status, locked_until = :lockedUntil
            WHERE id = :seatId
            """,
        nativeQuery = true
    )
    void updateSeatStatus(@Param("seatId") Long seatId, @Param("status") String status, @Param("lockedUntil") LocalDateTime lockedUntil);
    
    @Modifying
    @Transactional
    @Query(
        value = """
            UPDATE seats 
            SET status = 'AVAILABLE', locked_until = NULL
            WHERE flight_id = :flightId 
            AND status = 'LOCKED'
            AND (locked_until IS NULL OR locked_until < NOW())
            """,
        nativeQuery = true
    )
    void releaseLockExpiredSeats(@Param("flightId") Long flightId);
    
    @Query(
        value = """
            SELECT * FROM seats 
            WHERE flight_id = :flightId 
            AND seat_class = :seatClass
            AND status = 'AVAILABLE'
            """,
        nativeQuery = true
    )
    List<Seat> findAvailableSeatsByClass(@Param("flightId") Long flightId, @Param("seatClass") String seatClass);
}
