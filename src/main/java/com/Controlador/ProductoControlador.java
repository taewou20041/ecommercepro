package com.Controlador;
import com.Entidad.Producto;
import com.Servicio.ProductoServicio;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador PÚBLICO de productos
 * Solo maneja consultas (GET) para el catálogo público
 * Para operaciones de administración (POST/PUT/DELETE) ver AdminControlador
 */
@Controller
@RequestMapping("/productos")
public class ProductoControlador {

    private final ProductoServicio productoServicio;

    public ProductoControlador(ProductoServicio productoServicio) {
        this.productoServicio = productoServicio;
    }

    /**
     * Listar todos los productos - Endpoint público para catálogo
     * Usado por: index.html (catálogo de clientes)
     */
    @GetMapping
    @ResponseBody
    public ResponseEntity<List<Producto>> listar() {
        return ResponseEntity.ok(productoServicio.listar());
    }

    /**
     * Obtener un producto por ID - Endpoint público
     */
    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Producto> obtenerPorId(@PathVariable Long id) {
        return productoServicio.obtener(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
