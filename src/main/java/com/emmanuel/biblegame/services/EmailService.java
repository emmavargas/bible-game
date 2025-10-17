package com.emmanuel.biblegame.services;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmailService {
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Transactional(readOnly = true)
    public void sendEmail(String to, String token) {

        String body = "https://desafio-biblico.emmanueldev.com.ar/reset-password?token=" + token;
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Recuperación de contraseña - Bible Game");
        message.setText("Ingresa al siguiente enlace para restablecer tu contraseña: " + body);
        message.setFrom("notificaciones.general.web@gmail.com");
        mailSender.send(message);
    }

}
