package com.ejemplo.optiva.controller;

import com.ejemplo.optiva.model.Paciente;
import com.ejemplo.optiva.repository.PacienteRepository;

import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.beans.PropertyEditorSupport;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Controller
public class PacienteController {

    @Autowired
    private PacienteRepository pacienteRepository;

    // Página principal
    @GetMapping("/")
    public String home(Authentication auth) {
        if (auth != null && auth.isAuthenticated()) {
            String role = auth.getAuthorities().iterator().next().getAuthority();
            if (role.equals("ROLE_ADMIN")) {
                return "redirect:/admin/dashboard";
            } else if (role.equals("ROLE_CLIENTE")) {
                return "redirect:/cliente/dashboard";
            }
        }
        return "redirect:/login";
    }

    // Mostrar formulario para nuevo paciente
    @GetMapping("/paciente/nuevo")
    public String nuevoPaciente(Model model) {
        Paciente paciente = new Paciente();
        paciente.setFechaConsulta(LocalDate.now());
        paciente.setHoraConsulta(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        paciente.setEstado("Activo"); // ← aquí
        model.addAttribute("paciente", paciente);
        model.addAttribute("accion", "nuevo");
        return "formulario";
    }

    // Guardar nuevo paciente
    @PostMapping("/paciente/guardar")
    public String guardarPaciente(@ModelAttribute Paciente paciente, RedirectAttributes redirectAttributes) {
        if (paciente.getFechaConsulta() == null) {
            paciente.setFechaConsulta(LocalDate.now());
        }
        if (paciente.getHoraConsulta() == null || paciente.getHoraConsulta().isEmpty()) {
            paciente.setHoraConsulta(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        }
        if (paciente.getEstado() == null || paciente.getEstado().isEmpty()) {
            paciente.setEstado("Activo");
        }
        pacienteRepository.save(paciente);
        redirectAttributes.addFlashAttribute("mensaje", "Paciente registrado correctamente.");
        return "redirect:/paciente/lista";
    }

    // Listar todos los pacientes
    @GetMapping("/paciente/lista")
    public String listarPacientes(@RequestParam(required = false) String estado, Model model) {
        List<Paciente> pacientes;
        if (estado != null && !estado.isEmpty()) {
            pacientes = pacienteRepository.findByEstado(estado);
        } else {
            pacientes = pacienteRepository.findAll();
        }

        long activos = pacienteRepository.countByEstado("Activo");
        long terminados = pacienteRepository.countByEstado("Terminado");

        model.addAttribute("pacientes", pacientes);
        model.addAttribute("pacientesActivos", activos);
        model.addAttribute("pacientesTerminados", terminados);
        model.addAttribute("filtroEstado", estado);
        return "lista";
    }

    // Mostrar formulario de edición
    @GetMapping("/paciente/editar/{id}")
    public String editarPaciente(@PathVariable Long id, Model model) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));
        model.addAttribute("paciente", paciente);
        model.addAttribute("accion", "editar");
        return "formulario";
    }

    // Actualizar paciente
    @PostMapping("/paciente/editar/{id}")
    public String actualizarPaciente(@PathVariable Long id, @ModelAttribute Paciente paciente) {
        // Si por algún motivo el estado viene vacío, lo dejamos como "Activo"
        if (paciente.getEstado() == null || paciente.getEstado().isEmpty()) {
            paciente.setEstado("Activo");
        }
        paciente.setId(id);
        pacienteRepository.save(paciente);
        return "redirect:/paciente/lista";
    }

    // Eliminar paciente
    @GetMapping("/paciente/eliminar/{id}")
    public String eliminarPaciente(@PathVariable Long id) {
        pacienteRepository.deleteById(id);
        return "redirect:/paciente/lista";
    }

    @PostMapping("/paciente/cambiar-estado/{id}")
    public String cambiarEstado(@PathVariable Long id, @RequestParam String nuevoEstado) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Paciente no encontrado"));
        paciente.setEstado(nuevoEstado);
        pacienteRepository.save(paciente);
        return "redirect:/paciente/lista";
    }

    @GetMapping("/paciente/pdf-consultas-hoy")
    public ResponseEntity<?> generarPdfConsultasHoy() {
        try {
            Logger logger = LoggerFactory.getLogger(getClass());
            logger.info("Generando PDF de consultas de hoy");

            LocalDate hoy = LocalDate.now();
            List<Paciente> pacientesHoy = pacienteRepository.findByFechaConsulta(hoy);
            logger.info("Pacientes encontrados hoy: {}", pacientesHoy.size());

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("Óptica Vázquez"));
            document.add(new Paragraph("Consultas del día: " + hoy.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);

            table.addCell("Nombre");
            table.addCell("Teléfono");
            table.addCell("Hora");

            if (pacientesHoy.isEmpty()) {
                table.addCell("No hay pacientes registrados hoy.");
                table.addCell("");
                table.addCell("");
            } else {
                for (Paciente p : pacientesHoy) {
                    String nombre = p.getNombre() != null ? p.getNombre() : "—";
                    String telefono = p.getTelefono() != null ? p.getTelefono() : "—";
                    String hora = p.getHoraConsulta() != null ? p.getHoraConsulta() : "—";
                    table.addCell(nombre);
                    table.addCell(telefono);
                    table.addCell(hora);
                }
            }

            document.add(table);
            // CORREGIDO: usar LocalDateTime en lugar de LocalDate
            document.add(new Paragraph("Reporte generado el "
                    + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
            document.close();

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("filename", "consultas_hoy.pdf");

            logger.info("PDF generado exitosamente");
            return new ResponseEntity<>(out.toByteArray(), headers, HttpStatus.OK);

        } catch (DocumentException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al crear el documento PDF: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error inesperado al generar el PDF: " + e.getMessage());
        }
    }

    @InitBinder
    public void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(LocalDate.class, new PropertyEditorSupport() {
            @Override
            public void setAsText(String text) throws IllegalArgumentException {
                if (text == null || text.trim().isEmpty()) {
                    setValue(null);
                } else {
                    setValue(LocalDate.parse(text));
                }
            }
        });
    }
}