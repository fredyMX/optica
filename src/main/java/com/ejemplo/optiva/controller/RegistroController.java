package com.ejemplo.optiva.controller;

import com.ejemplo.optiva.model.Usuario;
import com.ejemplo.optiva.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistroController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

   // Muestra el formulario de registro (GET)
    @GetMapping("/registro")
    public String mostrarFormularioRegistro() {
        return "registro";
    }

    // Procesa el registro (POST)
    @PostMapping("/registro")
    public String registrarUsuario(@RequestParam String username,
                                   @RequestParam String password,
                                   @RequestParam String nombre,
                                   @RequestParam String email,
                                   Model model) {
        if (usuarioRepository.existsByUsername(username)) {
            model.addAttribute("error", "El nombre de usuario ya existe");
            return "registro";
        }

        Usuario usuario = new Usuario();
        usuario.setUsername(username);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol("CLIENTE");
        usuario.setNombre(nombre);
        usuario.setEmail(email);

        usuarioRepository.save(usuario);
        return "redirect:/login?registrado";
    }
}