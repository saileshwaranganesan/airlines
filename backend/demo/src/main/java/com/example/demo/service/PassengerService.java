package com.example.demo.service;

import com.example.demo.entity.Passenger;
import com.example.demo.entity.User;
import com.example.demo.repository.PassengerRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.enums.UserRole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class PassengerService {
    
    @Autowired
    private PassengerRepository passengerRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public Passenger registerPassenger(String email, String name, String password, 
                                       String phone, String passportNumber, LocalDate dateOfBirth) {
        if (userRepository.countByEmail(email) > 0) {
            throw new IllegalArgumentException("Email already registered!");
        }
        
        if (passengerRepository.countByPassportNumber(passportNumber) > 0) {
            throw new IllegalArgumentException("Passport number already registered!");
        }
        
        Passenger passenger = new Passenger();
        passenger.setEmail(email);
        passenger.setName(name);
        passenger.setPassword(password);
        passenger.setRole(UserRole.PASSENGER);
        passenger.setPhone(phone);
        passenger.setPassportNumber(passportNumber);
        passenger.setDateOfBirth(dateOfBirth);
        
        return passengerRepository.save(passenger);
    }
    
    public Optional<Passenger> getPassengerById(Long passengerId) {
        return passengerRepository.findById(passengerId);
    }
    
    public Optional<Passenger> getPassengerByEmail(String email) {
        return passengerRepository.findByEmail(email);
    }
    
    public Optional<Passenger> getPassengerByUserId(Long userId) {
        return passengerRepository.findByUserId(userId);
    }
    
    public void updatePassengerProfile(Long passengerId, String phone, LocalDate dateOfBirth) {
        Optional<Passenger> passenger = passengerRepository.findById(passengerId);
        if (passenger.isPresent()) {
            Passenger p = passenger.get();
            if (phone != null && !phone.isEmpty()) {
                p.setPhone(phone);
            }
            if (dateOfBirth != null) {
                p.setDateOfBirth(dateOfBirth);
            }
            passengerRepository.save(p);
        }
    }
}
