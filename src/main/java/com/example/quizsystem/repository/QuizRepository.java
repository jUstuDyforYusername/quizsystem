package com.example.quizsystem.repository;

import com.example.quizsystem.model.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuizRepository extends JpaRepository<Quiz, Long> {
    
    // Mencari kuis berdasarkan Kode Akses unik (misal: QZ-8891) Optional
    Optional<Quiz> findByAccessCode(String accessCode);

    // Mengambil semua kuis yang dibuat oleh Pembuat Kuis tertentu berdasarkan User ID
    List<Quiz> findByCreatorId(Long creatorId);

    // Mengambil semua kuis yang sudah dipublikasikan (status isPublished = true) untuk Peserta
    List<Quiz> findByIsPublishedTrue();

}