package com.example.demo.repository;

import com.example.demo.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    
    @Query(
        value = """
            SELECT * FROM bookings 
            WHERE booking_reference = :reference
            """,
        nativeQuery = true
    )
    Optional<Booking> findByBookingReference(@Param("reference") String reference);
    
    @Query(
        value = """
            SELECT * FROM bookings 
            WHERE passenger_id = :passengerId
            """,
        nativeQuery = true
    )
    List<Booking> findByPassengerId(@Param("passengerId") Long passengerId);
    
    @Query(
        value = """
            SELECT * FROM bookings 
            WHERE flight_id = :flightId 
            AND status = 'CONFIRMED'
            """,
        nativeQuery = true
    )
    List<Booking> findConfirmedBookingsByFlight(@Param("flightId") Long flightId);
    
    @Query(
        value = """
            SELECT COUNT(*) FROM bookings 
            WHERE flight_id = :flightId 
            AND status = 'CONFIRMED'
            """,
        nativeQuery = true
    )
    Long countConfirmedBookingsByFlight(@Param("flightId") Long flightId);
    
    @Modifying
    @Transactional
    @Query(
        value = """
            INSERT INTO bookings 
            (booking_reference, passenger_id, flight_id, seat_id, booking_date, status, fare)
            VALUES (:reference, :passengerId, :flightId, :seatId, NOW(), 'PENDING', :fare)
            """,
        nativeQuery = true
    )
    void createBooking(
        @Param("reference") String reference,
        @Param("passengerId") Long passengerId,
        @Param("flightId") Long flightId,
        @Param("seatId") Long seatId,
        @Param("fare") Double fare
    );
    
    @Modifying
    @Transactional
    @Query(
        value = """
            UPDATE bookings 
            SET status = :status 
            WHERE id = :bookingId
            """,
        nativeQuery = true
    )
    void updateBookingStatus(@Param("bookingId") Long bookingId, @Param("status") String status);
    
    @Modifying
    @Transactional
    @Query(
        value = """
            UPDATE bookings 
            SET status = 'CANCELLED', cancellation_date = NOW(), cancellation_refund = :refund
            WHERE id = :bookingId
            """,
        nativeQuery = true
    )
    void cancelBooking(@Param("bookingId") Long bookingId, @Param("refund") Double refund);
}
