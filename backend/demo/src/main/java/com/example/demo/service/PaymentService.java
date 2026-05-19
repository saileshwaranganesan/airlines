package com.example.demo.service;

import com.example.demo.entity.Payment;
import com.example.demo.entity.Booking;
import com.example.demo.entity.Passenger;
import com.example.demo.repository.PaymentRepository;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.PassengerRepository;
import com.example.demo.enums.PaymentStatus;
import com.example.demo.enums.BookingStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private PassengerRepository passengerRepository;
    
    @Autowired
    private BookingService bookingService;
    
    public Payment processPayment(Long bookingId, String paymentMethod) {
        // Validate booking
        Optional<Booking> bookingOpt = bookingRepository.findById(bookingId);
        if (bookingOpt.isEmpty()) {
            throw new IllegalArgumentException("Booking not found!");
        }
        
        Booking booking = bookingOpt.get();
        
        if (!booking.getStatus().equals(BookingStatus.PENDING)) {
            throw new IllegalArgumentException("Booking is not in pending state!");
        }
        
        // Validate payment method
        if (paymentMethod == null || paymentMethod.isEmpty()) {
            throw new IllegalArgumentException("Payment method is required!");
        }
        
        Passenger passenger = booking.getPassenger();
        
        // Simulate payment processing
        String transactionId = "TXN" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setPassenger(passenger);
        payment.setAmount(booking.getFare());
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setTransactionId(transactionId);
        payment.setPaymentDate(LocalDateTime.now());
        
        Payment savedPayment = paymentRepository.save(payment);
        
        // Update booking status to CONFIRMED
        bookingService.confirmBooking(bookingId);
        
        return savedPayment;
    }
    
    public Optional<Payment> getPaymentByBookingId(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId);
    }
    
    public List<Payment> getPassengerPayments(Long passengerId) {
        return paymentRepository.findByPassengerId(passengerId);
    }
    
    public Optional<Payment> getPaymentByTransactionId(String transactionId) {
        return paymentRepository.findByTransactionId(transactionId);
    }
}
