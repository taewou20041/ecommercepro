-- Catálogo de ejemplo de ECommerce Pro (celulares y accesorios, precios en soles).
-- Ejecutar después de que la aplicación haya creado las tablas (arrancarla una vez).
-- Se puede ejecutar varias veces: solo inserta los productos que aún no existen (por nombre).
-- Las imágenes son ilustraciones incluidas en la app: /img/productos/*.svg

INSERT INTO productos (nombre, descripcion, categoria, precio, stock, imagen_url)
SELECT v.nombre, v.descripcion, v.categoria, v.precio, v.stock, v.imagen_url
FROM (VALUES
  ('Celular Samsung Galaxy A15 128GB', 'Pantalla 6.5" Super AMOLED, 6GB RAM, cámara 50MP, batería 5000mAh', 'Celulares', 649.00, 25, '/img/productos/celular.svg', 1),
  ('Celular Xiaomi Redmi 13C 128GB', 'Pantalla 6.74" 90Hz, 6GB RAM, cámara 50MP, carga rápida 18W', 'Celulares', 499.00, 30, '/img/productos/celular.svg', 2),
  ('Celular Motorola Moto G24 128GB', 'Pantalla 6.56" 90Hz, 4GB RAM, parlantes estéreo Dolby Atmos', 'Celulares', 549.00, 18, '/img/productos/celular.svg', 3),
  ('Celular Honor X6b 256GB', 'Pantalla 6.56", 6GB RAM, batería 5200mAh', 'Celulares', 599.00, 12, '/img/productos/celular.svg', 4),
  ('Celular iPhone 13 128GB', 'Pantalla 6.1" Super Retina XDR, chip A15 Bionic, cámara dual 12MP', 'Celulares', 2399.00, 6, '/img/productos/celular.svg', 5),
  ('Cargador rápido USB-C 25W', 'Cargador de pared con carga rápida PD, compatible con Android y iPhone', 'Accesorios', 59.00, 60, '/img/productos/cargador.svg', 6),
  ('Cable USB-C a USB-C 1m', 'Cable trenzado de carga rápida 60W y transferencia de datos', 'Accesorios', 25.00, 100, '/img/productos/cable.svg', 7),
  ('Cable USB-C a Lightning 1m', 'Cable de carga rápida para iPhone', 'Accesorios', 39.00, 45, '/img/productos/cable.svg', 8),
  ('Funda de silicona para Galaxy A15', 'Funda flexible con interior de microfibra y bordes elevados', 'Accesorios', 29.00, 40, '/img/productos/funda.svg', 9),
  ('Mica de vidrio templado 9H', 'Protector de pantalla anti rayones, instalación sin burbujas', 'Accesorios', 19.00, 80, '/img/productos/mica.svg', 10),
  ('Power bank 10000mAh', 'Batería portátil con dos salidas USB y carga rápida 20W', 'Accesorios', 79.00, 4, '/img/productos/powerbank.svg', 11),
  ('Audífonos Bluetooth TWS', 'Audífonos inalámbricos con estuche de carga y 20 horas de batería', 'Audio', 89.00, 35, '/img/productos/audifonos.svg', 12),
  ('Audífonos con cable USB-C', 'Audífonos con micrófono y control de volumen', 'Audio', 35.00, 3, '/img/productos/audifonos.svg', 13),
  ('Smartwatch deportivo', 'Reloj inteligente con monitor de ritmo cardiaco y notificaciones', 'Smartwatches', 199.00, 10, '/img/productos/smartwatch.svg', 14)
) AS v(nombre, descripcion, categoria, precio, stock, imagen_url, orden)
WHERE NOT EXISTS (SELECT 1 FROM productos p WHERE p.nombre = v.nombre)
ORDER BY v.orden;

-- Dos productos quedan con stock bajo (4 y 3 unidades) para mostrar la alerta de stock mínimo del panel.
