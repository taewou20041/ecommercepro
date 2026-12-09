package com.Servicio;

import com.Entidad.Producto;
import com.Repositorio.DetallePedidoRepositorio;
import com.Repositorio.ProductoRepositorio;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Catálogo e inventario de productos (CUS-07 Gestionar Productos).
 * Los controladores usan este servicio; solo él accede al repositorio.
 */
@Service
public class ProductoServicio {

    private final ProductoRepositorio productoRepositorio;
    private final DetallePedidoRepositorio detallePedidoRepositorio;
    private final int stockMinimo;

    public ProductoServicio(ProductoRepositorio productoRepositorio,
                            DetallePedidoRepositorio detallePedidoRepositorio,
                            @Value("${app.stock-minimo:5}") int stockMinimo) {
        this.productoRepositorio = productoRepositorio;
        this.detallePedidoRepositorio = detallePedidoRepositorio;
        this.stockMinimo = stockMinimo;
    }

    @Transactional(readOnly = true)
    public List<Producto> listar() {
        return productoRepositorio.findAll(Sort.by("idProducto"));
    }

    @Transactional(readOnly = true)
    public Optional<Producto> obtener(Long id) {
        return productoRepositorio.findById(id);
    }

    @Transactional
    public Producto crear(Producto producto) {
        validarReglas(producto);
        producto.setIdProducto(null);
        return productoRepositorio.save(producto);
    }

    @Transactional
    public Optional<Producto> actualizar(Long id, Producto producto) {
        if (!productoRepositorio.existsById(id)) return Optional.empty();
        validarReglas(producto);
        producto.setIdProducto(id);
        return Optional.of(productoRepositorio.save(producto));
    }

    /**
     * Elimina un producto. Si ya tiene ventas no se borra, para no perder el historial
     * de pedidos: en ese caso conviene dejar su stock en 0.
     */
    @Transactional
    public boolean eliminar(Long id) {
        if (!productoRepositorio.existsById(id)) return false;
        if (detallePedidoRepositorio.existsByProducto_IdProducto(id)) {
            throw new IllegalStateException(
                    "Este producto tiene ventas registradas y no se puede eliminar. Ponga su stock en 0 para retirarlo del catálogo.");
        }
        productoRepositorio.deleteById(id);
        return true;
    }

    /** Alerta de stock mínimo: productos que hay que reabastecer. */
    @Transactional(readOnly = true)
    public List<Producto> listarStockBajo() {
        return productoRepositorio.findByStockLessThanEqualOrderByStockAsc(stockMinimo);
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    private void validarReglas(Producto producto) {
        if (producto.getPrecio() == null || producto.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        }
        if (producto.getStock() == null || producto.getStock() < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
    }
}
