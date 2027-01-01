package com.example.quizsystem.controller.maker;

import com.example.quizsystem.model.Question;
import com.example.quizsystem.model.Quiz;
import com.example.quizsystem.model.User;
import com.example.quizsystem.service.QuizService;
import com.example.quizsystem.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;

@Controller
@RequestMapping("/maker/quizzes")
@PreAuthorize("hasAnyRole('MAKER', 'ADMIN')")
public class MakerController {

    private final QuizService quizService;
    private final UserService userService;

    public MakerController(QuizService quizService, UserService userService) {
        this.quizService = quizService;
        this.userService = userService;
    }

    @GetMapping
    public String listMyQuizzes(Principal principal, Model model) {
        User creator = getCurrentUser(principal);
        model.addAttribute("creator", creator);
        model.addAttribute("quizzes", quizService.getQuizzesByCreator(creator.getId()));
        return "maker/quizzes"; // Mengarah ke templates/maker/quizzes.html
    }

    @PostMapping("/create")
    public String createQuiz(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(defaultValue = "30") Integer timeLimitMinutes,
            @RequestParam(defaultValue = "true") Boolean randomizeQuestions,
            @RequestParam(defaultValue = "false") Boolean showInstantFeedback,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            User creator = getCurrentUser(principal);
            Quiz quiz = quizService.createQuiz(
                    title.trim(),
                    description != null ? description.trim() : "",
                    timeLimitMinutes,
                    randomizeQuestions,
                    showInstantFeedback,
                    creator
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Kuis \"" + quiz.getTitle() + "\" berhasil dibuat (Kode Akses: " + quiz.getAccessCode() + ")."
            );
            return "redirect:/maker/quizzes/" + quiz.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Gagal membuat kuis: " + e.getMessage());
            return "redirect:/maker/quizzes";
        }
    }

    @GetMapping("/{id}")
    public String manageQuiz(@PathVariable Long id, Principal principal, Model model, RedirectAttributes redirectAttributes) {
        try {
            User creator = getCurrentUser(principal);
            Quiz quiz = quizService.getQuizForCreator(id, creator.getId());
            model.addAttribute("quiz", quiz);
            model.addAttribute("leaderboard", quizService.getQuizLeaderboard(id));
            return "maker/quiz-detail"; // Mengarah ke templates/maker/quiz-detail.html
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/maker/quizzes";
        }
    }

    @PostMapping("/{id}/questions")
    public String addQuestion(@PathVariable Long id, @ModelAttribute Question question, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            User creator = getCurrentUser(principal);
            quizService.addQuestionToQuiz(id, creator.getId(), question);
            redirectAttributes.addFlashAttribute("successMessage", "Soal baru berhasil ditambahkan.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Gagal menambah soal: " + e.getMessage());
        }
        return "redirect:/maker/quizzes/" + id;
    }

    @PostMapping("/{id}/publish")
    public String togglePublish(@PathVariable Long id, @RequestParam Boolean isPublished, Principal principal, RedirectAttributes redirectAttributes) {
        try {
            User creator = getCurrentUser(principal);
            Quiz quiz = quizService.getQuizForCreator(id, creator.getId());
            quizService.updateQuizSettings(
                    id,
                    creator.getId(),
                    quiz.getTitle(),
                    quiz.getDescription(),
                    quiz.getTimeLimitMinutes(),
                    quiz.getRandomizeQuestions(),
                    quiz.getShowInstantFeedback(),
                    isPublished
            );

            String statusText = Boolean.TRUE.equals(isPublished) ? "dipublikasikan" : "dikembalikan ke draf";
            redirectAttributes.addFlashAttribute("successMessage", "Kuis berhasil " + statusText + ".");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Gagal mengubah status kuis: " + e.getMessage());
        }
        return "redirect:/maker/quizzes/" + id;
    }

    private User getCurrentUser(Principal principal) {
        return userService.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User tidak ditemukan."));
    }
}