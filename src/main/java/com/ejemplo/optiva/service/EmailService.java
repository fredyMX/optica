package com.ejemplo.optiva.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    // Método para confirmación
    public void enviarCorreoConfirmacion(String destinatario, String nombrePaciente, String fecha, String hora) {
        logger.info("Intentando enviar correo a: {}", destinatario);
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(destinatario);
            mensaje.setSubject("✅ Cita confirmada - Óptica Vázquez");
            mensaje.setText(
                    "Hola,\n\n" +
                            "Tu cita ha sido CONFIRMADA exitosamente.\n\n" +
                            "📅 Fecha: " + fecha + "\n" +
                            "🕐 Hora: " + hora + "\n" +
                            "👤 Paciente: " + nombrePaciente + "\n\n" +
                            "Te esperamos en:\n" +
                            "Óptica Vázquez\n" +
                            "Av. Aureliano Ramos Nº125 El Sol, CD. Neza.\n\n" +
                            "¡Gracias por confiar en nosotros!\n\n" +
                            "Atentamente,\n" +
                            "Óptica Vázquez");
            mailSender.send(mensaje);
            logger.info("Correo enviado exitosamente a: {}", destinatario);
        } catch (Exception e) {
            logger.error("Error al enviar correo a {}: {}", destinatario, e.getMessage());
            e.printStackTrace();
        }
    }

    // Método para rechazo (agregar este)
    public void enviarCorreoRechazo(String destinatario, String nombrePaciente, String fecha, String hora) {
        try {
            SimpleMailMessage mensaje = new SimpleMailMessage();
            mensaje.setTo(destinatario);
            mensaje.setSubject("❌ Cita rechazada - Óptica Vázquez");
            mensaje.setText(
                    "Hola,\n\n" +
                            "Lamentamos informarte que tu cita ha sido RECHAZADA.\n\n" +
                            "📅 Fecha solicitada: " + fecha + "\n" +
                            "🕐 Hora: " + hora + "\n" +
                            "👤 Paciente: " + nombrePaciente + "\n\n" +
                            "Si deseas reagendar, por favor contáctanos al:\n" +
                            "📞 Tel: 55 8 36 86 73 0\n\n" +
                            "Atentamente,\n" +
                            "Óptica Vázquez");
            mailSender.send(mensaje);
            logger.info("Correo de rechazo enviado a: {}", destinatario);
        } catch (Exception e) {
            logger.error("Error al enviar correo de rechazo a {}: {}", destinatario, e.getMessage());
            e.printStackTrace();
        }
    }
}