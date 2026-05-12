package com.sgr_project.demo.common;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void enviarCredencialesCliente(String to, String username, String rawPassword) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject("Bienvenido a Soluciones Gráficas Risco - Tus Credenciales");
        message.setText("¡Hola!\n\n"
                + "Se ha creado tu cuenta como cliente en el sistema de Soluciones Gráficas Risco.\n"
                + "A continuación, te enviamos tus credenciales de acceso:\n\n"
                + "Usuario (Correo): " + username + "\n"
                + "Contraseña Temporal: " + rawPassword + "\n\n"
                + "Te recomendamos iniciar sesión y cambiar tu contraseña lo antes posible.\n\n"
                + "Atentamente,\n"
                + "El equipo de Soluciones Gráficas Risco S.A.C.");

        mailSender.send(message);
    }
}
