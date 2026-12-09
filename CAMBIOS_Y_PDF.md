# Cambios realizados y qué actualizar en el informe

## 1. Problemas encontrados y cómo se resolvieron

Se ejecutó el sistema con bases de datos de prueba locales (no se tocaron las de Supabase ni Atlas)
y se probaron los flujos con un script automático (34 pruebas) y en el navegador.

| # | Problema en la versión original | Solución |
|---|---|---|
| 1 | **Sobreventa**: con stock 5 y 20 compras simultáneas se vendieron **7** unidades. Contradice el objetivo central del informe ("evitar sobreventas"). | `PedidoServicio` bloquea la fila del producto (`SELECT ... FOR UPDATE`) mientras valida y descuenta el stock. Ahora se venden **exactamente 5**. |
| 2 | **No compilaba con Maven** (`application.properties` no estaba en UTF-8). Desde IntelliJ funcionaba, pero en un servidor (Render) la compilación fallaba. | Archivo convertido a UTF-8. |
| 3 | **Un cliente podía ver y modificar el perfil de otro** (`/api/perfil/{id}`: pedidos, preferencias, comentarios). | Solo el dueño del perfil o un administrador pueden acceder (los demás reciben 403). |
| 4 | **Código malicioso en comentarios (XSS)**: un comentario con `<script>` se ejecutaba al abrir los reportes del administrador. | Todo texto ingresado por usuarios se muestra como texto (`esc()` en `util.js`). |
| 5 | Eliminar un **cliente** daba error 500 siempre (su usuario y sus pedidos dependen de él). | Si no tiene pedidos, se elimina junto con su usuario y su documento en MongoDB. Si tiene pedidos, se muestra un mensaje claro (409) para no perder el historial de ventas. |
| 6 | Eliminar un **producto** con ventas daba error 500. | Mensaje claro: "tiene ventas registradas; ponga su stock en 0". |
| 7 | No se podía crear un producto **sin imagen** (la validación rechazaba el campo vacío). | Imagen opcional; también acepta rutas del sitio (`/img/...`). |
| 8 | `/mi-perfil` y `/mis-pedidos` daban error 500 (plantillas inexistentes). | Redirigen a "Mi Cuenta". |
| 9 | Credenciales en `secretos.properties` sin estar en `.gitignore`. | Agregado a `.gitignore` y `.dockerignore`; en el servidor se usan variables de entorno. Ver `GUIA_DESPLIEGUE.md`, paso 0. |
| 10 | Notificaciones de error del panel salían en verde. | Ahora en rojo. |

## 2. Mejoras alineadas con el informe

| Mejora | Relación con el informe |
|---|---|
| **Estado del pedido**: CONFIRMADO → DESPACHADO → ENTREGADO, o ANULADO (devuelve el stock al inventario). El administrador lo cambia desde el detalle del pedido; el cliente lo ve en "Mi Cuenta". | Objetivo específico de **trazabilidad** "desde su registro hasta su despacho o devolución"; CUS-05 menciona el estado. Los pedidos antiguos quedan como CONFIRMADO automáticamente. |
| **Detalle del pedido con productos**, cantidades, precio unitario y subtotal. | CUS-09: "con detalle por cliente, productos y totales". |
| **Alerta de stock mínimo** en el resumen del panel (≤ 5 unidades, configurable). | Objetivo específico: "alertas sobre productos con stock mínimo, agotados…". |
| **Capas**: `AdminControlador` y `ProductoControlador` ya no usan repositorios directamente; pasan por servicios (nuevo `ProductoServicio`). | El informe dice "cada capa solo depende de la capa inmediatamente inferior" y "los servicios nunca acceden directamente a la base de datos"; antes el código no lo cumplía. |
| **Precios en soles (S/)**, catálogo de ejemplo de celulares y accesorios, métodos de pago Yape y Plin. | La empresa es de Ica y vende celulares y accesorios (antes: "Targeta RTX" a US$). |
| **Pruebas unitarias** (`PedidoServicioTest`, 5 pruebas) sin base de datos. | Sección 3.9.3 "Pruebas unitarias de PedidoServicio". |
| Los ingresos del panel no cuentan pedidos anulados. | CUS-10 Generar Reportes. |
| `Dockerfile`, configuración por variables de entorno, administrador inicial opcional. | Despliegue (sección 3.8.4 y 3.9.2). |

**Evidencia para la sección 3.9.3** (pueden citarla):
- Pruebas unitarias: 5 de 5 aprobadas (`./mvnw test -Dtest=PedidoServicioTest`).
- Prueba de concurrencia: 20 compras simultáneas de un producto con stock 5 → 5 aceptadas, 15 rechazadas por stock insuficiente, stock final 0, sin sobreventa.

---

## 3. Qué actualizar en el PDF para que coincida con el código

El docente calificó la estructura con los fragmentos de la sección 3.8.1. Varios **no coinciden con el
código real** (ya no coincidían antes de estos cambios). Si el docente abre el proyecto, lo notará.

### 3.1 Portada
Agregar el título del proyecto (observación del docente), por ejemplo:
*"Sistema de información web para la gestión de pedidos e inventario en la empresa ECommerce Pro, Ica – 2026"*.

### 3.2 Diagrama de paquetes (Figura 8) y Tabla 41
| En el PDF | En el código |
|---|---|
| `com.Configuracion` | `com.Config` (SeguridadConfig, WebConfig, AdminClienteInterceptor, RedireccionPorRol, **InicializadorDatos**) |
| Vistas: login, mis-pedidos, perfil-cliente, admin-productos, admin-reportes | Vistas: `index.html` (catálogo), `carrito.html`, `login.html`, `registro.html`, `mi_cuenta.html`, `admin.html`, `reportes_integrados.html` |
| `ClienteInfoRepositorio` dentro de `com.Repositorio` | Está en `com.MongoDB.Repositorio` |
| — | Paquete `com.DTO`: `ItemPedidoDTO`, `LineaPedidoDTO`, `ClientePerfilDTO` |
| Servicios: Pedido, Cliente, ClientePerfil, Reporte, Autenticacion | Además: **`ProductoServicio`** |

### 3.3 Fragmento 1 – Conexión (reemplazar)

```properties
# Credenciales: en el servidor se leen de variables de entorno (Render);
# en la PC de desarrollo, de secretos.properties (no se sube a GitHub)
spring.config.import=optional:classpath:secretos.properties

# PostgreSQL (Supabase) mediante JDBC
spring.datasource.url=${DB_URL:${supa.url:jdbc:postgresql://localhost:5432/ecommercepro}}
spring.datasource.username=${DB_USER:${supa.user:postgres}}
spring.datasource.password=${DB_PASSWORD:${supa.pass:}}
spring.jpa.hibernate.ddl-auto=update

# MongoDB (Atlas): preferencias y comentarios del cliente
spring.data.mongodb.uri=${MONGODB_URI:mongodb://localhost:27017/ecommercepro}
spring.data.mongodb.database=${MONGODB_DATABASE:ecommercepro}

# Puerto asignado por el servidor
server.port=${PORT:8080}
```

### 3.4 Fragmento 2 – Entidad Pedido (reemplazar)

```java
@Data
@Entity
@Table(name = "pedidos")
public class Pedido {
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

    @Column(name = "estado", length = 20)
    private String estado = CONFIRMADO;   // CONFIRMADO, DESPACHADO, ENTREGADO, ANULADO

    @JsonIgnore
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedido> detalles = new ArrayList<>();
}
```

### 3.5 Fragmento 3 – ClienteInfo
El código real no usa `@Data` ni `@Indexed`: tiene getters y setters escritos a mano. Quiten esas dos
anotaciones del fragmento (o copien la clase real `com/MongoDB/Documento/ClienteInfo.java`).

### 3.6 Fragmento 4 – Repositorios (actualizar)

```java
public interface PedidoRepositorio extends JpaRepository<Pedido, Long> {
    List<Pedido> findByCliente_IdClienteOrderByFechaPedidoDescIdPedidoDesc(Long idCliente);
}

public interface ProductoRepositorio extends JpaRepository<Producto, Long> {
    // Bloquea la fila del producto hasta que termine la transacción: evita sobreventas
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.idProducto = :id")
    Optional<Producto> buscarParaActualizarStock(@Param("id") Long id);

    List<Producto> findByStockLessThanEqualOrderByStockAsc(Integer stockMinimo); // alerta de stock
}

// paquete com.MongoDB.Repositorio
public interface ClienteInfoRepositorio extends MongoRepository<ClienteInfo, String> {
    Optional<ClienteInfo> findByIdCliente(Long idCliente);
}
```

### 3.7 Fragmento 5 – PedidoServicio (actualizar el bucle)
El fragmento del PDF es casi igual al código real. Lo que cambió dentro del `for`:

```java
// SELECT ... FOR UPDATE: otra compra del mismo producto espera hasta que esta termine
var prod = productoRepositorio.buscarParaActualizarStock(it.idProducto())
        .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: " + it.idProducto()));

if (prod.getStock() < it.cantidad()) {
    throw new IllegalArgumentException("Stock insuficiente para el producto: " + prod.getNombre()
            + ". Disponible: " + prod.getStock() + ", Solicitado: " + it.cantidad());
}
```

Y el método de consulta se llama `listarPorUsuario` (igual que en el PDF). El tipo de los ítems es `ItemPedidoDTO` (paquete `com.DTO`).

### 3.8 Fragmentos 6 y 7 – Controlador y Vista (reemplazar)
En el código real, el carrito **no** envía un formulario con redirección ni existe `mis-pedidos.html`.
La vista `carrito.html` envía el pedido en JSON con JavaScript y el controlador responde con el número de pedido:

```java
@PostMapping            // POST /pedidos
@ResponseBody
public ResponseEntity<?> crear(@AuthenticationPrincipal User user,
                               @RequestBody CrearPedidoRequest req) {
    try {
        Pedido pedido = pedidoServicio.crearPedidoParaUsuario(user.getUsername(), req.items());
        return ResponseEntity.ok(pedido.getIdPedido());
    } catch (IllegalArgumentException e) {           // p. ej. stock insuficiente
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }
}
```

```javascript
// static/js/carrito.js (Vista): envía el carrito al controlador
const items = xs.map(x => ({ idProducto: x.id, cantidad: x.cantidad }));
const r = await fetch('/pedidos', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ items })
});
```

Thymeleaf se usa para las plantillas y la seguridad de la vista (por ejemplo,
`sec:authorize="isAuthenticated()"` muestra el carrito solo a usuarios autenticados).

### 3.9 Sección "Funcionamiento conjunto de los patrones"
Cambiar "redirige a la vista mis-pedidos.html" por: "responde con el número de pedido y la vista
redirige a Mi Cuenta (`mi_cuenta.html`), que muestra el historial actualizado con su estado".

### 3.10 Capturas (sección 3.9.1)
Tomen capturas nuevas con precios en soles y con pedidos registrados. En la carpeta `capturas/` del zip (junto a la carpeta del proyecto)
hay ejemplos de cada pantalla, hechos con datos de demostración.

### 3.11 Sección 3.9.2
Pueden agregar la dirección pública de Render cuando esté desplegado.
