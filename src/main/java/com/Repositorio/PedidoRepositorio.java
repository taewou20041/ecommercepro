package com.Repositorio;

import com.Entidad.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepositorio extends JpaRepository<Pedido, Long> {
    List<Pedido> findByCliente_IdCliente(Long idCliente);

    List<Pedido> findByCliente_IdClienteOrderByFechaPedidoDescIdPedidoDesc(Long idCliente);

    List<Pedido> findAllByOrderByIdPedidoDesc();

    boolean existsByCliente_IdCliente(Long idCliente);
}
