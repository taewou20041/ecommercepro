package com.Controlador;

import com.DTO.LineaPedidoDTO;
import com.Entidad.Cliente;
import com.Entidad.Pedido;
import com.Entidad.Producto;
import com.Servicio.ClienteServicio;
import com.Servicio.PedidoServicio;
import com.Servicio.ProductoServicio;
import com.Servicio.ReporteServicio;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Panel de administración (CUS-07 a CUS-10). Solo accesible con ROLE_ADMIN (ver SeguridadConfig).
 * Siguiendo el patrón de capas, este controlador solo habla con la capa de servicios.
 */
@Controller
@RequestMapping("/admin")
public class AdminControlador {

    private final ProductoServicio productoServicio;
    private final PedidoServicio pedidoServicio;
    private final ClienteServicio clienteServicio;
    private final ReporteServicio reporteServicio;

    public AdminControlador(ProductoServicio productoServicio,
                            PedidoServicio pedidoServicio,
                            ClienteServicio clienteServicio,
                            ReporteServicio reporteServicio) {
        this.productoServicio = productoServicio;
        this.pedidoServicio = pedidoServicio;
        this.clienteServicio = clienteServicio;
        this.reporteServicio = reporteServicio;
    }

    // Ruta raíz de admin redirige al panel
    @GetMapping
    public String adminRoot() {
        return "redirect:/admin/panel";
    }

    // vista del panel
    @GetMapping("/panel")
    public String panelAdmin() {
        return "admin";
    }

    // vista de reportes integrados
    @GetMapping("/reportes-integrados")
    public String reportesIntegrados() {
        return "reportes_integrados";
    }

    // ============= CUS-10 RESUMEN Y REPORTES =============

    @GetMapping("/resumen")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> obtenerResumen() {
        return ResponseEntity.ok(reporteServicio.resumenGeneral());
    }

    // Reporte de clientes integrado: PostgreSQL (pedidos) + MongoDB (comentarios)
    @GetMapping("/reportes/api/clientes")
    @ResponseBody
    public ResponseEntity<List<ReporteServicio.ResumenCliente>> apiReporteClientes() {
        return ResponseEntity.ok(reporteServicio.listarResumenClientes());
    }

    // Detalle de un cliente: datos SQL + preferencias y comentarios de MongoDB
    @GetMapping("/reportes/api/cliente/{id}")
    @ResponseBody
    public ResponseEntity<?> apiDetalleCliente(@PathVariable Long id) {
        if (clienteServicio.obtener(id).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(reporteServicio.generarReporteCliente(id));
    }

    // ============= CUS-09 GESTIÓN DE PEDIDOS =============

    @GetMapping("/pedidos")
    @ResponseBody
    public ResponseEntity<List<Pedido>> listarPedidos() {
        return ResponseEntity.ok(pedidoServicio.listarTodos());
    }

    @GetMapping("/pedidos/{id}")
    @ResponseBody
    public ResponseEntity<Pedido> obtenerPedido(@PathVariable Long id) {
        return pedidoServicio.obtener(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Productos del pedido (cantidad, precio unitario y subtotal)
    @GetMapping("/pedidos/{id}/detalle")
    @ResponseBody
    public ResponseEntity<List<LineaPedidoDTO>> detallePedido(@PathVariable Long id) {
        if (pedidoServicio.obtener(id).isEmpty()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(pedidoServicio.obtenerLineas(id));
    }

    // Trazabilidad: CONFIRMADO -> DESPACHADO -> ENTREGADO, o CONFIRMADO -> ANULADO (devuelve el stock)
    @PutMapping("/pedidos/{id}/estado")
    @ResponseBody
    public ResponseEntity<?> cambiarEstado(@PathVariable Long id, @RequestBody Map<String, String> cuerpo) {
        try {
            return ResponseEntity.ok(pedidoServicio.cambiarEstado(id, cuerpo.get("estado")));
        } catch (IllegalArgumentException | IllegalStateException e) {
            return error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @DeleteMapping("/pedidos/{id}")
    @ResponseBody
    public ResponseEntity<Void> eliminarPedido(@PathVariable Long id) {
        return pedidoServicio.eliminar(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
    }

    // ============= CUS-08 GESTIÓN DE CLIENTES =============

    @GetMapping("/clientes")
    @ResponseBody
    public ResponseEntity<List<Cliente>> listarClientes() {
        return ResponseEntity.ok(clienteServicio.listarTodos());
    }

    @GetMapping("/clientes/{id}")
    @ResponseBody
    public ResponseEntity<Cliente> obtenerCliente(@PathVariable Long id) {
        return clienteServicio.obtener(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/clientes/{id}")
    @ResponseBody
    public ResponseEntity<?> eliminarCliente(@PathVariable Long id) {
        try {
            return clienteServicio.eliminarCliente(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return error(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    // ============= CUS-07 GESTIÓN DE PRODUCTOS =============

    @GetMapping("/productos")
    @ResponseBody
    public ResponseEntity<List<Producto>> listarProductos() {
        return ResponseEntity.ok(productoServicio.listar());
    }

    // Alerta de stock mínimo para reabastecer
    @GetMapping("/productos/stock-bajo")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> productosStockBajo() {
        Map<String, Object> r = new HashMap<>();
        r.put("stockMinimo", productoServicio.getStockMinimo());
        r.put("productos", productoServicio.listarStockBajo());
        return ResponseEntity.ok(r);
    }

    @GetMapping("/productos/{id}")
    @ResponseBody
    public ResponseEntity<Producto> obtenerProducto(@PathVariable Long id) {
        return productoServicio.obtener(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/productos")
    @ResponseBody
    public ResponseEntity<?> crearProducto(@Valid @RequestBody Producto producto, BindingResult result) {
        if (result.hasErrors()) return erroresDeValidacion(result);
        try {
            return ResponseEntity.ok(productoServicio.crear(producto));
        } catch (IllegalArgumentException e) {
            return error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PutMapping("/productos/{id}")
    @ResponseBody
    public ResponseEntity<?> actualizarProducto(@PathVariable Long id,
                                                @Valid @RequestBody Producto producto,
                                                BindingResult result) {
        if (result.hasErrors()) return erroresDeValidacion(result);
        try {
            return productoServicio.actualizar(id, producto)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            return error(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @DeleteMapping("/productos/{id}")
    @ResponseBody
    public ResponseEntity<?> eliminarProducto(@PathVariable Long id) {
        try {
            return productoServicio.eliminar(id) ? ResponseEntity.ok().build() : ResponseEntity.notFound().build();
        } catch (IllegalStateException e) {
            return error(HttpStatus.CONFLICT, e.getMessage());
        }
    }

    // ============= utilidades =============

    private static ResponseEntity<Map<String, String>> error(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("error", mensaje));
    }

    private static ResponseEntity<Map<String, String>> erroresDeValidacion(BindingResult result) {
        Map<String, String> errores = new HashMap<>();
        result.getFieldErrors().forEach(e -> errores.put(e.getField(), e.getDefaultMessage()));
        errores.put("error", result.getFieldErrors().isEmpty() ? "Datos no válidos"
                : result.getFieldErrors().get(0).getDefaultMessage());
        return ResponseEntity.badRequest().body(errores);
    }
}
