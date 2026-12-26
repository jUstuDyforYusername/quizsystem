package com.example.quizsystem.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Long id; 

    // Handle unik pengguna (misal: @andi_kuis atau BuRina_Guru) 
    @Column(nullable = false, unique = true, length = 50) 
    private String username;

    // Nama lengkap / nama tampilan di profil & leaderboard 
    @Column(name = "display_name", nullable = false, length = 100) 
    private String displayName; 

    // PIN atau Access Key yang tersimpan dalam bentuk Hash BCrypt (Sangat Aman) 
    @Column(name = "access_key_hash", nullable = false) 
    private String accessKeyHash; 

    // Peran pengguna: "ROLE_USER" (Peserta), "ROLE_MAKER" (Pembuat Kuis), atau "ROLE_ADMIN" 
    @Column(nullable = false, length = 20) 
    private String role; 

    // Waktu akun pertama kali dibuat 
    @Column(name = "created_at", nullable = false, updatable = false) 
    private LocalDateTime createdAt; 

    // Constructor Kosong (Wajib untuk JPA / Hibernate) 
    public User() { 
    } 

    // Constructor Praktis untuk Pembuatan Akun Baru 
    public User(String username, String displayName, String accessKeyHash, String role) { 
        this.username = username; 
        this.displayName = displayName; 
        this.accessKeyHash = accessKeyHash; 
        this.role = role; 
    }
    // Otomatis mengisi tanggal & waktu saat data pertama kali disimpan ke MySQL 
    @PrePersist 
    protected void onCreate() { 
        this.createdAt = LocalDateTime.now(); 
    }

    // --- Getter & Setter --- 

    public Long getId() { 
        return id; 
    } 

    public void setId(Long id) { 
        this.id = id; 
    } 

    public String getUsername() { 
        return username; 
    } 

    public void setUsername(String username) { 
        this.username = username; 
    } 

    public String getDisplayName() { 
        return displayName; 
    } 

    public void setDisplayName(String displayName) { 
        this.displayName = displayName; 
    } 

    public String getAccessKeyHash() { 
        return accessKeyHash; 
    } 

    public void setAccessKeyHash(String accessKeyHash) { 
        this.accessKeyHash = accessKeyHash; 
    } 

    public String getRole() { 
        return role; 
    } 

    public void setRole(String role) { 
        this.role = role; 
    } 

    public LocalDateTime getCreatedAt() { 
        return createdAt; 
    } 

    public void setCreatedAt(LocalDateTime createdAt) { 
        this.createdAt = createdAt; 
    }

}