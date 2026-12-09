package com.Controlador;

import com.DTO.ItemPedidoDTO;
import com.Entidad.Pedido;
import com.Servicio.PedidoServicio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/pedidos")
public class PedidoControlador {

    private static final Logger logger = LoggerFactory.getLogger(PedidoControlador.class);
    private final PedidoServicio pedidoServicio;

    public PedidoControlador(PedidoServicio pedidoServicio) {
        this.pedidoServicio = pedidoServicio;
    }

    public record CrearPedidoRequest(List<ItemPedidoDTO> items) {}

    @PostMapping
    @ResponseBody
    public ResponseEntity<?> crear(@AuthenticationPrincipal User user,
                                   @RequestBody CrearPedidoRequest req) {
        try {
            logger.info("Creando pedido para usuario: {}", user.getUsername());
            logger.info("Items recibidos: {}", req.items());

            if (req.items() == null || req.items().isEmpty()) {
                logger.warn("Intento de crear pedido sin items");
                Map<String, String> error = new HashMap<>();
                error.put("error", "El carrito está vacío");
                return ResponseEntity.badRequest().body(error);
            }

            Pedido pedido = pedidoServicio.crearPedidoParaUsuario(user.getUsername(), req.items());
            logger.info("Pedido creado exitosamente con ID: {}", pedido.getIdPedido());
            return ResponseEntity.ok(pedido.getIdPedido());

        } catch (IllegalArgumentException e) {
            logger.error("Error de argumentos al crear pedido: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);

        } catch (IllegalStateException e) {
            logger.error("Error de estado al crear pedido: {}", e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("error", "No tienes un perfil de cliente asociado. Por favor completa tu registro.");
            return ResponseEntity.status(HttpStatus.PRECONDITION_FAILED).body(error);

        } catch (Exception e) {
            logger.error("Error inesperado al crear pedido", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", "Error al procesar el pedido: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/mios")
    @ResponseBody
    public ResponseEntity<?> misPedidos(@AuthenticationPrincipal User user) {
        try {
            return ResponseEntity.ok(pedidoServicio.listarPorUsuario(user.getUsername()));
        } catch (Exception e) {
            logger.error("Error al listar pedidos", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping("/diagnostico")
    @ResponseBody
    public ResponseEntity<?> diagnostico(@AuthenticationPrincipal User user) {
        try {
            Map<String, Object> info = pedidoServicio.diagnosticarUsuario(user.getUsername());
            return ResponseEntity.ok(info);
        } catch (Exception e) {
            logger.error("Error en diagnóstico", e);
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
}