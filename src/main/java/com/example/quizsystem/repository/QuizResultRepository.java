package com.example.quizsystem.repository;

import com.example.quizsystem.model.QuizResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuizResultRepository extends JpaRepository<QuizResult, Long> {
    
    // Mengambil riwayat kuis yang pernah dikerjakan oleh seorang peserta
    List<QuizResult> findByUserId(Long userId);

    // Mengambil seluruh hasil pengerjaan kuis tertentu diurutkan dari skor tertinggi (untuk Leaderboard / Pembuat Kuis)
    List<QuizResult> findByQuizIdOrderByScoreDesc(Long quizId);

    // Mengambil riwayat kuis tertentu milik peserta tertentu
    List<QuizResult> findByUserIdAndQuizId(Long userId, Long quizId);
    
}