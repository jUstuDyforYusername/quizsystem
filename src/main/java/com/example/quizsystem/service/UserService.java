package com.example.quizsystem.service;

import com.example.quizsystem.model.User;
import com.example.quizsystem.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptService loginAttemptService;

    private static final String KEY_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, LoginAttemptService loginAttemptService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.loginAttemptService = loginAttemptService;
    }

    // Mengecek apakah username sudah terdaftar (untuk alur 1-pintu)
    public boolean isUsernameRegistered(String username) {
        return userRepository.existsByUsername(username.trim());
    }

    /**
     * Mendaftarkan akun baru secara otomatis dan mengembalikan Access Key mentah
     * (hanya ditampilkan 1x agar user bisa mengunduh Kartu Akses).
     */
    @Transactional
    public RegistrationResult registerHybridUser(String username, String displayName, String role) {
        String cleanUsername = username.trim();
        if (userRepository.existsByUsername(cleanUsername)) {
            throw new IllegalArgumentException("Username sudah digunakan: " + cleanUsername);
        }

        // Generate Access Key acak (contoh format: QZ-8492-X9)
        String rawAccessKey = generateRawAccessKey();
        String hashedKey = passwordEncoder.encode(rawAccessKey);

        // Validasi role yang diizinkan (default: ROLE_USER)
        String assignedRole = ("ROLE_MAKER".equals(role)) ? "ROLE_MAKER" : "ROLE_USER";

        User newUser = new User(
                cleanUsername,
                (displayName == null || displayName.isBlank()) ? cleanUsername : displayName.trim(),
                hashedKey,
                assignedRole
        );

        User savedUser = userRepository.save(newUser);
        return new RegistrationResult(savedUser, rawAccessKey);
    }

    /**
     * Memverifikasi login Hybrid Handle + Access Key dengan Progressive Delay.
     */
    public User authenticateUser(String username, String rawAccessKey) {
        String cleanUsername = username.trim();

        long cooldown = loginAttemptService.getRemainingCooldownSeconds(cleanUsername);
        if (cooldown > 0) {
            throw new IllegalStateException("Terlalu banyak percobaan. Silakan tunggu " + cooldown + " detik.");
        }

        User user = userRepository.findByUsername(cleanUsername)
                .orElseThrow(() -> new IllegalArgumentException("Username tidak ditemukan."));

        if (!passwordEncoder.matches(rawAccessKey, user.getAccessKeyHash())) {
            loginAttemptService.recordFailedAttempt(cleanUsername);
            throw new IllegalArgumentException("Access Key / PIN salah.");
        }

        loginAttemptService.resetAttempts(cleanUsername);
        return user;
    }

    // Mengubah nama tampilan di papan peringkat tanpa mengubah username login
    @Transactional
    public User updateDisplayName(Long userId, String newDisplayName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User tidak ditemukan."));
        user.setDisplayName(newDisplayName.trim());
        return userRepository.save(user);
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    private String generateRawAccessKey() {
        StringBuilder sb = new StringBuilder("QZ-");
        for (int i = 0; i < 4; i++) {
            sb.append(KEY_CHARS.charAt(RANDOM.nextInt(KEY_CHARS.length())));
        }
        sb.append("-");
        for (int i = 0; i < 2; i++) {
            sb.append(KEY_CHARS.charAt(RANDOM.nextInt(KEY_CHARS.length())));
        }
        return sb.toString();
    }

    // Record pembantu untuk membawa objek User + Access Key mentah saat registrasi
    public record RegistrationResult(User user, String rawAccesskey) {}
}

