// util.js - funciones compartidas por todas las vistas

// Evita que un nombre o comentario con etiquetas HTML se ejecute en la página (XSS)
function esc(valor) {
  return String(valor ?? '')
    .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
}

// Montos en soles: S/ 1,234.50
const _soles = new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN' });
function soles(n) {
  return _soles.format(+n || 0);
}

// Etiqueta de color para el estado del pedido
const COLORES_ESTADO = {
  CONFIRMADO: ['#e0f2fe', '#075985'],
  DESPACHADO: ['#fef3c7', '#92400e'],
  ENTREGADO: ['#dcfce7', '#166534'],
  ANULADO: ['#fee2e2', '#991b1b']
};
function etiquetaEstado(estado) {
  const e = estado || 'CONFIRMADO';
  const [fondo, texto] = COLORES_ESTADO[e] || ['#eee', '#333'];
  return `<span style="background:${fondo}; color:${texto}; padding:2px 10px; border-radius:12px; font-size:0.8rem; font-weight:600;">${esc(e)}</span>`;
}
