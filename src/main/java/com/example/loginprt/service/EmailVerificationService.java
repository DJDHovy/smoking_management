package com.example.loginprt.service;

import com.example.loginprt.models.EmailVerification;
import com.example.loginprt.repository.EmailVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private final EmailVerificationRepository repo;
    private final JavaMailSender mailSender;

    // 1) 코드 요청
    public void requestCode(String email) {
        String code = String.format("%06d", new Random().nextInt(999999));
        String hash = DigestUtils.sha256Hex(code);

        EmailVerification ev = new EmailVerification();
        ev.setEmail(email);
        ev.setCodeHash(hash);
        ev.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        ev.setUsed(false);
        ev.setCreatedAt(LocalDateTime.now());
        repo.save(ev);

        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(email);
        msg.setSubject("인증 코드");
        msg.setText("인증 코드: " + code);
        mailSender.send(msg);
    }

    // 2) 코드 검증
    public boolean verifyCode(String email, String code) {
        Optional<EmailVerification> latest = repo.findTopByEmailOrderByCreatedAtDesc(email);
        if (latest.isEmpty()) return false;

        EmailVerification ev = latest.get();
        if (ev.isUsed() || ev.getExpiresAt().isBefore(LocalDateTime.now())) return false;

        String hash = DigestUtils.sha256Hex(code);
        if (!ev.getCodeHash().equals(hash)) return false;

        ev.setUsed(true);
        repo.save(ev);
        return true;
    }
}
