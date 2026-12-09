package com.Servicio;

import com.Entidad.Cliente;
import com.Entidad.DetallePedido;
import com.Entidad.Pedido;
import com.MongoDB.Documento.ClienteInfo;
import com.MongoDB.Repositorio.ClienteInfoRepositorio;
import com.Repositorio.ClienteRepositorio;
import com.Repositorio.DetallePedidoRepositorio;
import com.Repositorio.PedidoRepositorio;
import com.Repositorio.ProductoRepositorio;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReporteServicio {

    private final ClienteRepositorio clienteRepo;
    private final PedidoRepositorio pedidoRepo;
    private final DetallePedidoRepositorio detalleRepo;
    private final ClienteInfoRepositorio clienteInfoRepo;
    private final ProductoRepositorio productoRepo;

    /** Suma de pedidos válidos: los anulados no cuentan como ingreso. */
    private static BigDecimal totalValido(List<Pedido> pedidos) {
        return pedidos.stream()
                .filter(p -> !Pedido.ANULADO.equals(p.getEstado()))
                .map(Pedido::getTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** CUS-10: indicadores del panel de administración. */
    @Transactional(readOnly = true)
    public Map<String, Object> resumenGeneral() {
        List<Pedido> pedidos = pedidoRepo.findAll();
        Map<String, Object> resumen = new HashMap<>();
        resumen.put("ingresosTotales", totalValido(pedidos));
        resumen.put("totalPedidos", pedidos.size());
        resumen.put("totalClientes", clienteRepo.count());
        resumen.put("totalProductos", productoRepo.count());
        return resumen;
    }

    /**
     * Genera reporte completo del cliente integrando PostgreSQL y MongoDB
     */
    @Transactional(readOnly = true)
    public ReporteClienteCompleto generarReporteCliente(Long idCliente) {
        // Datos de PostgreSQL
        Cliente cliente = clienteRepo.findById(idCliente)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));

        List<Pedido> pedidos = pedidoRepo.findByCliente_IdCliente(idCliente);

        BigDecimal totalCompras = totalValido(pedidos);

        int cantidadPedidos = pedidos.size();

        // Datos de MongoDB
        ClienteInfo clienteInfo = clienteInfoRepo.findByIdCliente(idCliente).orElse(null);

        int cantidadComentarios = (clienteInfo != null && clienteInfo.getComentarios() != null)
                ? clienteInfo.getComentarios().size()
                : 0;

        return new ReporteClienteCompleto(
                cliente,
                pedidos,
                clienteInfo,
                totalCompras,
                cantidadPedidos,
                cantidadComentarios
        );
    }

    /**
     * Lista todos los clientes con sus estadísticas básicas
     */
    @Transactional(readOnly = true)
    public List<ResumenCliente> listarResumenClientes() {
        return clienteRepo.findAll().stream()
                .map(cliente -> {
                    List<Pedido> pedidos = pedidoRepo.findByCliente_IdCliente(cliente.getIdCliente());
                    BigDecimal total = totalValido(pedidos);

                    ClienteInfo info = clienteInfoRepo.findByIdCliente(cliente.getIdCliente()).orElse(null);
                    int comentarios = (info != null && info.getComentarios() != null)
                            ? info.getComentarios().size()
                            : 0;

                    return new ResumenCliente(
                            cliente.getIdCliente(),
                            cliente.getNombre(),
                            cliente.getEmail(),
                            pedidos.size(),
                            total,
                            comentarios
                    );
                })
                .collect(Collectors.toList());
    }

    /**
     * Obtiene detalles de un pedido específico con información del producto
     */
    @Transactional(readOnly = true)
    public DetallePedidoCompleto obtenerDetallePedido(Long idPedido) {
        Pedido pedido = pedidoRepo.findById(idPedido)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));

        List<DetallePedido> detalles = detalleRepo.findByPedido_IdPedido(idPedido);

        return new DetallePedidoCompleto(pedido, detalles);
    }

    // DTOs para reportes

    @Data
    @AllArgsConstructor
    public static class ReporteClienteCompleto {
        private Cliente cliente;
        private List<Pedido> pedidos;
        private ClienteInfo clienteInfo;
        private BigDecimal totalCompras;
        private int cantidadPedidos;
        private int cantidadComentarios;
    }

    @Data
    @AllArgsConstructor
    public static class ResumenCliente {
        private Long idCliente;
        private String nombre;
        private String email;
        private int cantidadPedidos;
        private BigDecimal totalCompras;
        private int cantidadComentarios;
    }

    @Data
    @AllArgsConstructor
    public static class DetallePedidoCompleto {
        private Pedido pedido;
        private List<DetallePedido> detalles;
    }
}

