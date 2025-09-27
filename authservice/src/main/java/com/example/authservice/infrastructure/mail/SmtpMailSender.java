package com.example.authservice.infrastructure.mail;

import com.example.authservice.application.port.MailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Component
@Profile("prod")
public class SmtpMailSender implements MailSender {
    
    private final JavaMailSender mailSender;
    private final String fromEmail;
    private final String fromName;
    
    public SmtpMailSender(JavaMailSender mailSender,
                         @Value("${app.mail.from-email}") String fromEmail,
                         @Value("${app.mail.from-name}") String fromName) {
        this.mailSender = mailSender;
        this.fromEmail = fromEmail;
        this.fromName = fromName;
    }

    @Override
    public void sendMagicLink(String toEmail, String magicUrl, Instant expiresAt) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("Link de Acesso - " + fromName);
            
            String formattedExpiresAt = expiresAt.atZone(ZoneId.systemDefault())
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm"));
            
            String emailBody = String.format("""
                Olá!
                
                Você solicitou um link de acesso para sua conta.
                
                Clique no link abaixo para fazer login:
                %s
                
                Este link expira em: %s
                
                Se você não solicitou este link, ignore este e-mail.
                
                Atenciosamente,
                Equipe %s
                """, magicUrl, formattedExpiresAt, fromName);
            
            message.setText(emailBody);
            
            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao enviar e-mail: " + e.getMessage(), e);
        }
    }
}
