package com.example.quizsystem.controller;

import com.example.quizsystem.model.User;
import com.example.quizsystem.service.LoginAttemptService;
import com.example.quizsystem.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.Collections;

@Controller
public class AuthController {

    private final UserService userService;
    private final LoginAttemptService loginAttemptService;

    public AuthController(UserService userService, LoginAttemptService loginAttemptService) {
        this.userService = userService;
        this.loginAttemptService = loginAttemptService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login"; // Mengarah ke templates/login.html
    }

    // Alur 1-Pintu: Cek apakah username sudah ada atau perlu buat profil baru
    @PostMapping("/auth/check-handle")
    public String checkHandle(@RequestParam String username, Model model) {
        String cleanUsername = username.trim();
        boolean exists = userService.isUsernameRegistered(cleanUsername);

        model.addAttribute("username", cleanUsername);
        model.addAttribute("isExistingUser", exists);
        model.addAttribute("captchaRequired", loginAttemptService.isCaptchaRequired(cleanUsername));
        return "login";
    }

    // Proses Login dengan Hybrid Handle + Access Key
    @PostMapping("/auth/login")
    public String processLogin(@RequestParam String username, @RequestParam String accessKey, HttpServletRequest request, Model model) {
        try {
            User user = userService.authenticateUser(username, accessKey);
            saveAuthenticationToSession(user, request);
            return "redirect:/dashboard";
        } catch (IllegalStateException | IllegalArgumentException e) {
            model.addAttribute("username", username.trim());
            model.addAttribute("isExistingUser", true);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("captchaRequired", loginAttemptService.isCaptchaRequired(username.trim()));
            return "login";
        }
    }

    // Proses Daftar Instan & Tampilkan Kartu Akses (1x)
    @PostMapping("/auth/register")
    public String processRegister(
            @RequestParam String username,
            @RequestParam(required = false) String displayName,
            @RequestParam(defaultValue = "ROLE_USER") String role,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes
    ) {
        try {
            UserService.RegistrationResult result = userService.registerHybridUser(username, displayName, role);
            saveAuthenticationToSession(result.user(), request);

            // Kirim rawAccessKey 1x saja untuk fitur "Unduh Kartu Akses"
            redirectAttributes.addFlashAttribute("newAccessKey", result.rawAccesskey());
            redirectAttributes.addFlashAttribute("newUsername", result.user().getUsername());
            return "redirect:/dashboard";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        }
    }

    // Helper: Simpan sesi login ke Spring Security Context
    private void saveAuthenticationToSession(User user, HttpServletRequest request) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                user.getUsername(),
                null,
                Collections.singletonList(new SimpleGrantedAuthority(user.getRole()))
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(auth);
        SecurityContextHolder.setContext(context);

        HttpSession session = request.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
    }
}

