package com.Servicio;

import com.DTO.ClientePerfilDTO;
import com.Entidad.Cliente;
import com.Entidad.Pedido;
import com.MongoDB.Documento.ClienteInfo;
import com.MongoDB.Repositorio.ClienteInfoRepositorio;
import com.Repositorio.ClienteRepositorio;
import com.Repositorio.PedidoRepositorio;
import com.Repositorio.UsuarioRepositorio;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ClientePerfilServicio {

    private final ClienteRepositorio clienteRepo;
    private final PedidoRepositorio pedidoRepo;
    private final ClienteInfoRepositorio clienteInfoRepo; // MongoDB
    private final UsuarioRepositorio usuarioRepo;

    public ClientePerfilServicio(ClienteRepositorio clienteRepo, PedidoRepositorio pedidoRepo,
                                 ClienteInfoRepositorio clienteInfoRepo, UsuarioRepositorio usuarioRepo) {
        this.clienteRepo = clienteRepo;
        this.pedidoRepo = pedidoRepo;
        this.clienteInfoRepo = clienteInfoRepo;
        this.usuarioRepo = usuarioRepo;
    }

    /** ¿El perfil idCliente pertenece al usuario que inició sesión con este email? */
    @Transactional(readOnly = true)
    public boolean perteneceAlUsuario(Long idCliente, String email) {
        return usuarioRepo.findByCliente_Email(email)
                .map(u -> u.getCliente() != null && idCliente.equals(u.getCliente().getIdCliente()))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public Optional<ClientePerfilDTO> obtenerPerfilCompleto(Long idCliente) {
        return clienteRepo.findById(idCliente).map(cliente -> {
            List<Pedido> pedidos = pedidoRepo.findByCliente_IdClienteOrderByFechaPedidoDescIdPedidoDesc(idCliente);

            ClienteInfo info = clienteInfoRepo.findByIdCliente(idCliente).orElse(null);

            return new ClientePerfilDTO(cliente, pedidos, info);
        });
    }

    @Transactional
    public void agregarComentario(Long idCliente, String texto) {
        ClienteInfo info = clienteInfoRepo.findByIdCliente(idCliente).orElseGet(() -> {
            ClienteInfo i = new ClienteInfo();
            i.setIdCliente(idCliente);
            return i;
        });

        if (info.getComentarios() == null) info.setComentarios(new ArrayList<>());

        ClienteInfo.Comentario c = new ClienteInfo.Comentario();
        c.setTexto(texto);
        c.setFecha(LocalDateTime.now());

        info.getComentarios().add(c);
        clienteInfoRepo.save(info);
    }

    @Transactional
    public void actualizarPreferencias(Long idCliente, Map<String, Object> nuevasPrefs) {
        ClienteInfo info = clienteInfoRepo.findByIdCliente(idCliente).orElseGet(() -> {
            ClienteInfo i = new ClienteInfo();
            i.setIdCliente(idCliente);
            return i;
        });

        if (info.getPreferencias() == null) info.setPreferencias(new HashMap<>());
        info.getPreferencias().putAll(nuevasPrefs);
        clienteInfoRepo.save(info);
    }
}