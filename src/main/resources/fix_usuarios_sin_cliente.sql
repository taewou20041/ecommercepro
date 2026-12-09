-- Script para corregir usuarios sin cliente asociado
-- Ejecutar este script si hay usuarios que se crearon antes de implementar la asociación automática

-- 1. Verificar cuántos usuarios no tienen cliente asociado
SELECT u.id, u.nombre_usuario, u.cliente_id
FROM usuarios u
WHERE u.cliente_id IS NULL;

-- 2. Para cada usuario sin cliente, crear uno automáticamente
-- Nota: Ejecutar esto solo si hay usuarios sin cliente

-- Opción A: Crear clientes para usuarios sin cliente (usar con cuidado)
-- INSERT INTO clientes (nombre, email, telefono, fecha_registro)
-- SELECT
--     u.nombre_usuario as nombre,
--     CONCAT(u.nombre_usuario, '@example.com') as email,
--     NULL as telefono,
--     CURRENT_DATE as fecha_registro
-- FROM usuarios u
-- WHERE u.cliente_id IS NULL;

-- Opción B: Asociar manualmente (ejemplo para un usuario específico)
-- Paso 1: Crear el cliente
-- INSERT INTO clientes (nombre, email, telefono, fecha_registro)
-- VALUES ('Nombre del Usuario', 'email@ejemplo.com', NULL, CURRENT_DATE);

-- Paso 2: Obtener el ID del cliente recién creado
-- SELECT id_cliente FROM clientes WHERE email = 'email@ejemplo.com';

-- Paso 3: Asociar el cliente al usuario
-- UPDATE usuarios SET cliente_id = [ID_OBTENIDO] WHERE nombre_usuario = 'nombre_usuario';

-- 3. Verificar que todos los usuarios ahora tienen cliente
SELECT u.id, u.nombre_usuario, u.cliente_id, c.nombre as nombre_cliente, c.email
FROM usuarios u
LEFT JOIN clientes c ON u.cliente_id = c.id_cliente
ORDER BY u.id;

-- 4. Verificar usuarios sin ROLE_USER
SELECT u.id, u.nombre_usuario,
       (SELECT COUNT(*) FROM usuarios_roles ur WHERE ur.usuario_id = u.id) as cantidad_roles
FROM usuarios u
WHERE NOT EXISTS (
    SELECT 1 FROM usuarios_roles ur
    JOIN roles r ON ur.rol_id = r.id
    WHERE ur.usuario_id = u.id AND r.nombre = 'ROLE_USER'
);

