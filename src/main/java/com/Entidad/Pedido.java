package com.Entidad;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@Entity
@Table(name = "pedidos")
public class Pedido {

    /** Estados del pedido para su trazabilidad (registro → despacho → entrega, o anulación). */
    public static final String CONFIRMADO = "CONFIRMADO";
    public static final String DESPACHADO = "DESPACHADO";
    public static final String ENTREGADO = "ENTREGADO";
    public static final String ANULADO = "ANULADO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pedido")
    private Long idPedido;

    @ManyToOne(optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @Column(name = "fecha_pedido", nullable = false)
    private LocalDate fechaPedido = LocalDate.now();

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    // El DEFAULT rellena los pedidos que ya existen en la base al agregar la columna
    @Column(name = "estado", length = 20, columnDefinition = "varchar(20) default 'CONFIRMADO'")
    private String estado = CONFIRMADO;

    // Líneas del pedido. No se envían en los listados JSON (se piden aparte en el detalle).
    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedido> detalles = new ArrayList<>();

    /** Pedidos antiguos sin estado se tratan como confirmados. */
    public String getEstado() {
        return estado == null ? CONFIRMADO : estado;
    }
}
