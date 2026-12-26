package com.example.quizsystem.repository;

import com.example.quizsystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository; 

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    
    // Mencari pengguna berdasarkan username/handle (misal: @andi\_kuis)
    Optional<User> findByUsername(String username);

    // Memeriksa apakah username/handle sudah terdaftar di database
    boolean existsByUsername(String username);
    
}