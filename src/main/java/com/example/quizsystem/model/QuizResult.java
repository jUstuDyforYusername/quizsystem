package com.example.quizsystem.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "quiz_results")
public class QuizResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relasi: Peserta yang mengerjakan kuis
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Relasi: Kuis yang dikerjakan
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id", nullable = false)
    private Quiz quiz;

    // Total skor yang diperoleh peserta
    @Column(nullable = false)
    private Integer score = 0;

    // Total skor maksimal yang bisa didapatkan dari kuis
    @Column(name = "total_possible_score", nullable = false)
    private Integer totalPossibleScore = 0;

    // Jumlah soal yang dijawab dengan benar
    @Column(name = "total_correct", nullable = false)
    private Integer totalCorrect = 0;

    // Jumlah total soal dalam kuis saat dikerjakan
    @Column(name = "total_questions", nullable = false)
    private Integer totalQuestions = 0;

    // Persentase kelulusan/skor (0.0 - 100.0%)
    @Column(nullable = false)
    private Double percentage = 0.0;

    // Inovasi Analitik: Durasi waktu pengerjaan nyata peserta dalam detik
    @Column(name = "time_taken_seconds")
    private Long timeTakenSeconds;

    // Waktu kuis diselesaikan
    @Column(name = "completed_at", nullable = false, updatable = false)
    private LocalDateTime completedAt;

    public QuizResult() {
    }

    public QuizResult(User user, Quiz quiz, Integer score, Integer totalPossibleScore, Integer totalCorrect, Integer totalQuestions, Long timeTakenSeconds) {
        this.user = user;
        this.quiz = quiz;
        this.score = score;
        this.totalPossibleScore = totalPossibleScore;
        this.totalCorrect = totalCorrect;
        this.totalQuestions = totalQuestions;
        this.timeTakenSeconds = timeTakenSeconds;
        this.calculatePercentage();
    }

    @PrePersist
    protected void onCreate() {
        this.completedAt = LocalDateTime.now();
        this.calculatePercentage();
    }

    // Metode helper untuk menghitung persentase otomatis
    public void calculatePercentage() {
        if (this.totalPossibleScore != null && this.totalPossibleScore > 0) {
            this.percentage = Math.round(((double) this.score / this.totalPossibleScore) * 100.0 * 100.0) / 100.0;
        } else {
            this.percentage = 0.0;
        }
    }

    // --- Getter & Setter ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getTotalPossibleScore() {
        return totalPossibleScore;
    }

    public void setTotalPossibleScore(Integer totalPossibleScore) {
        this.totalPossibleScore = totalPossibleScore;
    }

    public Integer getTotalCorrect() {
        return totalCorrect;
    }

    public void setTotalCorrect(Integer totalCorrect) {
        this.totalCorrect = totalCorrect;
    }

    public Integer getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public Double getPercentage() {
        return percentage;
    }

    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }

    public Long getTimeTakenSeconds() {
        return timeTakenSeconds;
    }

    public void setTimeTakenSeconds(Long timeTakenSeconds) {
        this.timeTakenSeconds = timeTakenSeconds;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
