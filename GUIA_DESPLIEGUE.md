# Guía de despliegue – ECommerce Pro

El sistema queda publicado en internet así (coincide con el diagrama de despliegue del informe, Figura 11):

| Nodo del diagrama | Servicio gratuito | Estado |
|---|---|---|
| Servidor de Aplicaciones (Spring Boot + Tomcat) | **Render** (Web Service con Docker) | por crear |
| Servidor de BD Relacional (PostgreSQL) | **Supabase** | ya lo usan |
| Servidor de BD Documental (MongoDB) | **MongoDB Atlas** | ya lo usan |

Como las dos bases de datos ya están en la nube, solo falta publicar la aplicación.

---

## Paso 0 – Bases de datos nuevas (diciembre 2026)

Como no se recordaban las cuentas antiguas, se crearon bases nuevas:

| Base | Servicio | Datos |
|---|---|---|
| PostgreSQL | Supabase, proyecto `ecommercepro` (East US) | Conexión por **Session pooler** |
| MongoDB | Atlas, cluster `ecommerce` (AWS N. Virginia, plan Free) | Acceso desde cualquier IP (`0.0.0.0/0`) |

1. `src/main/resources/secretos.properties` ya trae los datos de conexión. Reemplacen solo las palabras en
   MAYÚSCULAS: las dos contraseñas y el correo y la clave del administrador.
2. Ejecuten la app en su PC. La primera vez crea sola las tablas, los roles y el administrador
   (en la consola aparece `Administrador inicial creado`).
3. Carguen el catálogo: en Supabase, **SQL Editor** → peguen `src/main/resources/datos_ejemplo.sql` → **Run**.
4. Que `secretos.properties` no se suba a GitHub. Si el repositorio ya lo tenía, ejecuten una vez:

```bash
git rm --cached src/main/resources/secretos.properties
```

   Si responde `did not match any files`, el archivo nunca se subió y no hay que hacer nada más.

**No compartan el `.jar` que generan en su PC**: `secretos.properties` se empaqueta dentro del jar.

---

## Paso 1 – Subir esta versión a GitHub

Reemplacen el código del repositorio por esta versión y suban los cambios (`git add .`, `git commit`, `git push`).
Verifiquen en GitHub que **no** aparece `secretos.properties`.

## Paso 2 – Permitir que Render se conecte a MongoDB Atlas (ya hecho)

Atlas solo acepta conexiones desde las IP autorizadas, y Render (plan gratuito) no tiene una IP fija.

- Atlas → **Network Access** → **Add IP Address** → *Allow access from anywhere* (`0.0.0.0/0`) → Confirm.

La base sigue protegida por usuario y contraseña.

## Paso 3 – Crear el servicio en Render

1. Entren a <https://render.com> e inicien sesión con su cuenta de GitHub.
2. **New → Web Service** → elijan el repositorio del proyecto.
3. Configuración:
   - **Language / Runtime**: `Docker` (Render detecta el `Dockerfile` del proyecto).
   - **Branch**: la rama principal (`master` o `main`).
   - **Instance type**: `Free`.
4. En **Environment Variables** agreguen estas variables, copiando los valores de su `secretos.properties`:

| Variable en Render | Valor (de `secretos.properties`) |
|---|---|
| `DB_URL` | el valor de `supa.url` |
| `DB_USER` | el valor de `supa.user` |
| `DB_PASSWORD` | el valor de `supa.pass` |
| `MONGODB_URI` | el valor de `spring.data.mongodb.uri` (con la contraseña ya puesta) |
| `MONGODB_DATABASE` | el valor de `spring.data.mongodb.database` |

   Opcionales:

| Variable | Para qué |
|---|---|
| `ADMIN_EMAIL` y `ADMIN_PASSWORD` | No hacen falta: el administrador ya se creó al ejecutar la app en su PC (paso 0). |
| `STOCK_MINIMO` | Umbral de la alerta de stock del panel (por defecto 5). |

5. **Create Web Service**. La primera compilación tarda unos minutos. Al terminar, Render muestra la
   dirección pública, por ejemplo `https://ecommercepro.onrender.com`.

Cada `git push` a esa rama vuelve a desplegar la aplicación automáticamente.

## Paso 4 – Probar

1. Abran la dirección: debe aparecer el catálogo.
2. Inicien sesión con el administrador de `app.admin.email` → panel de administración.
3. Registren un cliente de prueba, hagan un pedido y revisen que el stock baje.

### Catálogo de ejemplo

`src/main/resources/datos_ejemplo.sql` carga 14 productos (celulares y accesorios, precios en soles).
Si se ejecuta dos veces, no duplica productos.

---

## Cosas que hay que saber del plan gratuito

- **Render se "duerme"** si pasan 15 minutos sin visitas, y la siguiente visita tarda alrededor de un minuto
  en responder. **Abran la página uno o dos minutos antes de la sustentación.**
- **Supabase** puede pausar un proyecto gratuito que no se usa por varios días; se reactiva desde su panel.
- La memoria del plan gratuito (512 MB) alcanza: en las pruebas la app usó unos 270 MB.

## Ejecutar en su PC (como antes)

Con `secretos.properties` en `src/main/resources`, ejecuten la app desde IntelliJ como siempre, o desde la terminal
(en Windows usen `mvnw.cmd` en lugar de `./mvnw`):

```bash
./mvnw spring-boot:run
```

Las pruebas unitarias (no necesitan base de datos):

```bash
./mvnw test -Dtest=PedidoServicioTest
```
