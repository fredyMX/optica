package com.ejemplo.optiva.controller;

import com.ejemplo.optiva.model.Configuracion;
import com.ejemplo.optiva.service.ConfiguracionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ConfiguracionController {

    @Autowired
    private ConfiguracionService configuracionService;

    @GetMapping("/configuracion")
    public String mostrarConfiguracion(Model model, Authentication auth) {
        Configuracion config = configuracionService.getConfiguracion();
        model.addAttribute("configuracion", config);
        model.addAttribute("username", auth.getName());
        return "configuracion";
    }

    @PostMapping("/configuracion/guardar")
    public String guardarConfiguracion(Configuracion configuracion, RedirectAttributes redirectAttributes) {
        configuracionService.guardarConfiguracion(configuracion);
        redirectAttributes.addFlashAttribute("mensaje", "Configuración guardada correctamente.");
        return "redirect:/configuracion";
    }

    @PostMapping("/configuracion/cambiar-password")
    public String cambiarPassword(@RequestParam("newPassword") String newPassword,
            @RequestParam("confirmPassword") String confirmPassword,
            RedirectAttributes redirectAttributes) {
        if (newPassword == null || newPassword.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "La contraseña no puede estar vacía.");
        } else if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Las contraseñas no coinciden.");
        } else {
            // En un sistema real, aquí se actualizaría en la base de datos
            redirectAttributes.addFlashAttribute("mensaje", "Contraseña cambiada correctamente.");
        }
        return "redirect:/configuracion";
    }
}