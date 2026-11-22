package backend.service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remitente;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // Función de prueba para corroborar la conexión SMTP.
    public void enviarTest(String destinatario, String asunto, String texto) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(destinatario);
        mensaje.setSubject(asunto);
        mensaje.setText(texto);
        mailSender.send(mensaje);
    }

    // Envía el correo de verificación con HTML estilizado.
    // El código va en el asunto para que Gmail muestre el panel "Copiar código".
    public void enviarCodigo(String destinatario, String codigo) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

            helper.setFrom(remitente);
            helper.setTo(destinatario);
            // Poner el código en el asunto activa el panel de "Copiar código" en Gmail
            helper.setSubject(codigo + " es tu código de verificación — Minesweeper");
            helper.setText(construirHtml(codigo, destinatario), true); // true = es HTML

            mailSender.send(mimeMessage);
        } catch (MessagingException e) {
            throw new RuntimeException("Error al enviar el correo de verificación", e);
        }
    }

    // Construye el HTML del correo con estilos inline (los clientes de correo
    // no soportan CSS externo ni <style> en muchos casos).
    private String construirHtml(String codigo, String destinatario) {

        // Separar cada dígito para mostrarlo estilo "cajita"
        StringBuilder digitosHtml = new StringBuilder();
        for (char digito : codigo.toCharArray()) {
            digitosHtml.append(
                "<td style=\""
                + "width:44px;height:52px;"
                + "background-color:#1b1b1b;"
                + "border:2px solid #3a3a3a;"
                + "border-radius:8px;"
                + "text-align:center;vertical-align:middle;"
                + "font-family:'Courier New',monospace;"
                + "font-size:28px;font-weight:bold;"
                + "color:#ffffff;"
                + "letter-spacing:0;"
                + "\">" + digito + "</td>"
            );
        }

        return "<!DOCTYPE html>"
            + "<html lang=\"es\">"
            + "<head><meta charset=\"UTF-8\"></head>"
            + "<body style=\"margin:0;padding:0;background-color:#0d0d0d;font-family:system-ui,-apple-system,'Segoe UI',sans-serif;\">"

            // Contenedor principal
            + "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" style=\"background-color:#0d0d0d;padding:40px 20px;\">"
            + "<tr><td align=\"center\">"
            + "<table role=\"presentation\" width=\"500\" cellpadding=\"0\" cellspacing=\"0\" style=\""
            +   "background-color:#1b1b1b;border:1px solid #3a3a3a;border-radius:12px;overflow:hidden;\">"

            // --- Header con nombre del juego ---
            + "<tr><td style=\"background-color:#e63946;padding:24px 32px;text-align:center;\">"
            +   "<span style=\"font-size:22px;font-weight:bold;color:#ffffff;letter-spacing:1px;\">💣 MINESWEEPER</span>"
            + "</td></tr>"

            // --- Cuerpo ---
            + "<tr><td style=\"padding:36px 32px 20px;\">"

            // Saludo
            +   "<p style=\"color:#e8e8e8;font-size:16px;margin:0 0 8px;\">"
            +     "Hola,"
            +   "</p>"
            +   "<p style=\"color:#8a8a8a;font-size:14px;margin:0 0 28px;line-height:1.6;\">"
            +     "Ingresá el siguiente código para verificar tu cuenta. "
            +     "El código vence en <strong style=\"color:#e8e8e8;\">15 minutos</strong>."
            +   "</p>"

            // Panel del código con dígitos separados
            +   "<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" "
            +     "style=\"background-color:#121212;border:1px solid #3a3a3a;border-radius:10px;margin-bottom:28px;\">"
            +   "<tr><td style=\"padding:24px;text-align:center;\">"
            +     "<p style=\"color:#8a8a8a;font-size:11px;text-transform:uppercase;letter-spacing:1.5px;margin:0 0 16px;\">Código de verificación</p>"
            +     "<table role=\"presentation\" cellpadding=\"0\" cellspacing=\"6\" align=\"center\">"
            +     "<tr>" + digitosHtml.toString() + "</tr>"
            +     "</table>"
            +   "</td></tr>"
            +   "</table>"

            // Aviso de seguridad
            +   "<p style=\"color:#8a8a8a;font-size:12px;margin:0;line-height:1.6;\">"
            +     "Si no creaste una cuenta en Minesweeper, podés ignorar este correo."
            +   "</p>"

            + "</td></tr>"

            // --- Footer ---
            + "<tr><td style=\"padding:20px 32px 24px;border-top:1px solid #2a2a2a;text-align:center;\">"
            +   "<p style=\"color:#555555;font-size:11px;margin:0;\">"
            +     "Este correo fue enviado a " + destinatario
            +   "</p>"
            + "</td></tr>"

            + "</table>"
            + "</td></tr></table>"
            + "</body></html>";
    }

}
