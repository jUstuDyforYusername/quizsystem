package com.example.quizsystem.controller;

import com.example.quizsystem.model.Question;
import com.example.quizsystem.model.Quiz;
import com.example.quizsystem.model.User;
import com.example.quizsystem.service.QuizService;
import com.example.quizsystem.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequestMapping("/maker")
@PreAuthorize("hasAnyRole('MAKER', 'ADMIN')")
public class MakerController {
    
    private final QuizService quizService;
    private final UserService userService;

    public MakerController(QuizService quizService, UserService userService) {
        this.quizService = quizService;
        this.userService = userService;
    }

    @GetMapping("/quizzes")
    public String listMyQuizzes(Principal principal, Model model) {
        User creator = getCurrentUser(principal);
        model.addAttribute("quizzes", quizService.getQuizzesByCreator(creator.getId()));
        return "maker-quizzes"; // Mengarah ke templates/maker-quizzes.html
    }

    @PostMapping("/quizzes/create")
    public String createQuiz(
            @RequestParam String title,
            @RequestParam(required = false) String description,
            @RequestParam(defaultValue = "30") Integer timeLimitMinutes,
            @RequestParam(defaultValue = "true") Boolean randomizeQuestions,
            @RequestParam(defaultValue = "false") Boolean showInstantFeedback,
            Principal principal
    ) {
        User creator = getCurrentUser(principal);
        Quiz quiz = quizService.createQuiz(title, description, timeLimitMinutes, randomizeQuestions, showInstantFeedback, creator);
        return "redirect:/maker/quizzes/" + quiz.getId();
    }

    @GetMapping("/quizzes/{id}")
    public String manageQuiz(@PathVariable Long id, Model model) {
        Quiz quiz = quizService.getQuizById(id);
        model.addAttribute("quiz", quiz);
        model.addAttribute("leaderboard", quizService.getQuizLeaderboard(id));
        return "maker-quiz-detail"; // Mengarah ke templates/maker-quiz-detail.html
    }

    @PostMapping("/quizzes/{id}/questions")
    public String addQuestion(@PathVariable Long id, @ModelAttribute Question question, Principal principal) {
        User creator = getCurrentUser(principal);
        quizService.addQuestionToQuiz(id, creator.getId(), question);
        return "redirect:/maker/quizzes/" + id;
    }

    @PostMapping("/quizzes/{id}/publish")
    public String togglePublish(@PathVariable Long id, @RequestParam Boolean isPublished, Principal principal) {
        User creator = getCurrentUser(principal);
        Quiz quiz = quizService.getQuizById(id);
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
        return "redirect:/maker/quizzes/" + id;
    }

    private User getCurrentUser(Principal principal) {
        return userService.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User tidak ditemukan."));
    }
}
