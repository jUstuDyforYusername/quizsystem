package com.example.quizsystem.repository;

import com.example.quizsystem.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    
    // Mengambil seluruh daftar soal milik kuis tertentu
    List<Question> findByQuizId(Long quizId);

    // Menghitung total jumlah soal dalam satu kuis
    Long countByQuizId(Long quizId);
    
}