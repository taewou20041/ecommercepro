package com.DTO;

/**
 * Un producto del carrito: qué producto y cuántas unidades.
 * Lo envía la vista carrito.html (carrito.js) al confirmar la compra.
 */
public record ItemPedidoDTO(Long idProducto, Integer cantidad) {}
