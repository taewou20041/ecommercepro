// panel.js - Lógica COMPLETA del Panel de Administración
// (usa esc() y soles() de util.js)

let currentTab = 'resumen';
let productos = [];
let pedidos = [];
let clientes = [];

// VARIABLES PARA ELIMINACIÓN GENÉRICA
let idParaBorrar = null;
let tipoParaBorrar = ''; // 'producto' o 'cliente'

const CATEGORIAS = ['Celulares', 'Accesorios', 'Audio', 'Smartwatches', 'Electrónicos', 'Otros'];
const IMG_GENERICA = '/img/productos/generico.svg';

document.addEventListener('DOMContentLoaded', () => {
    initTabs();
    cargarResumen();
});

function initTabs() {
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.addEventListener('click', () => switchTab(btn.dataset.tab));
    });
}

function switchTab(name) {
    currentTab = name;
    document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
    document.querySelector(`[data-tab="${name}"]`).classList.add('active');

    document.querySelectorAll('.tab-content').forEach(c => c.style.display = 'none');
    document.getElementById(`${name}Content`).style.display = 'block';

    if(name === 'resumen') cargarResumen();
    if(name === 'productos') cargarProductos();
    if(name === 'pedidos') cargarPedidos();
    if(name === 'clientes') cargarClientes();
}

// Lee el mensaje de error que envía el servidor ({"error": "..."})
async function mensajeError(r, porDefecto) {
    try { const d = await r.json(); return d.error || porDefecto; } catch { return porDefecto; }
}

// =========================================================
// 1. RESUMEN
// =========================================================
async function cargarResumen() {
    try {
        const r = await fetch('/admin/resumen');
        if(!r.ok) return;
        const d = await r.json();
        document.getElementById('ingresosTotales').textContent = soles(d.ingresosTotales);
        document.getElementById('totalPedidos').textContent = d.totalPedidos;
        document.getElementById('totalClientes').textContent = d.totalClientes;
        document.getElementById('totalProductos').textContent = d.totalProductos;
        cargarStockBajo();
        cargarPedidosRecientes();
    } catch(e) { console.error(e); }
}

// Alerta de stock mínimo: productos que hay que reabastecer
async function cargarStockBajo() {
    const div = document.getElementById('stockBajo');
    if (!div) return;
    try {
        const r = await fetch('/admin/productos/stock-bajo');
        const d = await r.json();
        if (!d.productos.length) {
            div.innerHTML = `<p style="text-align:center; color:#166534;">✅ Todos los productos tienen más de ${d.stockMinimo} unidades.</p>`;
            return;
        }
        div.innerHTML = `<p style="margin:0 0 8px; color:#9a3412;">${d.productos.length} producto(s) con stock igual o menor a ${d.stockMinimo} unidades:</p>` +
            d.productos.map(p => `
                <div style="display:flex; justify-content:space-between; padding:6px 0; border-bottom:1px solid #fed7aa;">
                    <span>${esc(p.nombre)}</span>
                    <strong style="color:${p.stock === 0 ? '#b91c1c' : '#c2410c'};">${p.stock === 0 ? 'AGOTADO' : p.stock + ' und.'}</strong>
                </div>`).join('');
    } catch(e) { div.innerHTML = '<p style="text-align:center;">No se pudo cargar la alerta.</p>'; }
}

async function cargarPedidosRecientes() {
    try {
        const r = await fetch('/admin/pedidos');
        const d = await r.json();
        const rec = d.slice(0, 5); // ya vienen del más reciente al más antiguo
        const div = document.getElementById('pedidosRecientes');

        if(div) {
            div.innerHTML = rec.length ? rec.map(p => `
                <div class="pedido-item" style="display:flex; justify-content:space-between; align-items:center; padding:1rem; border-bottom:1px solid #eee;">
                    <div><strong>#${esc(p.idPedido)}</strong><br><small>${esc(p.cliente?.nombre || 'N/A')}</small></div>
                    <div>${etiquetaEstado(p.estado)}</div>
                    <div style="font-weight:bold; color:#667eea;">${soles(p.total)}</div>
                </div>`).join('') : '<p style="text-align:center; padding:1rem;">Sin pedidos</p>';
        }
    } catch(e) {}
}

// =========================================================
// 2. PRODUCTOS (Sin ID, con Toast y Modal Borrar)
// =========================================================
async function cargarProductos() {
    try {
        const r = await fetch('/admin/productos');
        productos = await r.json();
        renderProductos();
    } catch(e) { console.error(e); }
}

function renderProductos() {
    const div = document.getElementById('productosLista');
    div.innerHTML = `
        <div style="display:flex; justify-content:space-between; margin-bottom:1rem; align-items:center;">
            <h3>Gestión de Productos</h3>
            <button onclick="mostrarFormProducto()" class="btn-primary" style="display:flex; align-items:center; gap:5px;">
                + Nuevo Producto
            </button>
        </div>
        <div class="tabla-container"><table class="admin-table">
        <thead><tr>
            <th>Img</th> <th>Nombre</th>
            <th>Cat</th>
            <th>Precio</th>
            <th>Stock</th>
            <th>Acciones</th>
        </tr></thead>
        <tbody>
        ${productos.map(p => `<tr>
            <td><img src="${esc(p.imagenUrl || IMG_GENERICA)}" onerror="this.onerror=null; this.src='${IMG_GENERICA}'" style="width:40px; height:40px; object-fit:cover; border-radius:4px;"></td>
            <td>${esc(p.nombre)}</td>
            <td><span style="background:#e3f2fd; padding:2px 8px; border-radius:10px; font-size:0.8rem;">${esc(p.categoria)}</span></td>
            <td>${soles(p.precio)}</td>
            <td style="${p.stock <= 5 ? 'color:#c2410c; font-weight:bold;' : ''}">${esc(p.stock)}</td>
            <td>
                <button onclick="editarProducto(${Number(p.idProducto)})" class="btn-edit"><img src="/Iconos/lapiz.png" class="icono-small"> Editar</button>
                <button onclick="prepararEliminacion(${Number(p.idProducto)}, 'producto')" class="btn-delete"><img src="/Iconos/basura.png" class="icono-small"> Eliminar</button>
            </td>
        </tr>`).join('')}
        </tbody></table></div><div id="formProductoContainer"></div>`;
}

// --- FORMULARIO PRODUCTO ---
function mostrarFormProducto(id=null) { mostrarFormularioCompleto(id); }
function cerrarFormProducto(){ document.getElementById('formProductoContainer').innerHTML=''; }

function mostrarFormularioCompleto(id=null) {
    const p = id ? productos.find(x=>x.idProducto===id) : null;
    const categorias = p && p.categoria && !CATEGORIAS.includes(p.categoria) ? [...CATEGORIAS, p.categoria] : CATEGORIAS;
    const html = `
        <div class="modal-overlay" style="display:flex; z-index:1500;">
            <div class="modal-content modal-form" style="background:white; padding:30px; width:600px; border-radius:12px;">
                <div class="modal-header" style="display:flex; justify-content:space-between; margin-bottom:20px;">
                    <h3 style="margin:0;">${p?'Editar':'Nuevo'} Producto</h3>

                    <span class="close-btn" onclick="cerrarFormProducto()">&times;</span>
                </div>
            <form onsubmit="procesarGuardado(event, ${!!p}, ${p ? Number(id) : 'null'})">
                <div class="form-grid" style="display:grid; gap:15px;">
                    <div class="form-group"><label>Nombre *</label><input id="pNombre" value="${p?esc(p.nombre):''}" class="form-control" required minlength="3"></div>
                    <div class="form-group"><label>Descripción</label><textarea id="pDesc" class="form-control">${p?esc(p.descripcion||''):''}</textarea></div>
                    <div class="form-group"><label>Categoría *</label>
                        <select id="pCat" class="form-control">
                            ${categorias.map(c => `<option value="${esc(c)}" ${p&&p.categoria===c?'selected':''}>${esc(c)}</option>`).join('')}
                        </select>
                    </div>
                    <div style="display:grid; grid-template-columns:1fr 1fr; gap:15px;">
                        <div class="form-group"><label>Precio (S/) *</label><input type="number" step="0.01" min="0.01" id="pPrecio" value="${p?esc(p.precio):''}" class="form-control" required></div>
                        <div class="form-group"><label>Stock *</label><input type="number" min="0" step="1" id="pStock" value="${p?esc(p.stock):''}" class="form-control" required></div>
                    </div>
                    <div class="form-group"><label>URL Imagen</label><input id="pImg" value="${p?esc(p.imagenUrl||''):''}" class="form-control" placeholder="https://... (opcional)"></div>
                </div>
                <div class="modal-actions" style="margin-top:20px; text-align:right; border-top:1px solid #eee; padding-top:15px;">
                    <button type="button" class="btn-cancel" onclick="cerrarFormProducto()" style="margin-right:10px;">Cancelar</button>
                    <button type="submit" class="btn-save">Guardar</button>
                </div>
            </form>
        </div>
    </div>`;
    document.getElementById('formProductoContainer').innerHTML = html;
}

async function procesarGuardado(e, isEdit, id) {
    e.preventDefault();
    const data = {
        nombre: document.getElementById('pNombre').value.trim(),
        descripcion: document.getElementById('pDesc').value,
        categoria: document.getElementById('pCat').value,
        precio: parseFloat(document.getElementById('pPrecio').value),
        stock: parseInt(document.getElementById('pStock').value),
        imagenUrl: document.getElementById('pImg').value.trim() || null
    };
    try {
        const url = isEdit ? `/admin/productos/${id}` : '/admin/productos';
        const r = await fetch(url, {method: isEdit?'PUT':'POST', headers:{'Content-Type':'application/json'}, body:JSON.stringify(data)});
        if(!r.ok) {
            mostrarNotificacion(await mensajeError(r, 'Error al guardar'), 'error');
            return;
        }

        cerrarFormProducto();
        cargarProductos();
        mostrarNotificacion(isEdit ? 'Producto editado correctamente' : 'Producto agregado correctamente', 'success');
    } catch(err) {
        mostrarNotificacion('Error de conexión', 'error');
    }
}

// =========================================================
// 3. PEDIDOS
// =========================================================
async function cargarPedidos() {
    try {
        const r = await fetch('/admin/pedidos');
        if(!r.ok) return;
        pedidos = await r.json();
        const div = document.getElementById('pedidosLista');
        div.innerHTML = `
            <h3>Gestión de Pedidos</h3>
            <table class="admin-table"><thead><tr><th>ID</th><th>Cliente</th><th>Fecha</th><th>Estado</th><th>Total</th><th>Acciones</th></tr></thead><tbody>
            ${pedidos.length ? pedidos.map(p => `
                <tr>
                    <td>#${esc(p.idPedido)}</td><td>${esc(p.cliente?.nombre || 'N/A')}</td><td>${esc(formatearFecha(p.fechaPedido))}</td>
                    <td>${etiquetaEstado(p.estado)}</td><td>${soles(p.total)}</td>
                    <td><button onclick="verDetallePedido(${Number(p.idPedido)})" class="btn-view"><img src="/Iconos/ojo.png" class="icono-small"> Ver</button></td>
                </tr>`).join('') : '<tr><td colspan="6" style="text-align:center; padding:1rem;">Sin pedidos</td></tr>'}
            </tbody></table>`;
    } catch(e) { console.error(e); }
}

// "2026-11-22" -> fecha local sin desfase de zona horaria
function formatearFecha(iso) {
    if (!iso) return '';
    const [a, m, d] = String(iso).split('-').map(Number);
    return new Date(a, m - 1, d).toLocaleDateString('es-PE');
}

// Siguientes estados permitidos (igual que en PedidoServicio)
const SIGUIENTES = {
    CONFIRMADO: [['DESPACHADO', '🚚 Marcar despachado'], ['ANULADO', '↩️ Anular y devolver stock']],
    DESPACHADO: [['ENTREGADO', '✅ Marcar entregado']],
    ENTREGADO: [],
    ANULADO: []
};

async function verDetallePedido(id) {
    const p = pedidos.find(x => x.idPedido === id);
    if(!p) return;
    document.getElementById('mIdPedido').textContent = `#${p.idPedido}`;
    document.getElementById('mCliente').textContent = p.cliente?.nombre || 'Eliminado';
    document.getElementById('mEmail').textContent = p.cliente?.email || 'N/A';
    document.getElementById('mFecha').textContent = formatearFecha(p.fechaPedido);
    document.getElementById('mEstado').innerHTML = etiquetaEstado(p.estado);
    document.getElementById('mTotal').textContent = soles(p.total);

    const lineas = document.getElementById('mLineas');
    lineas.innerHTML = '<p style="color:#666;">Cargando productos...</p>';
    const acciones = document.getElementById('mAcciones');
    acciones.innerHTML = (SIGUIENTES[p.estado || 'CONFIRMADO'] || []).map(([estado, texto]) =>
        `<button class="${estado === 'ANULADO' ? 'btn-delete' : 'btn-view'}" onclick="cambiarEstadoPedido(${Number(p.idPedido)}, '${estado}')">${texto}</button>`).join('');
    document.getElementById('modalDetalle').style.display = 'flex';

    try {
        const r = await fetch(`/admin/pedidos/${id}/detalle`);
        const d = await r.json();
        lineas.innerHTML = `
            <table class="admin-table" style="font-size:0.9rem;">
                <thead><tr><th>Producto</th><th>Cant.</th><th>P. unit.</th><th>Subtotal</th></tr></thead>
                <tbody>${d.map(l => `<tr><td>${esc(l.producto)}</td><td>${esc(l.cantidad)}</td><td>${soles(l.precioUnitario)}</td><td>${soles(l.subtotal)}</td></tr>`).join('')}</tbody>
            </table>`;
    } catch(e) { lineas.innerHTML = '<p>No se pudo cargar el detalle.</p>'; }
}

async function cambiarEstadoPedido(id, estado) {
    if (estado === 'ANULADO' && !confirm('¿Anular el pedido? Las unidades volverán al inventario.')) return;
    try {
        const r = await fetch(`/admin/pedidos/${id}/estado`, {
            method: 'PUT', headers: {'Content-Type': 'application/json'}, body: JSON.stringify({ estado })
        });
        if (!r.ok) {
            mostrarNotificacion(await mensajeError(r, 'No se pudo cambiar el estado'), 'error');
            return;
        }
        mostrarNotificacion('Pedido #' + id + ': ' + estado, 'success');
        await cargarPedidos();
        verDetallePedido(id);
    } catch(e) { mostrarNotificacion('Error de conexión', 'error'); }
}

// =========================================================
// 4. CLIENTES (Con borrado genérico)
// =========================================================
async function cargarClientes() {
    try {
        const r = await fetch('/admin/clientes');
        if(!r.ok) return;
        clientes = await r.json();
        const div = document.getElementById('clientesLista');
        div.innerHTML = `
            <h3>Gestión de Clientes</h3>
            <table class="admin-table"><thead><tr><th>Nombre</th><th>Email</th><th>Acciones</th></tr></thead><tbody>
            ${clientes.map(c => `<tr>
                <td>${esc(c.nombre)}</td><td>${esc(c.email)}</td>
                <td>
                    <button onclick="verDetalleCliente(${Number(c.idCliente)})" class="btn-view"><img src="/Iconos/ojo.png" class="icono-small"> Ver Info</button>
                    <button onclick="prepararEliminacion(${Number(c.idCliente)}, 'cliente')" class="btn-delete"><img src="/Iconos/basura.png" class="icono-small"> Eliminar</button>
                </td>
            </tr>`).join('')}
            </tbody></table>`;
    } catch(e) { console.error(e); }
}

function verDetalleCliente(id) {
    const c = clientes.find(x => x.idCliente === id);
    if (c) {
        document.getElementById('mcId').textContent = c.idCliente;
        document.getElementById('mcNombre').textContent = c.nombre;
        document.getElementById('mcEmail').textContent = c.email;
        document.getElementById('mcTelefono').textContent = c.telefono || 'N/A';
        document.getElementById('mcDireccion').textContent = c.direccion || 'N/A';
        document.getElementById('modalCliente').style.display = 'flex';
    }
}

// =========================================================
// 5. ELIMINACIÓN MAESTRA (Productos + Clientes)
// =========================================================
function prepararEliminacion(id, tipo) {
    idParaBorrar = id;
    tipoParaBorrar = tipo;
    const modal = document.getElementById('modalBorrar');
    if(modal) modal.style.display = 'flex';
}

function cerrarModalBorrar() {
    document.getElementById('modalBorrar').style.display = 'none';
    idParaBorrar = null;
    tipoParaBorrar = '';
}

async function ejecutarBorradoMaestro() {
    if (!idParaBorrar || !tipoParaBorrar) return;

    const tipo = tipoParaBorrar;
    const url = tipo === 'producto' ? `/admin/productos/${idParaBorrar}` : `/admin/clientes/${idParaBorrar}`;
    const msg = tipo === 'producto' ? 'Producto eliminado' : 'Cliente eliminado';

    try {
        const r = await fetch(url, { method: 'DELETE' });
        if (r.ok) {
            if (tipo === 'producto') cargarProductos();
            if (tipo === 'cliente') cargarClientes();
            mostrarNotificacion(msg, 'success');
        } else {
            // p. ej. 409: tiene ventas o pedidos registrados
            mostrarNotificacion(await mensajeError(r, 'No se pudo eliminar'), 'error');
        }
    } catch {
        mostrarNotificacion('Error de conexión', 'error');
    }
    cerrarModalBorrar();
}

// =========================================================
// UTILS (Toast, Modales)
// =========================================================
function mostrarNotificacion(mensaje, tipo) {
    const div = document.createElement('div');
    div.className = `toast-msg ${tipo}`;
    div.textContent = `${tipo === 'success' ? '✅' : '❌'} ${mensaje}`;
    document.body.appendChild(div);
    setTimeout(() => div.classList.add('show'), 10);
    // los errores se leen con más calma
    setTimeout(() => { div.classList.remove('show'); setTimeout(() => div.remove(), 300); }, tipo === 'success' ? 1800 : 4000);
}

function editarProducto(id){ mostrarFormularioCompleto(id); }
function cerrarModal() { document.getElementById('modalDetalle').style.display = 'none'; }
function cerrarModalCliente() { document.getElementById('modalCliente').style.display = 'none'; }

window.onclick = function(e) {
    if(e.target.classList.contains('modal-overlay')) {
        e.target.style.display = 'none';
        cerrarFormProducto();
    }
}
