package com.example.demo.repository;

import com.example.demo.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface FlightRepository extends JpaRepository<Flight, Long> {
    
    @Query(
        value = "SELECT * FROM flights WHERE flight_number = :flightNumber",
        nativeQuery = true
    )
    Optional<Flight> findByFlightNumber(@Param("flightNumber") String flightNumber);
    
    @Query(
        value = """
            SELECT * FROM flights 
            WHERE source_city = :source 
            AND destination_city = :destination 
            AND DATE(departure_time) = DATE(:date)
            AND status = 'SCHEDULED'
            """,
        nativeQuery = true
    )
    List<Flight> searchFlights(
        @Param("source") String source,
        @Param("destination") String destination,
        @Param("date") LocalDateTime date
    );
    
    @Query(
        value = "SELECT * FROM flights WHERE status = 'SCHEDULED'",
        nativeQuery = true
    )
    List<Flight> findAllScheduledFlights();
    
    @Query(
        value = "SELECT * FROM flights WHERE id = :id",
        nativeQuery = true
    )
    Optional<Flight> findFlightById(@Param("id") Long id);
    
    @Modifying
    @Transactional
    @Query(
        value = """
            UPDATE flights 
            SET available_seats = available_seats - 1, 
                price_per_seat = CASE 
                    WHEN available_seats <= 2 THEN base_price_per_seat * 1.5
                    WHEN available_seats <= 5 THEN base_price_per_seat * 1.25
                    ELSE base_price_per_seat 
                END
            WHERE id = :flightId
            """,
        nativeQuery = true
    )
    void decreaseAvailableSeats(@Param("flightId") Long flightId);
    
    @Modifying
    @Transactional
    @Query(
        value = """
            UPDATE flights 
            SET available_seats = available_seats + 1,
                price_per_seat = base_price_per_seat
            WHERE id = :flightId
            """,
        nativeQuery = true
    )
    void increaseAvailableSeats(@Param("flightId") Long flightId);
    
    @Modifying
    @Transactional
    @Query(
        value = """
            UPDATE flights 
            SET price_per_seat = :newPrice 
            WHERE id = :flightId
            """,
        nativeQuery = true
    )
    void updateFlightPrice(@Param("flightId") Long flightId, @Param("newPrice") Double newPrice);
    
    @Modifying
    @Transactional
    @Query(
        value = """
            UPDATE flights 
            SET status = :status 
            WHERE id = :flightId
            """,
        nativeQuery = true
    )
    void updateFlightStatus(@Param("flightId") Long flightId, @Param("status") String status);
}
