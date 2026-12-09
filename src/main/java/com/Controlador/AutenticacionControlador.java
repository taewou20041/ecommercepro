package com.Controlador;

import com.Servicio.AutenticacionServicio;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class AutenticacionControlador {

    private final AutenticacionServicio autenticacionServicio;

    public AutenticacionControlador(AutenticacionServicio autenticacionServicio) {
        this.autenticacionServicio = autenticacionServicio;
    }

    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    @GetMapping("/registro")
    public String mostrarRegistro() {
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@RequestParam String nombreUsuario,
                            @RequestParam String contrasena,
                            @RequestParam(required = false) String nombre,
                            @RequestParam(required = false) String email,
                            @RequestParam(required = false) String telefono,
                            Model modelo) {
        try {
            autenticacionServicio.registrarUsuarioBasico(nombreUsuario, contrasena, nombre, email, telefono);
            modelo.addAttribute("mensaje", "Registro exitoso. Ahora puedes iniciar sesión.");
            return "login";
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
            return "registro";
        }
    }
}