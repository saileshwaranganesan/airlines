package com.example.demo.repository;

import com.example.demo.entity.User;
import com.example.demo.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

public interface UserRepository extends JpaRepository<User, Long> {
    
    @Query(
        value = "SELECT * FROM users WHERE email = :email",
        nativeQuery = true
    )
    Optional<User> findByEmail(@Param("email") String email);
    
    @Query(
        value = "SELECT * FROM users WHERE email = :email AND password = :password",
        nativeQuery = true
    )
    Optional<User> findByEmailAndPassword(@Param("email") String email, @Param("password") String password);
    
    @Query(
        value = "SELECT * FROM users WHERE role = :role",
        nativeQuery = true
    )
    List<User> findByRole(@Param("role") String role);
    
    @Query(
        value = "SELECT COUNT(*) FROM users WHERE email = :email",
        nativeQuery = true
    )
    Long countByEmail(@Param("email") String email);
}
