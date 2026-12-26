package com.example.quizsystem.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "quizzes")
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    // Batas waktu pengerjaan dalam menit (misal: 30 menit)
    @Column(name = "time_limit_minutes", nullable = false)
    private Integer timeLimitMinutes = 30;

    // Kode PIN kuis unik untuk dibagikan ke peserta (misal: QZ-8891)
    @Column(name = "access_code", unique = true, length = 20)
    private String accessCode;

    // Status Draf (false) vs Dipublikasikan (true)
    @Column(name = "is_published", nullable = false)
    private Boolean isPublished = false;

    // Opsi Kustomisasi: Acak urutan soal untuk tiap peserta
    @Column(name = "randomize_questions", nullable = false)
    private Boolean randomizeQuestions = true;

    // Opsi Kustomisasi: Tampilkan pembahasan langsung setelah menjawab
    @Column(name = "show_instant_feedback", nullable = false)
    private Boolean showInstantFeedback = false;

    // Relasi: Kuis ini dibuat oleh satu User (Pembuat Kuis / Maker)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    // Relasi: Satu kuis memiliki banyak Soal (Question)
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Question> questions = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Quiz() {
    }

    public Quiz(String title, String description, Integer timeLimitMinutes, User creator) {
        this.title = title;
        this.description = description;
        this.timeLimitMinutes = timeLimitMinutes;
        this.creator = creator;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Helper method untuk menambahkan soal ke dalam kuis
    public void addQuestion(Question question) {
        questions.add(question);
        question.setQuiz(this);
    }

    // Helper method untuk menghapus soal dari kuis
    public void removeQuestion(Question question) {
        questions.remove(question);
        question.setQuiz(null);
    }

    // --- Getter & Setter ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getTimeLimitMinutes() {
        return timeLimitMinutes;
    }

    public void setTimeLimitMinutes(Integer timeLimitMinutes) {
        this.timeLimitMinutes = timeLimitMinutes;
    }

    public String getAccessCode() {
        return accessCode;
    }

    public void setAccessCode(String accessCode) {
        this.accessCode = accessCode;
    }

    public Boolean getIsPublished() {
        return isPublished;
    }

    public void setIsPublished(Boolean isPublished) {
        this.isPublished = isPublished;
    }

    public Boolean getRandomizeQuestions() {
        return randomizeQuestions;
    }

    public void setRandomizeQuestions(Boolean randomizeQuestions) {
        this.randomizeQuestions = randomizeQuestions;
    }

    public Boolean getShowInstantFeedback() {
        return showInstantFeedback;
    }

    public void setShowInstantFeedback(Boolean showInstantFeedback) {
        this.showInstantFeedback = showInstantFeedback;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}