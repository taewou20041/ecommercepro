package com.DTO;

import java.math.BigDecimal;

/** Una línea del detalle de un pedido, lista para mostrar en el panel de administración. */
public record LineaPedidoDTO(Long idProducto, String producto, Integer cantidad,
                             BigDecimal precioUnitario, BigDecimal subtotal) {}
