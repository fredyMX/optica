package com.ejemplo.optiva.controller;

import com.ejemplo.optiva.model.Cita;
import com.ejemplo.optiva.model.EstadoCita;
import com.ejemplo.optiva.model.Paciente;
import com.ejemplo.optiva.repository.CitaRepository;
import com.ejemplo.optiva.repository.PacienteRepository;
import com.ejemplo.optiva.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private PacienteRepository pacienteRepository;

    @Autowired
    private EmailService emailService;

    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {
        long totalPacientes = pacienteRepository.count();
        long citasPendientes = citaRepository.countByEstado(EstadoCita.PENDIENTE);
        long citasHoy = citaRepository.countByFechaAndEstado(LocalDate.now(), EstadoCita.CONFIRMADA);

        model.addAttribute("totalPacientes", totalPacientes);
        model.addAttribute("citasPendientes", citasPendientes);
        model.addAttribute("citasHoy", citasHoy);
        model.addAttribute("username", auth.getName());

        List<Paciente> pacientesHoy = pacienteRepository.findByFechaConsulta(LocalDate.now());
        model.addAttribute("pacientesHoy", pacientesHoy);
        return "admin/dashboard";
    }

    @GetMapping("/citas")
    public String listarCitas(@RequestParam(required = false) String estado, Model model) {
        List<Cita> citas;
        if (estado != null && !estado.isEmpty()) {
            try {
                EstadoCita estadoEnum = EstadoCita.valueOf(estado.toUpperCase());
                citas = citaRepository.findByEstado(estadoEnum);
            } catch (IllegalArgumentException e) {
                citas = citaRepository.findAll();
            }
        } else {
            citas = citaRepository.findAll();
        }
        model.addAttribute("citas", citas);
        model.addAttribute("estadoSeleccionado", estado);
        return "admin/citas";
    }

    @PostMapping("/cita/cambiar-estado/{id}")
    public String cambiarEstadoCita(@PathVariable Long id,
            @RequestParam EstadoCita nuevoEstado,
            RedirectAttributes redirectAttributes) {
        logger.info(">>> Recibida petición para cambiar cita ID: {} a estado: {}", id, nuevoEstado);

        try {
            Cita cita = citaRepository.findById(id).orElseThrow();
            EstadoCita estadoAnterior = cita.getEstado();
            logger.info("Estado anterior de la cita: {}", estadoAnterior);

            // Guardar el email del cliente antes de modificar (por si se pierde)
            String emailCliente = null;
            String nombrePaciente = cita.getNombrePaciente();
            String fechaStr = "";
            String horaStr = "";

            if (cita.getUsuario() != null) {
                emailCliente = cita.getUsuario().getEmail();
                logger.info("Email del cliente: {}", emailCliente);
            } else {
                logger.warn("⚠️ La cita ID {} no tiene usuario asociado", id);
            }

            // Actualizar estado
            cita.setEstado(nuevoEstado);
            citaRepository.save(cita);
            logger.info("✅ Cita actualizada a: {}", nuevoEstado);

            // Si el nuevo estado es CONFIRMADA o RECHAZADA, enviar correo
            if ((nuevoEstado == EstadoCita.CONFIRMADA || nuevoEstado == EstadoCita.RECHAZADA)
                    && emailCliente != null && !emailCliente.isEmpty()) {

                // Formatear fecha y hora
                DateTimeFormatter formatterFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                DateTimeFormatter formatterHora = DateTimeFormatter.ofPattern("HH:mm");

                if (cita.getFecha() != null) {
                    fechaStr = cita.getFecha().format(formatterFecha);
                } else {
                    fechaStr = "No especificada";
                }

                if (cita.getHora() != null) {
                    horaStr = cita.getHora().format(formatterHora);
                } else {
                    horaStr = "No especificada";
                }

                // Enviar correo según el estado
                if (nuevoEstado == EstadoCita.CONFIRMADA) {
                    logger.info("📧 Enviando correo de CONFIRMACIÓN a: {}", emailCliente);
                    emailService.enviarCorreoConfirmacion(emailCliente, nombrePaciente, fechaStr, horaStr);
                    redirectAttributes.addFlashAttribute("mensaje",
                            "Cita confirmada y correo enviado a " + emailCliente);
                } else if (nuevoEstado == EstadoCita.RECHAZADA) {
                    logger.info("📧 Enviando correo de RECHAZO a: {}", emailCliente);
                    emailService.enviarCorreoRechazo(emailCliente, nombrePaciente, fechaStr, horaStr);
                    redirectAttributes.addFlashAttribute("mensaje",
                            "Cita rechazada y correo enviado a " + emailCliente);
                }

            } else if (emailCliente == null || emailCliente.isEmpty()) {
                logger.warn("⚠️ No se pudo enviar correo porque el cliente no tiene email registrado. ID de cita: {}",
                        id);
                redirectAttributes.addFlashAttribute("mensaje",
                        "Cita actualizada a " + nuevoEstado + " (sin correo: cliente sin email)");
            } else {
                redirectAttributes.addFlashAttribute("mensaje", "Cita actualizada a " + nuevoEstado);
            }

        } catch (Exception e) {
            logger.error("❌ Error al actualizar la cita: ", e);
            redirectAttributes.addFlashAttribute("error", "Error al actualizar la cita: " + e.getMessage());
            e.printStackTrace();
        }

        return "redirect:/admin/citas";
    }
}