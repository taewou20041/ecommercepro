package com.proyectoBD;

import com.DTO.ItemPedidoDTO;
import com.Entidad.*;
import com.Repositorio.*;
import com.Servicio.PedidoServicio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de la capa de negocio (sección 3.9.3): reglas de CUS-06 Realizar Pedido
 * y de los estados del pedido. No necesitan base de datos: los repositorios son simulados.
 */
@ExtendWith(MockitoExtension.class)
class PedidoServicioTest {

    @Mock PedidoRepositorio pedidoRepositorio;
    @Mock DetallePedidoRepositorio detallePedidoRepositorio;
    @Mock ProductoRepositorio productoRepositorio;
    @Mock UsuarioRepositorio usuarioRepositorio;
    @InjectMocks PedidoServicio servicio;

    private Producto celular;

    @BeforeEach
    void preparar() {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(1L);
        cliente.setNombre("Cliente Demo");
        cliente.setEmail("cliente@demo.pe");
        Usuario usuario = new Usuario();
        usuario.setCliente(cliente);
        lenient().when(usuarioRepositorio.findByCliente_Email("cliente@demo.pe")).thenReturn(Optional.of(usuario));

        celular = new Producto();
        celular.setIdProducto(10L);
        celular.setNombre("Celular Demo");
        celular.setPrecio(new BigDecimal("500.00"));
        celular.setStock(3);
        lenient().when(productoRepositorio.buscarParaActualizarStock(10L)).thenReturn(Optional.of(celular));
        lenient().when(pedidoRepositorio.save(any(Pedido.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void registraElPedidoCalculaElTotalYDescuentaElStock() {
        Pedido pedido = servicio.crearPedidoParaUsuario("cliente@demo.pe", List.of(new ItemPedidoDTO(10L, 2)));

        assertEquals(new BigDecimal("1000.00"), pedido.getTotal());
        assertEquals(Pedido.CONFIRMADO, pedido.getEstado());
        assertEquals(1, celular.getStock(), "debe quedar 3 - 2 = 1 unidad");
        verify(detallePedidoRepositorio).save(any(DetallePedido.class));
    }

    @Test
    void rechazaElPedidoSiNoHayStockSuficiente() {
        var error = assertThrows(IllegalArgumentException.class, () ->
                servicio.crearPedidoParaUsuario("cliente@demo.pe", List.of(new ItemPedidoDTO(10L, 5))));

        assertTrue(error.getMessage().contains("Stock insuficiente"));
        assertEquals(3, celular.getStock(), "el stock no cambia");
        verify(productoRepositorio, never()).save(any());
    }

    @Test
    void rechazaCantidadesNoValidasYCarritoVacio() {
        assertThrows(IllegalArgumentException.class, () ->
                servicio.crearPedidoParaUsuario("cliente@demo.pe", List.of(new ItemPedidoDTO(10L, 0))));
        assertThrows(IllegalArgumentException.class, () ->
                servicio.crearPedidoParaUsuario("cliente@demo.pe", List.of()));
    }

    @Test
    void anularUnPedidoDevuelveLasUnidadesAlInventario() {
        Pedido pedido = new Pedido();
        pedido.setIdPedido(7L);
        pedido.setEstado(Pedido.CONFIRMADO);
        DetallePedido linea = new DetallePedido();
        linea.setProducto(celular);
        linea.setCantidad(2);
        when(pedidoRepositorio.findById(7L)).thenReturn(Optional.of(pedido));
        when(detallePedidoRepositorio.findByPedido_IdPedido(7L)).thenReturn(List.of(linea));

        servicio.cambiarEstado(7L, "ANULADO");

        assertEquals(Pedido.ANULADO, pedido.getEstado());
        assertEquals(5, celular.getStock(), "3 + 2 devueltas");
    }

    @Test
    void noPermiteSaltarseEstados() {
        Pedido pedido = new Pedido();
        pedido.setIdPedido(8L);
        pedido.setEstado(Pedido.ENTREGADO);
        when(pedidoRepositorio.findById(8L)).thenReturn(Optional.of(pedido));

        assertThrows(IllegalStateException.class, () -> servicio.cambiarEstado(8L, "ANULADO"));
    }
}
