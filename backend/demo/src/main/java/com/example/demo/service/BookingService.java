package com.example.demo.service;

import com.example.demo.entity.Booking;
import com.example.demo.entity.Flight;
import com.example.demo.entity.Passenger;
import com.example.demo.entity.Seat;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.FlightRepository;
import com.example.demo.repository.PassengerRepository;
import com.example.demo.repository.SeatRepository;
import com.example.demo.enums.BookingStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookingService {
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private FlightRepository flightRepository;
    
    @Autowired
    private PassengerRepository passengerRepository;
    
    @Autowired
    private SeatRepository seatRepository;
    
    @Autowired
    private SeatService seatService;
    
    public Booking bookTicket(Long passengerId, Long flightId, Long seatId) {
        // Validate passenger
        Optional<Passenger> passengerOpt = passengerRepository.findById(passengerId);
        if (passengerOpt.isEmpty()) {
            throw new IllegalArgumentException("Passenger not found!");
        }
        
        // Validate flight
        Optional<Flight> flightOpt = flightRepository.findById(flightId);
        if (flightOpt.isEmpty()) {
            throw new IllegalArgumentException("Flight not found!");
        }
        
        Flight flight = flightOpt.get();
        
        // Validate departure time
        if (flight.getDepartureTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Cannot book for a past flight!");
        }
        
        // Validate seat
        Optional<Seat> seatOpt = seatRepository.findById(seatId);
        if (seatOpt.isEmpty()) {
            throw new IllegalArgumentException("Seat not found!");
        }
        
        Seat seat = seatOpt.get();
        
        // Check seat availability
        if (!seat.getStatus().toString().equals("AVAILABLE")) {
            throw new IllegalArgumentException("Seat is not available!");
        }
        
        // Lock seat for 10 minutes
        seatService.lockSeat(seatId, 10);
        
        // Create booking
        String bookingReference = "BK" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Booking booking = new Booking();
        booking.setBookingReference(bookingReference);
        booking.setPassenger(passengerOpt.get());
        booking.setFlight(flight);
        booking.setSeat(seat);
        booking.setFare(flight.getPricePerSeat());
        booking.setStatus(BookingStatus.PENDING);
        
        Booking savedBooking = bookingRepository.save(booking);
        
        return savedBooking;
    }
    
    public void confirmBooking(Long bookingId) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        if (bookingOpt.isEmpty()) {
            throw new IllegalArgumentException("Booking not found!");
        }
        
        Booking booking = bookingOpt.get();
        
        if (!booking.getStatus().equals(BookingStatus.PENDING)) {
            throw new IllegalArgumentException("Booking is not in pending state!");
        }
        
        // Confirm booking status
        bookingRepository.updateBookingStatus(bookingId, BookingStatus.CONFIRMED.toString());
        
        // Book the seat
        seatService.bookSeat(booking.getSeat().getId());
        
        // Decrease available seats
        flightRepository.decreaseAvailableSeats(booking.getFlight().getId());
    }
    
    public void cancelBooking(Long bookingId) {
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        if (bookingOpt.isEmpty()) {
            throw new IllegalArgumentException("Booking not found!");
        }
        
        Booking booking = bookingOpt.get();
        
        if (!booking.getStatus().equals(BookingStatus.CONFIRMED)) {
            throw new IllegalArgumentException("Only confirmed bookings can be cancelled!");
        }
        
        Flight flight = booking.getFlight();
        long hoursUntilDeparture = ChronoUnit.HOURS.between(LocalDateTime.now(), flight.getDepartureTime());
        
        double refund = 0;
        
        if (hoursUntilDeparture > 168) {  // More than 7 days
            refund = booking.getFare();
        } else if (hoursUntilDeparture > 72) {  // 3-7 days
            refund = booking.getFare() * 0.75;
        } else if (hoursUntilDeparture > 24) {  // 1-3 days
            refund = booking.getFare() * 0.50;
        } else {
            refund = 0;  // Less than 24 hours, no refund
        }
        
        // Cancel booking
        bookingRepository.cancelBooking(bookingId, refund);
        
        // Release seat
        seatService.releaseSeat(booking.getSeat().getId());
        
        // Increase available seats
        flightRepository.increaseAvailableSeats(booking.getFlight().getId());
    }
    
    public List<Booking> getPassengerBookings(Long passengerId) {
        return bookingRepository.findByPassengerId(passengerId);
    }
    
    public Optional<Booking> getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId);
    }
    
    public Optional<Booking> getBookingByReference(String reference) {
        return bookingRepository.findByBookingReference(reference);
    }
    
    public Long getFlightBookingCount(Long flightId) {
        return bookingRepository.countConfirmedBookingsByFlight(flightId);
    }
}
