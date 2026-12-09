package com.Controlador;

import com.DTO.ClientePerfilDTO;
import com.Servicio.ClientePerfilServicio;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controlador para consultas ADMINISTRATIVAS de perfil por ID
 * Endpoints: /api/perfil/{idCliente}/*
 * Usado por: mi_cuenta.js (cargar comentarios y preferencias)
 * Integra PostgreSQL + MongoDB
 *
 * Para operaciones del usuario actual, ver ClienteControlador
 *
 * Seguridad: cada cliente solo puede ver o modificar SU propio perfil; el administrador, cualquiera.
 */
@RestController
@RequestMapping("/api/perfil")
@RequiredArgsConstructor
public class ClientePerfilControlador {

    private final ClientePerfilServicio perfilServicio;

    @GetMapping("/{idCliente}")
    public ResponseEntity<ClientePerfilDTO> obtenerPerfil(@PathVariable Long idCliente, Authentication auth) {
        if (!puedeAcceder(idCliente, auth)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return perfilServicio.obtenerPerfilCompleto(idCliente)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{idCliente}/comentarios")
    public ResponseEntity<Void> agregarComentario(
            @PathVariable Long idCliente,
            @RequestBody ComentarioRequest request,
            Authentication auth) {
        if (!puedeAcceder(idCliente, auth)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        if (request.getTexto() == null || request.getTexto().isBlank()) return ResponseEntity.badRequest().build();
        perfilServicio.agregarComentario(idCliente, request.getTexto());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{idCliente}/preferencias")
    public ResponseEntity<Void> actualizarPreferencias(
            @PathVariable Long idCliente,
            @RequestBody Map<String, Object> preferencias,
            Authentication auth) {
        if (!puedeAcceder(idCliente, auth)) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        perfilServicio.actualizarPreferencias(idCliente, preferencias);
        return ResponseEntity.ok().build();
    }

    private boolean puedeAcceder(Long idCliente, Authentication auth) {
        if (auth == null) return false;
        boolean esAdmin = auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        return esAdmin || perfilServicio.perteneceAlUsuario(idCliente, auth.getName());
    }

    @Data
    public static class ComentarioRequest {
        private String texto;
    }
}

