package com.example.quizsystem.controller;

import com.example.quizsystem.model.Question;
import com.example.quizsystem.model.Quiz;
import com.example.quizsystem.model.QuizResult;
import com.example.quizsystem.model.User;
import com.example.quizsystem.service.QuizService;
import com.example.quizsystem.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class QuizController {

    private final QuizService quizService;
    private final UserService userService;

    public QuizController(QuizService quizService, UserService userService) {
        this.quizService = quizService;
        this.userService = userService;
    }
    
    @GetMapping("/dashboard")
    public String showDashboard(Principal principal, Model model) {
        User currentUser = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User tidak ditemukan."));

        model.addAttribute("user", currentUser);
        model.addAttribute("publishedQuizzes", quizService.getPublishedQuizzes());
        model.addAttribute("history", quizService.getParticipantHistory(currentUser.getId()));
        return "dashboard"; // Mengarah ke templates/dashboard.html
    }

    @PostMapping("/quiz/join")
    public String joinByAccessCode(@RequestParam String accessCode, RedirectAttributes redirectAttributes) {
        try {
            Quiz quiz = quizService.findByAccessCode(accessCode);
            return "redirect:/quiz/" + quiz.getId();
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/quiz/{id}")
    public String takeQuiz(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Quiz quiz = quizService.getPublishedQuizById(id);
            List<Question> questions = quizService.getQuestionsForParticipant(quiz);

            model.addAttribute("quiz", quiz);
            model.addAttribute("questions", questions);
            return "quiz/play"; // Mengarah ke templates/quiz/play.html
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/dashboard";
        }
    }

    @PostMapping("/quiz/{id}/submit")
    public String submitQuiz(
            @PathVariable Long id,
            @RequestParam Map<String, String> allParams,
            @RequestParam(defaultValue = "0") Long timeTakenSeconds,
            Principal principal,
            Model model
    ) {
        User participant = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User tidak ditemukan."));

        Map<Long, String> answers = new HashMap<>();
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("answer_")) {
                Long questionId = Long.parseLong(entry.getKey().replace("answer_", ""));
                answers.put(questionId, entry.getValue());
            }
        }

        QuizResult result = quizService.submitAndGradeQuiz(participant, id, answers, timeTakenSeconds);
        model.addAttribute("result", result);
        model.addAttribute("leaderboard", quizService.getQuizLeaderboard(id));
        return "quiz/result"; // Mengarah ke templates/quiz/result.html
    }
}
