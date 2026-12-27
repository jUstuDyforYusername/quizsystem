package com.example.quizsystem.service;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class LoginAttemptService {
    
    private static class AttemptInfo {
        int failedAttempts = 0;
        LocalDateTime lockedUntil = null;
    }

    // Menyimpan riwayat percobaan gagal per username secara thread-safe
    private final Map<String, AttemptInfo> attemptsCache = new ConcurrentHashMap<>();

    // Mencatat kegagalan login dan menghitung jeda waktu bertahap (Progressive Delay)
    public void recordFailedAttempt(String username) {
        String key = username.toLowerCase();
        AttemptInfo info = attemptsCache.computeIfAbsent(key, k -> new AttemptInfo());
        info.failedAttempts++;

        int delaySeconds = calculateDelaySeconds(info.failedAttempts);
        if (delaySeconds > 0) {
            info.lockedUntil = LocalDateTime.now().plusSeconds(delaySeconds);
        }
    }

    // Menghapus catatan kegagalan setelah user berhasil login
    public void resetAttempts(String username) {
        attemptsCache.remove(username.toLowerCase());
    }

    // Mengecek apakah user masih berada dalam masa tunggu (cooldown)
    public long getRemainingCooldownSeconds(String username) {
        AttemptInfo info = attemptsCache.get(username.toLowerCase());
        if (info == null || info.lockedUntil == null) {
            return 0;
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(info.lockedUntil)) {
            return Duration.between(now, info.lockedUntil).getSeconds() + 1;
        }
        return 0;
    }

    // Menentukan apakah Smart CAPTCHA perlu dimunculkan (mulai salah ke-4)
    public boolean isCaptchaRequired(String username) {
        AttemptInfo info = attemptsCache.get(username.toLowerCase());
        return info != null && info.failedAttempts >= 4;
    }

    private int calculateDelaySeconds(int failedAttempts) {
        if (failedAttempts <= 3) return 0;  // Salah 1-3x: tanpa jeda
        if (failedAttempts == 4) return 3;  // Salah ke-4: jeda 3 detik
        if (failedAttempts == 5) return 10; // Salah ke-5: jeda 10 detik
        return 30;                          // Salah >=6x: jeda 30 detik
    }
}
