package com.ejemplo.optiva.controller;

import com.ejemplo.optiva.model.Cita;
import com.ejemplo.optiva.model.EstadoCita;
import com.ejemplo.optiva.model.Usuario;
import com.ejemplo.optiva.repository.CitaRepository;
import com.ejemplo.optiva.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cliente")
public class ClienteController {

    @Autowired
    private CitaRepository citaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {
        Usuario usuario = usuarioRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        long misCitas = citaRepository.countByUsuarioId(usuario.getId());
        model.addAttribute("misCitas", misCitas);
        model.addAttribute("username", auth.getName());
        return "cliente/dashboard";
    }

    @GetMapping("/citas")
    public String misCitas(Authentication auth, Model model) {
        Usuario usuario = usuarioRepository.findByUsername(auth.getName())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        List<Cita> citas = citaRepository.findByUsuarioId(usuario.getId());
        model.addAttribute("citas", citas);
        model.addAttribute("username", auth.getName());
        return "cliente/citas";
    }

    @GetMapping("/nueva-cita")
    public String nuevaCita(Model model) {
        model.addAttribute("cita", new Cita());
        return "cliente/nueva-cita";
    }

    @PostMapping("/guardar-cita")
    public String guardarCita(@ModelAttribute Cita cita,
            Authentication auth,
            RedirectAttributes redirectAttributes) {
        try {
            Usuario usuario = usuarioRepository.findByUsername(auth.getName())
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            cita.setUsuario(usuario);
            cita.setEstado(EstadoCita.PENDIENTE);
            citaRepository.save(cita);
            redirectAttributes.addFlashAttribute("mensaje", "Cita agendada correctamente.");
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Error al guardar la cita: " + e.getMessage());
        }
        return "redirect:/cliente/citas";
    }
}