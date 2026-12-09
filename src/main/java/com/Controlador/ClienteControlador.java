package com.Controlador;

import com.Entidad.Cliente;
import com.Servicio.ClienteServicio;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import com.MongoDB.Documento.ClienteInfo;
import java.util.List;

import java.util.Map;

/**
 * Controlador para operaciones del USUARIO ACTUAL autenticado
 * Endpoints: /clientes/mi-perfil/*
 * Usado por: mi_cuenta.html (sección completar perfil)
 *
 * Para operaciones administrativas por ID, ver ClientePerfilControlador
 */
@Controller
@RequestMapping("/clientes")
public class ClienteControlador {

    private final ClienteServicio clienteServicio;

    public ClienteControlador(ClienteServicio clienteServicio) {
        this.clienteServicio = clienteServicio;
    }

    @PostMapping("/mi-perfil/completar")
    @ResponseBody
    public ResponseEntity<?> completarMiPerfil(@AuthenticationPrincipal User user,
                                               @RequestBody CompletarPerfilRequest req) {
        var cliente = clienteServicio.completarPerfilCliente(
                user.getUsername(),
                toCliente(req),
                req.preferencias(),
                req.comentarioInicial()
        );
        return ResponseEntity.ok(cliente.getIdCliente());
    }

    @GetMapping("/mi-perfil")
    @ResponseBody
    public ResponseEntity<?> miPerfil(@AuthenticationPrincipal User user) {
        var perfil = clienteServicio.obtenerPerfilPorUsuario(user.getUsername());
        return ResponseEntity.ok(perfil);
    }

    public record CompletarPerfilRequest(String nombre, String email, String telefono,
                                         Map<String, Object> preferencias, String comentarioInicial) {}

    private Cliente toCliente(CompletarPerfilRequest req) {
        Cliente c = new Cliente();
        c.setNombre(req.nombre());
        c.setEmail(req.email());
        c.setTelefono(req.telefono());
        return c;
    }

    //Devuelve solo la lista de comentarios del usuario logueado
    @GetMapping("/mi-perfil/comentarios")
    @ResponseBody
    public ResponseEntity<List<ClienteInfo.Comentario>> misComentarios(@AuthenticationPrincipal User user) {
        String emailActual = user.getUsername();
        List<ClienteInfo.Comentario> comentarios = clienteServicio.listarComentariosPropios(emailActual);

        return ResponseEntity.ok(comentarios);
    }
}