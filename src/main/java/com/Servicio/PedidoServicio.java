package com.Servicio;


import com.DTO.ItemPedidoDTO;
import com.DTO.LineaPedidoDTO;
import com.Entidad.*;
import com.Repositorio.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PedidoServicio {

    private final PedidoRepositorio pedidoRepositorio;
    private final DetallePedidoRepositorio detallePedidoRepositorio;
    private final ProductoRepositorio productoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    /** Cambios de estado permitidos: el pedido avanza o se anula antes de despacharse. */
    private static final Map<String, Set<String>> TRANSICIONES = Map.of(
            Pedido.CONFIRMADO, Set.of(Pedido.DESPACHADO, Pedido.ANULADO),
            Pedido.DESPACHADO, Set.of(Pedido.ENTREGADO),
            Pedido.ENTREGADO, Set.of(),
            Pedido.ANULADO, Set.of()
    );

    /**
     * CUS-06 Realizar Pedido. Todo ocurre en una sola transacción (ACID): si un producto
     * no tiene stock suficiente, se revierte todo y no se registra ningún pedido.
     */
    @Transactional
    public Pedido crearPedidoParaUsuario(String emailOUsername, List<ItemPedidoDTO> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío");
        }
        var cliente = buscarUsuario(emailOUsername).getCliente();
        if (cliente == null) throw new IllegalStateException("El usuario no tiene cliente asociado");

        var pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setTotal(BigDecimal.ZERO);
        pedido.setEstado(Pedido.CONFIRMADO);
        pedido = pedidoRepositorio.save(pedido);

        // Se bloquean los productos siempre en el mismo orden (por id) para evitar bloqueos cruzados
        var ordenados = items.stream()
                .sorted(Comparator.comparing(ItemPedidoDTO::idProducto,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        BigDecimal total = BigDecimal.ZERO;
        for (var it : ordenados) {
            // Validar cantidad
            if (it.cantidad() == null || it.cantidad() <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
            }
            if (it.cantidad() > 9999) {
                throw new IllegalArgumentException("La cantidad es demasiado alta");
            }
            if (it.idProducto() == null) {
                throw new IllegalArgumentException("Producto no indicado");
            }

            // SELECT ... FOR UPDATE: otra compra del mismo producto espera hasta que esta termine
            var prod = productoRepositorio.buscarParaActualizarStock(it.idProducto())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + it.idProducto()));

            // Validar stock disponible
            if (prod.getStock() == null || prod.getStock() < it.cantidad()) {
                throw new IllegalArgumentException("Stock insuficiente para el producto: " + prod.getNombre() +
                    ". Disponible: " + (prod.getStock() != null ? prod.getStock() : 0) +
                    ", Solicitado: " + it.cantidad());
            }

            // Validar precio válido
            if (prod.getPrecio() == null || prod.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("El producto tiene un precio inválido: " + prod.getNombre());
            }

            var det = new DetallePedido();
            det.setPedido(pedido);
            det.setProducto(prod);
            det.setCantidad(it.cantidad());
            var subtotal = prod.getPrecio().multiply(BigDecimal.valueOf(it.cantidad()));
            det.setSubtotal(subtotal);
            detallePedidoRepositorio.save(det);
            pedido.getDetalles().add(det);
            total = total.add(subtotal);

            // Descuento de stock dentro de la misma transacción
            prod.setStock(prod.getStock() - it.cantidad());
            productoRepositorio.save(prod);
        }

        pedido.setTotal(total);
        return pedidoRepositorio.save(pedido);
    }

    /** CUS-05 Consultar Mis Pedidos: del más reciente al más antiguo. */
    @Transactional(readOnly = true)
    public List<Pedido> listarPorUsuario(String emailOUsername) {
        var cliente = buscarUsuario(emailOUsername).getCliente();
        if (cliente == null) throw new IllegalStateException("El usuario no tiene cliente asociado");
        return pedidoRepositorio.findByCliente_IdClienteOrderByFechaPedidoDescIdPedidoDesc(cliente.getIdCliente());
    }

    // ============= CUS-09 Gestionar Pedidos (administrador) =============

    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return pedidoRepositorio.findAllByOrderByIdPedidoDesc();
    }

    @Transactional(readOnly = true)
    public Optional<Pedido> obtener(Long idPedido) {
        return pedidoRepositorio.findById(idPedido);
    }

    /** Productos, cantidades y subtotales de un pedido. */
    @Transactional(readOnly = true)
    public List<LineaPedidoDTO> obtenerLineas(Long idPedido) {
        return detallePedidoRepositorio.findByPedido_IdPedido(idPedido).stream()
                .map(d -> new LineaPedidoDTO(
                        d.getProducto().getIdProducto(),
                        d.getProducto().getNombre(),
                        d.getCantidad(),
                        d.getSubtotal().divide(BigDecimal.valueOf(d.getCantidad()), 2, RoundingMode.HALF_UP),
                        d.getSubtotal()))
                .toList();
    }

    /**
     * Cambia el estado del pedido. Al anularlo, las unidades vuelven al inventario
     * en la misma transacción.
     */
    @Transactional
    public Pedido cambiarEstado(Long idPedido, String nuevoEstado) {
        var pedido = pedidoRepositorio.findById(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("Pedido no encontrado: " + idPedido));
        String destino = nuevoEstado == null ? "" : nuevoEstado.trim().toUpperCase();
        String actual = pedido.getEstado();

        if (!TRANSICIONES.containsKey(destino)) {
            throw new IllegalArgumentException("Estado no válido: " + nuevoEstado);
        }
        if (!TRANSICIONES.getOrDefault(actual, Set.of()).contains(destino)) {
            throw new IllegalStateException("No se puede pasar un pedido de " + actual + " a " + destino);
        }

        if (Pedido.ANULADO.equals(destino)) {
            for (var det : detallePedidoRepositorio.findByPedido_IdPedido(idPedido)) {
                var prod = productoRepositorio.buscarParaActualizarStock(det.getProducto().getIdProducto())
                        .orElseThrow();
                prod.setStock(prod.getStock() + det.getCantidad());
                productoRepositorio.save(prod);
            }
        }
        pedido.setEstado(destino);
        return pedidoRepositorio.save(pedido);
    }

    @Transactional
    public boolean eliminar(Long idPedido) {
        if (!pedidoRepositorio.existsById(idPedido)) return false;
        pedidoRepositorio.deleteById(idPedido); // las líneas se eliminan en cascada
        return true;
    }

    public Map<String, Object> diagnosticarUsuario(String emailOUsername) {
        var mapa = new java.util.HashMap<String, Object>();

        // Intentar buscar por email primero (usado en login), luego por nombre de usuario
        var usuarioOpt = usuarioRepositorio.findByCliente_Email(emailOUsername);
        if (usuarioOpt.isEmpty()) {
            usuarioOpt = usuarioRepositorio.findByNombreUsuario(emailOUsername);
        }

        if (usuarioOpt.isEmpty()) {
            mapa.put("error", "Usuario no encontrado con email/usuario: " + emailOUsername);
            mapa.put("busqueda", emailOUsername);
            return mapa;
        }

        var usuario = usuarioOpt.get();
        mapa.put("usuarioId", usuario.getId());
        mapa.put("nombreUsuario", usuario.getNombreUsuario());
        mapa.put("habilitado", usuario.isHabilitado());
        mapa.put("busquedaPor", emailOUsername);

        var cliente = usuario.getCliente();
        if (cliente == null) {
            mapa.put("tieneCliente", false);
            mapa.put("mensaje", "El usuario NO tiene un cliente asociado. Debe completar su perfil.");
        } else {
            mapa.put("tieneCliente", true);
            mapa.put("clienteId", cliente.getIdCliente());
            mapa.put("clienteNombre", cliente.getNombre());
            mapa.put("clienteEmail", cliente.getEmail());
        }

        return mapa;
    }

    /** Busca por email (el que se usa al iniciar sesión) y, si no, por nombre de usuario. */
    private Usuario buscarUsuario(String emailOUsername) {
        return usuarioRepositorio.findByCliente_Email(emailOUsername)
                .or(() -> usuarioRepositorio.findByNombreUsuario(emailOUsername))
                .orElseThrow(() -> new IllegalArgumentException(
                        "Usuario no encontrado con email/usuario: " + emailOUsername));
    }
}
