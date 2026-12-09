package com.Entidad;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Entity
@Table(name = "productos")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long idProducto;

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(min = 3, max = 140, message = "El nombre debe tener entre 3 y 140 caracteres")
    @Column(nullable = false, length = 140)
    private String nombre;

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    @Column(length = 500)
    private String descripcion;

    @NotBlank(message = "La categoría es obligatoria")
    @Size(max = 100, message = "La categoría no puede exceder 100 caracteres")
    @Column(length = 100)
    private String categoria;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
    @DecimalMax(value = "9999999999.99", message = "El precio es demasiado alto")
    @Digits(integer = 10, fraction = 2, message = "El precio debe tener máximo 10 dígitos enteros y 2 decimales")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @NotNull(message = "El stock es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    @Max(value = 999999, message = "El stock es demasiado alto")
    @Column(nullable = false)
    private Integer stock = 0;



    @Pattern(regexp = "^(https?://.*|data:image/.*|/.*)?$",
            message = "La imagen debe ser un enlace (http/https), una ruta del sitio (/img/...) o una cadena Base64.")
    @Column(name = "imagen_url", columnDefinition = "TEXT")
    private String imagenUrl;
}


