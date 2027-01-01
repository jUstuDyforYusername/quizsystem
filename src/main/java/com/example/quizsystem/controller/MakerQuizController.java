package com.example.quizsystem.controller;

import com.example.quizsystem.model.Quiz;
import com.example.quizsystem.model.User;
import com.example.quizsystem.service.QuizService;
import com.example.quizsystem.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/maker/quizzes")
@PreAuthorize("hasAnyRole('MAKER', 'ADMIN')")
public class MakerQuizController {

    private final QuizService quizService;
    private final UserService userService;

    public MakerQuizController(QuizService quizService, UserService userService) {
        this.quizService = quizService;
        this.userService = userService;
    }

    // Menampilkan daftar kuis milik pembuat kuis yang sedang login
    @GetMapping
    public String listMyQuizzes(Model model, Principal principal) {
        User creator = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User tidak ditemukan."));

        List<Quiz> myQuizzes = quizService.getQuizzesByCreator(creator.getId());
        model.addAttribute("creator", creator);
        model.addAttribute("quizzes", myQuizzes);

        return "maker-quizzes";
    }

    // Memproses pembuatan kuis baru (disimpan sebagai draf dengan accessCode unik)
        @PostMapping("/create")
    public String createQuiz(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(defaultValue = "30") Integer timeLimitMinutes,
            @RequestParam(defaultValue = "false") Boolean randomizeQuestions,
            @RequestParam(defaultValue = "false") Boolean showInstantFeedback,
            Principal principal,
            RedirectAttributes redirectAttributes
    ) {
        try {
            User creator = userService.findByUsername(principal.getName())
                    .orElseThrow(() -> new IllegalArgumentException("User tidak ditemukan."));

            Quiz created = quizService.createQuiz(
                    title.trim(),
                    description != null ? description.trim() : "",
                    timeLimitMinutes,
                    randomizeQuestions,
                    showInstantFeedback,
                    creator
            );

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Kuis \"" + created.getTitle() + "\" berhasil dibuat (Kode Akses: " + created.getAccessCode() + ")."
            );
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Gagal membuat kuis: " + e.getMessage());
        }

        return "redirect:/maker/quizzes";
    }
}