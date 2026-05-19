package com.example.demo.repository;

import com.example.demo.entity.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

public interface PassengerRepository extends JpaRepository<Passenger, Long> {
    
    @Query(
        value = "SELECT p.* FROM passengers p WHERE p.user_id = :userId",
        nativeQuery = true
    )
    Optional<Passenger> findByUserId(@Param("userId") Long userId);
    
    @Query(
        value = "SELECT * FROM passengers WHERE email = :email",
        nativeQuery = true
    )
    Optional<Passenger> findByEmail(@Param("email") String email);
    
    @Query(
        value = "SELECT * FROM passengers WHERE passport_number = :passportNumber",
        nativeQuery = true
    )
    Optional<Passenger> findByPassportNumber(@Param("passportNumber") String passportNumber);
    
    @Query(
        value = "SELECT COUNT(*) FROM passengers WHERE passport_number = :passportNumber",
        nativeQuery = true
    )
    Long countByPassportNumber(@Param("passportNumber") String passportNumber);
}
