package com.Repositorio;

import com.Entidad.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepositorio extends JpaRepository<Producto, Long> {

    /**
     * Lee el producto bloqueando su fila (SELECT ... FOR UPDATE) hasta que termine la transacción.
     * Si dos clientes compran el mismo producto a la vez, el segundo espera a que el primero
     * descuente el stock: así no se vende más de lo que hay (sin sobreventas).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.idProducto = :id")
    Optional<Producto> buscarParaActualizarStock(@Param("id") Long id);

    /** Productos en o por debajo del stock mínimo, del más crítico al menos crítico. */
    List<Producto> findByStockLessThanEqualOrderByStockAsc(Integer stockMinimo);
}
