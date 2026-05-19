package com.example.demo.repository;

import com.example.demo.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    @Query(
        value = """
            SELECT * FROM payments 
            WHERE booking_id = :bookingId
            """,
        nativeQuery = true
    )
    Optional<Payment> findByBookingId(@Param("bookingId") Long bookingId);
    
    @Query(
        value = """
            SELECT * FROM payments 
            WHERE passenger_id = :passengerId
            """,
        nativeQuery = true
    )
    List<Payment> findByPassengerId(@Param("passengerId") Long passengerId);
    
    @Query(
        value = """
            SELECT * FROM payments 
            WHERE transaction_id = :transactionId
            """,
        nativeQuery = true
    )
    Optional<Payment> findByTransactionId(@Param("transactionId") String transactionId);
    
    @Modifying
    @Transactional
    @Query(
        value = """
            INSERT INTO payments 
            (booking_id, passenger_id, amount, payment_method, status, transaction_id, payment_date)
            VALUES (:bookingId, :passengerId, :amount, :method, 'COMPLETED', :transactionId, NOW())
            """,
        nativeQuery = true
    )
    void createPayment(
        @Param("bookingId") Long bookingId,
        @Param("passengerId") Long passengerId,
        @Param("amount") Double amount,
        @Param("method") String method,
        @Param("transactionId") String transactionId
    );
    
    @Modifying
    @Transactional
    @Query(
        value = """
            UPDATE payments 
            SET status = :status, payment_date = NOW()
            WHERE id = :paymentId
            """,
        nativeQuery = true
    )
    void updatePaymentStatus(@Param("paymentId") Long paymentId, @Param("status") String status);
}
