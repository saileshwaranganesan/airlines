package com.example.demo.service;

import com.example.demo.entity.Seat;
import com.example.demo.repository.SeatRepository;
import com.example.demo.enums.SeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SeatService {
    
    @Autowired
    private SeatRepository seatRepository;
    
    public List<Seat> getAvailableSeats(Long flightId) {
        return seatRepository.findAvailableSeatsByFlight(flightId);
    }
    
    public List<Seat> getAvailableSeatsByClass(Long flightId, String seatClass) {
        return seatRepository.findAvailableSeatsByClass(flightId, seatClass);
    }
    
    public Long countAvailableSeats(Long flightId) {
        return seatRepository.countAvailableSeatsByFlight(flightId);
    }
    
    public Optional<Seat> getSeatByFlightAndNumber(Long flightId, String seatNumber) {
        return seatRepository.findSeatByFlightAndNumber(flightId, seatNumber);
    }
    
    public void lockSeat(Long seatId, Integer lockDurationMinutes) {
        LocalDateTime lockedUntil = LocalDateTime.now().plusMinutes(lockDurationMinutes);
        seatRepository.updateSeatStatus(seatId, SeatStatus.LOCKED.toString(), lockedUntil);
    }
    
    public void unlockSeat(Long seatId) {
        seatRepository.updateSeatStatus(seatId, SeatStatus.AVAILABLE.toString(), null);
    }
    
    public void bookSeat(Long seatId) {
        seatRepository.updateSeatStatus(seatId, SeatStatus.BOOKED.toString(), null);
    }
    
    public void releaseSeat(Long seatId) {
        seatRepository.updateSeatStatus(seatId, SeatStatus.AVAILABLE.toString(), null);
    }
    
    public List<Seat> getBookedSeats(Long flightId) {
        return seatRepository.findBookedSeatsByFlight(flightId);
    }
}
