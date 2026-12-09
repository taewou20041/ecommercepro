package com.Repositorio;

import com.Entidad.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DetallePedidoRepositorio extends JpaRepository<DetallePedido, Long> {
    List<DetallePedido> findByPedido_IdPedido(Long idPedido);

    boolean existsByProducto_IdProducto(Long idProducto);
}
