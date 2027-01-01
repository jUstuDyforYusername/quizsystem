package com.example.quizsystem.service;

import com.example.quizsystem.model.Question;
import com.example.quizsystem.model.Quiz;
import com.example.quizsystem.model.QuizResult;
import com.example.quizsystem.model.User;
import com.example.quizsystem.repository.QuestionRepository;
import com.example.quizsystem.repository.QuizRepository;
import com.example.quizsystem.repository.QuizResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuizResultRepository quizResultRepository;

    private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public QuizService(QuizRepository quizRepository, QuestionRepository questionRepository, QuizResultRepository quizResultRepository) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.quizResultRepository = quizResultRepository;
    }

    // --- Manajemen & Kustomisasi Kuis (Untuk Pembuat Kuis) ---

    @Transactional
    public Quiz createQuiz(String title, String description, Integer timeLimitMinutes, Boolean randomizeQuestions, Boolean showInstantFeedback, User creator) {
        Quiz quiz = new Quiz(title, description, timeLimitMinutes, creator);
        quiz.setRandomizeQuestions(randomizeQuestions != null ? randomizeQuestions : true);
        quiz.setShowInstantFeedback(showInstantFeedback != null ? showInstantFeedback : false);
        quiz.setAccessCode(generateUniqueAccessCode());
        quiz.setIsPublished(false); // Disimpan sebagai draf terlebih dahulu
        return quizRepository.save(quiz);
    }

    @Transactional
    public Quiz updateQuizSettings(Long quizId, Long creatorId, String title, String description, Integer timeLimitMinutes, Boolean randomizeQuestions, Boolean showInstantFeedback, Boolean isPublished) {
        Quiz quiz = getOwnedQuiz(quizId, creatorId);
        quiz.setTitle(title);
        quiz.setDescription(description);
        quiz.setTimeLimitMinutes(timeLimitMinutes);
        if (randomizeQuestions != null) quiz.setRandomizeQuestions(randomizeQuestions);
        if (showInstantFeedback != null) quiz.setShowInstantFeedback(showInstantFeedback);
        if (isPublished != null) quiz.setIsPublished(isPublished);
        return quizRepository.save(quiz);
    }

    @Transactional
    public Question addQuestionToQuiz(Long quizId, Long creatorId, Question question) {
        Quiz quiz = getOwnedQuiz(quizId, creatorId);
        question.setQuiz(quiz);
        return questionRepository.save(question);
    }

    @Transactional
    public void deleteQuestion(Long questionId, Long creatorId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Soal tidak ditemukan."));

        if (!question.getQuiz().getCreator().getId().equals(creatorId)) {
            throw new SecurityException("Anda tidak memiliki izin untuk menghapus soal ini.");
        }

        questionRepository.delete(question);
    }

    // Mengambil detail atau publikasi kuis, kepemilikannya otomatis divalidasi
    @Transactional(readOnly = true)
    public Quiz getQuizForCreator(Long quizId, Long creatorId) {
        Quiz quiz = getOwnedQuiz(quizId, creatorId);
        quiz.getQuestions().size(); // Memuat daftar soal agar siap dipakai di view
        return quiz;
    }

    // Mengambil kuis berdasarkan ID (umum) sekaligus memuat daftar soalnya
    @Transactional(readOnly = true)
    public Quiz getQuizById(Long quizId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Kuis tidak ditemukan."));
        quiz.getQuestions().size(); // Memicu pemuatan daftar soal (lazy loading)
        return quiz;
    }

    // Khusus peserta: memastikan kuis sudah berstatus Publik sebelum bisa dikerjakan
    @Transactional(readOnly = true)
    public Quiz getPublishedQuizById(Long quizId) {
        Quiz quiz = getQuizById(quizId);
        if (!Boolean.TRUE.equals(quiz.getIsPublished())) {
            throw new IllegalStateException("Kuis ini masih berstatus draf dan belum dipublikasikan.");
        }
        return quiz;
    }

    public List<Quiz> getQuizzesByCreator(Long creatorId) {
        return quizRepository.findByCreatorId(creatorId);
    }

    // --- Pengerjaan Kuis & Penilaian (Untuk Peserta) ---

    public List<Quiz> getPublishedQuizzes() {
        return quizRepository.findByIsPublishedTrue();
    }

    public Quiz findByAccessCode(String accessCode) {
        return quizRepository.findByAccessCode(accessCode.trim().toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("kode kuisnya nggak ditemukan >_<"));
    }

    // Mengambil daftar soal dan mengacak urutannya jika opsi randomizeQuestions aktif
    public List<Question> getQuestionsForParticipant(Quiz quiz) {
        List<Question> questions = new ArrayList<>(questionRepository.findByQuizId(quiz.getId()));
        if (Boolean.TRUE.equals(quiz.getRandomizeQuestions())) {
            Collections.shuffle(questions);
        }
        return questions;
    }

    /**
     * Menghitung total skor berdasarkan bobot poin per soal dan menyimpan hasil ke database.
     * Parameter answers: Map<questionId, jawabanPeserta ("A"/"B"/"C"/"D")>
     */
    @Transactional
    public QuizResult submitAndGradeQuiz(User participant, Long quizId, Map<Long, String> answers, Long timeTakenSeconds) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Kuis tidak ditemukan."));

        List<Question> questions = questionRepository.findByQuizId(quizId);
        int totalScore = 0;
        int totalPossibleScore = 0;
        int totalCorrect = 0;

        for (Question q : questions) {
            int points = (q.getPoints() != null) ? q.getPoints() : 1; // Default 1 poin jika tidak ditentukan
            totalPossibleScore += points;

            String userAnswer = answers.get(q.getId());
            if (userAnswer != null && userAnswer.equalsIgnoreCase(q.getCorrectAnswer())) {
                totalScore += points;
                totalCorrect++;
            }
        }

        QuizResult result = new QuizResult(
                participant,
                quiz,
                totalScore,
                totalPossibleScore,
                totalCorrect,
                questions.size(),
                timeTakenSeconds
        );
        return quizResultRepository.save(result);
    }

    public List<QuizResult> getParticipantHistory(Long userId) {
        return quizResultRepository.findByUserId(userId);
    }
    
    public List<QuizResult> getQuizLeaderboard(Long quizId) {
        return quizResultRepository.findByQuizIdOrderByScoreDesc(quizId);
    }

    // Helper: memastikan hanya pembuat asli kuis yang bisa mengubah kuisnya
    private Quiz getOwnedQuiz(Long quizId, Long creatorId) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new IllegalArgumentException("Kuis tidak ditemukan."));
        if (!quiz.getCreator().getId().equals(creatorId)) {
            throw new SecurityException("Anda bukan pembuat kuis ini.");
        }
        return quiz;
    }

    private String generateUniqueAccessCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder("QZ-");
            for (int i = 0; i < 4; i++) {
                sb.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
            }
            code = sb.toString();
        } while (quizRepository.findByAccessCode(code).isPresent());
        return code;
    }
}
