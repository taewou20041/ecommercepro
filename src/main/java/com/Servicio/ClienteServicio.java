package com.Servicio;
import com.Entidad.Cliente;
import com.Entidad.Usuario;
import com.MongoDB.Documento.ClienteInfo;
import com.MongoDB.Repositorio.ClienteInfoRepositorio;
import com.Repositorio.ClienteRepositorio;
import com.Repositorio.PedidoRepositorio;
import com.Repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Servicio para operaciones del USUARIO AUTENTICADO actual
 * Usado por: ClienteControlador (/clientes/mi-perfil)
 * Para operaciones administrativas por ID, ver ClientePerfilServicio
 */
@Service
public class ClienteServicio {

    private final ClienteRepositorio clienteRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final ClienteInfoRepositorio clienteInfoRepositorio;
    private final PedidoRepositorio pedidoRepositorio;

    public ClienteServicio(ClienteRepositorio clienteRepositorio,
                           UsuarioRepositorio usuarioRepositorio,
                           ClienteInfoRepositorio clienteInfoRepositorio,
                           PedidoRepositorio pedidoRepositorio) {
        this.clienteRepositorio = clienteRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.clienteInfoRepositorio = clienteInfoRepositorio;
        this.pedidoRepositorio = pedidoRepositorio;
    }

    // ============= CUS-08 Gestionar Clientes (administrador) =============

    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return clienteRepositorio.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Cliente> obtener(Long idCliente) {
        return clienteRepositorio.findById(idCliente);
    }

    /**
     * Elimina un cliente junto con su cuenta de usuario y su documento en MongoDB.
     * Si tiene pedidos no se elimina, para conservar el historial de ventas.
     */
    @Transactional
    public boolean eliminarCliente(Long idCliente) {
        if (!clienteRepositorio.existsById(idCliente)) return false;
        if (pedidoRepositorio.existsByCliente_IdCliente(idCliente)) {
            throw new IllegalStateException(
                    "Este cliente tiene pedidos registrados y no se puede eliminar sin perder el historial de ventas.");
        }
        usuarioRepositorio.deleteAll(usuarioRepositorio.findByCliente_IdCliente(idCliente));
        clienteInfoRepositorio.findByIdCliente(idCliente).ifPresent(clienteInfoRepositorio::delete);
        clienteRepositorio.deleteById(idCliente);
        return true;
    }

    @Transactional
    public Cliente completarPerfilCliente(String emailOUsername, Cliente datos, Map<String, Object> preferenciasIniciales, String comentarioInicial) {
        // Intentar buscar por email primero (usado en login), luego por nombre de usuario
        var usuarioOpt = usuarioRepositorio.findByCliente_Email(emailOUsername);
        if (usuarioOpt.isEmpty()) {
            usuarioOpt = usuarioRepositorio.findByNombreUsuario(emailOUsername);
        }

        Usuario usuario = usuarioOpt.orElseThrow(() ->
            new IllegalArgumentException("Usuario no encontrado con email/usuario: " + emailOUsername));

        Cliente cliente = usuario.getCliente();
        if (cliente == null) {
            // crear cliente nuevo
            cliente = new Cliente();
        }
        // completar/actualizar campos requeridos
        cliente.setNombre(datos.getNombre());
        cliente.setEmail(datos.getEmail());
        cliente.setTelefono(datos.getTelefono());
        if (cliente.getIdCliente() == null) {
            cliente = clienteRepositorio.save(cliente);
            usuario.setCliente(cliente);
            usuarioRepositorio.save(usuario);
        } else {
            cliente = clienteRepositorio.save(cliente);
        }

        // Mongo: crear documento si no existe y setear preferencias/comentarios
        final Long idCli = cliente.getIdCliente();
        ClienteInfo info = clienteInfoRepositorio.findByIdCliente(idCli)
                .orElseGet(() -> {
                    ClienteInfo ci = new ClienteInfo();
                    ci.setIdCliente(idCli);
                    return ci;
                });

        if (preferenciasIniciales != null) {
            Map<String, Object> prefs = new HashMap<>(Optional.ofNullable(info.getPreferencias()).orElseGet(HashMap::new));
            prefs.putAll(preferenciasIniciales);
            info.setPreferencias(prefs);
        }

        if (comentarioInicial != null && !comentarioInicial.isBlank()) {
            List<ClienteInfo.Comentario> comentarios = new ArrayList<>(Optional.ofNullable(info.getComentarios()).orElseGet(ArrayList::new));
            ClienteInfo.Comentario c = new ClienteInfo.Comentario();
            c.setTexto(comentarioInicial);
            c.setFecha(LocalDateTime.now());
            comentarios.add(c);
            info.setComentarios(comentarios);
        }

        clienteInfoRepositorio.save(info);
        return cliente;
    }

    public record PerfilCliente(Cliente cliente, ClienteInfo info) {}

    public PerfilCliente obtenerPerfilPorUsuario(String email) {
        Usuario usuario = usuarioRepositorio.findByCliente_Email(email)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado por email"));
        Cliente cli = usuario.getCliente();
        ClienteInfo info = (cli == null) ? null : clienteInfoRepositorio.findByIdCliente(cli.getIdCliente()).orElse(null);
        return new PerfilCliente(cli, info);
    }

    // --- MÉTODO NUEVO PARA TRAER COMENTARIOS DE MONGODB ---
    @Transactional(readOnly = true)
    public List<ClienteInfo.Comentario> listarComentariosPropios(String emailUsuario) {
        var usuarioOpt = usuarioRepositorio.findByCliente_Email(emailUsuario);
        if (usuarioOpt.isEmpty()) {
            usuarioOpt = usuarioRepositorio.findByNombreUsuario(emailUsuario);
        }

        if (usuarioOpt.isEmpty()) {
            return new ArrayList<>();
        }

        Usuario usuario = usuarioOpt.get();
        Cliente cliente = usuario.getCliente();

        if (cliente == null) {
            return new ArrayList<>();
        }

        //Usamos el ID del Cliente (SQL) para buscar en MongoDB
        Long idCliente = cliente.getIdCliente();

        return clienteInfoRepositorio.findByIdCliente(idCliente)
                .map(info -> {
                    return info.getComentarios() != null ? info.getComentarios() : new ArrayList<ClienteInfo.Comentario>();
                })
                .orElse(new ArrayList<>());
    }
}