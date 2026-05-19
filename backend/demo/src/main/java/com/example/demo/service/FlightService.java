package com.example.demo.service;

import com.example.demo.entity.Flight;
import com.example.demo.entity.Seat;
import com.example.demo.repository.FlightRepository;
import com.example.demo.repository.SeatRepository;
import com.example.demo.enums.FlightStatus;
import com.example.demo.enums.SeatClass;
import com.example.demo.enums.SeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FlightService {
    
    @Autowired
    private FlightRepository flightRepository;
    
    @Autowired
    private SeatRepository seatRepository;
    
    public Flight createFlight(String flightNumber, String airline, String sourceCity, 
                               String destinationCity, LocalDateTime departureTime, 
                               LocalDateTime arrivalTime, Integer totalSeats, Double pricePerSeat) {
        
        if (flightRepository.findByFlightNumber(flightNumber).isPresent()) {
            throw new IllegalArgumentException("Flight number already exists!");
        }
        
        if (departureTime.isAfter(arrivalTime)) {
            throw new IllegalArgumentException("Departure time cannot be after arrival time!");
        }
        
        if (totalSeats <= 0) {
            throw new IllegalArgumentException("Total seats must be greater than 0!");
        }
        
        Flight flight = new Flight();
        flight.setFlightNumber(flightNumber);
        flight.setAirline(airline);
        flight.setSourceCity(sourceCity);
        flight.setDestinationCity(destinationCity);
        flight.setDepartureTime(departureTime);
        flight.setArrivalTime(arrivalTime);
        flight.setTotalSeats(totalSeats);
        flight.setAvailableSeats(totalSeats);
        flight.setPricePerSeat(pricePerSeat);
        flight.setBasePricePerSeat(pricePerSeat);
        flight.setStatus(FlightStatus.SCHEDULED);
        
        Flight savedFlight = flightRepository.save(flight);
        createSeatsForFlight(savedFlight);
        return savedFlight;
    }
    
    private void createSeatsForFlight(Flight flight) {
        int seatCount = 0;
        
        // Create ECONOMY seats
        for (int i = 1; i <= 60 && seatCount < flight.getTotalSeats(); i++) {
            Seat seat = new Seat();
            seat.setFlight(flight);
            seat.setSeatNumber("E" + i);
            seat.setSeatClass(SeatClass.ECONOMY);
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
            seatCount++;
        }
        
        // Create BUSINESS seats
        for (int i = 1; i <= 20 && seatCount < flight.getTotalSeats(); i++) {
            Seat seat = new Seat();
            seat.setFlight(flight);
            seat.setSeatNumber("B" + i);
            seat.setSeatClass(SeatClass.BUSINESS);
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
            seatCount++;
        }
        
        // Create FIRST_CLASS seats
        for (int i = 1; i <= 20 && seatCount < flight.getTotalSeats(); i++) {
            Seat seat = new Seat();
            seat.setFlight(flight);
            seat.setSeatNumber("F" + i);
            seat.setSeatClass(SeatClass.FIRST_CLASS);
            seat.setStatus(SeatStatus.AVAILABLE);
            seatRepository.save(seat);
            seatCount++;
        }
    }
    
    public List<Flight> searchFlights(String source, String destination, LocalDateTime date) {
        if (source == null || source.isEmpty() || destination == null || destination.isEmpty()) {
            throw new IllegalArgumentException("Source and destination are required!");
        }
        
        return flightRepository.searchFlights(source, destination, date);
    }
    
    public Optional<Flight> getFlightById(Long flightId) {
        return flightRepository.findFlightById(flightId);
    }
    
    public List<Flight> getAllScheduledFlights() {
        return flightRepository.findAllScheduledFlights();
    }
    
    public void updateFlightPrice(Long flightId, Double newPrice) {
        if (newPrice <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0!");
        }
        
        Optional<Flight> flight = flightRepository.findById(flightId);
        if (flight.isEmpty()) {
            throw new IllegalArgumentException("Flight not found!");
        }
        
        flightRepository.updateFlightPrice(flightId, newPrice);
    }
    
    public void updateFlightStatus(Long flightId, FlightStatus status) {
        Optional<Flight> flight = flightRepository.findById(flightId);
        if (flight.isEmpty()) {
            throw new IllegalArgumentException("Flight not found!");
        }
        
        flightRepository.updateFlightStatus(flightId, status.toString());
    }
    
    public Long getAvailableSeats(Long flightId) {
        return seatRepository.countAvailableSeatsByFlight(flightId);
    }
}
