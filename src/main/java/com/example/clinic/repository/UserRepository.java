package com.example.clinic.repository;

import com.example.clinic.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Return Optional to safely handle "not found" or duplicates
    @Query("SELECT u FROM User u WHERE u.username = :username")
    Optional<User> findOneByUsername(@Param("username") String username);

    Optional<User> findByEmail(String email);

    // Check existence for registration validation
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
