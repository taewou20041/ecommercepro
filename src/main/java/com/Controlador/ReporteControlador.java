package com.Controlador;

import com.Servicio.ClienteServicio;
import com.Servicio.PedidoServicio;
import com.Servicio.ReporteServicio;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteControlador {

    private final ClienteServicio clienteServicio;
    private final PedidoServicio pedidoServicio;
    private final ReporteServicio reporteServicio;

    @GetMapping("/mi-resumen")
    @ResponseBody
    public ResponseEntity<?> miResumen(@AuthenticationPrincipal User user) {
        var perfil = clienteServicio.obtenerPerfilPorUsuario(user.getUsername());
        var pedidos = pedidoServicio.listarPorUsuario(user.getUsername());
        record Resumen(Object perfil, Object pedidos) {}
        return ResponseEntity.ok(new Resumen(perfil, pedidos));
    }

    /**
     * Reporte completo de un cliente (PostgreSQL + MongoDB)
     */
    @GetMapping("/api/cliente/{idCliente}")
    @ResponseBody
    public ResponseEntity<ReporteServicio.ReporteClienteCompleto> reporteCliente(@PathVariable Long idCliente) {
        return ResponseEntity.ok(reporteServicio.generarReporteCliente(idCliente));
    }

    /**
     * Lista resumen de todos los clientes con estadísticas
     */
    @GetMapping("/api/clientes")
    @ResponseBody
    public ResponseEntity<List<ReporteServicio.ResumenCliente>> resumenClientes() {
        return ResponseEntity.ok(reporteServicio.listarResumenClientes());
    }

    /**
     * Detalle completo de un pedido
     */
    @GetMapping("/api/pedido/{idPedido}")
    @ResponseBody
    public ResponseEntity<ReporteServicio.DetallePedidoCompleto> detallePedido(@PathVariable Long idPedido) {
        return ResponseEntity.ok(reporteServicio.obtenerDetallePedido(idPedido));
    }
}