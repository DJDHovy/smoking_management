package com.example.loginprt.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import jakarta.mail.internet.MimeMessage;

@Configuration
@ConditionalOnProperty(prefix = "app.mail", name = "enabled", havingValue = "false", matchIfMissing = true)
public class NoMailConfig {

    @Bean
    public JavaMailSender javaMailSender() {
        return new JavaMailSender() {
            @Override public MimeMessage createMimeMessage() { return new jakarta.mail.internet.MimeMessage((jakarta.mail.Session) null); }
            @Override public MimeMessage createMimeMessage(java.io.InputStream contentStream) { try { return new jakarta.mail.internet.MimeMessage(null, contentStream); } catch (Exception e) { throw new RuntimeException(e); } }
            @Override public void send(MimeMessage mimeMessage) { /* no-op */ }
            @Override public void send(MimeMessage... mimeMessages) { /* no-op */ }
            @Override public void send(SimpleMailMessage simpleMessage) { /* no-op */ }
            @Override public void send(SimpleMailMessage... simpleMessages) { /* no-op */ }
        };
    }
}
