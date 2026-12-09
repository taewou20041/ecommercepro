// reportes.js - Lógica Avanzada (Mongo + SQL)

document.addEventListener('DOMContentLoaded', () => {
    cargarResumenGeneral();
    cargarClientesIntegrados();
});

async function cargarResumenGeneral() {
    const div = document.getElementById('statsGeneral');
    div.innerHTML = '<p>Cargando...</p>';
    try {
        const r = await fetch('/admin/reportes/api/clientes');
        const d = await r.json();
        div.innerHTML = `
            <div class="stat-box"><div class="label">Clientes</div><div class="value">${d.length}</div></div>
            <div class="stat-box"><div class="label">Pedidos</div><div class="value">${d.reduce((s, c) => s + c.cantidadPedidos, 0)}</div></div>
            <div class="stat-box"><div class="label">Ingresos</div><div class="value">${soles(d.reduce((s, c) => s + parseFloat(c.totalCompras||0), 0))}</div></div>
            <div class="stat-box"><div class="label">Comentarios</div><div class="value">${d.reduce((s, c) => s + c.cantidadComentarios, 0)}</div></div>
        `;
    } catch(e) { div.innerHTML = 'Error'; }
}

async function cargarClientesIntegrados() {
    const container = document.getElementById('clientesLista');
    if (!container) return;

    container.innerHTML = '<p style="text-align:center; padding:2rem;">Cargando lista...</p>';

    try {
        const r = await fetch('/admin/reportes/api/clientes');
        const data = await r.json();

        if (data.length === 0) {
            container.innerHTML = '<p style="text-align:center; padding:2rem;">No hay clientes registrados.</p>';
            return;
        }

        container.innerHTML = data.map(c => `
            <div class="cliente-item">
                <div class="cliente-header">
                    <div>
                        <div style="font-weight:bold; font-size:1.1rem; color:#333;">👤 ${esc(c.nombre)}</div>
                        <div style="color:#666; font-size:0.9rem;">${esc(c.email)}</div>
                    </div>
                    <div>
                        <button class="btn-view-green" onclick="verDetalleCliente(${c.idCliente})">
                            <img src="/Iconos/ojo.png" class="icono-small"> Ver detalle
                        </button>
                    </div>
                </div>
                <div style="display:flex; gap:10px; margin-top:10px;">
                    <span style="background:#d1fae5; color:#065f46; padding:2px 10px; border-radius:12px; font-size:0.85rem; font-weight:600;">
                        💰 ${soles(c.totalCompras)}
                    </span>
                    <span style="background:#e0e7ff; color:#3730a3; padding:2px 10px; border-radius:12px; font-size:0.85rem; font-weight:600;">
                        📦 ${c.cantidadPedidos} pedidos
                    </span>
                    <span style="background:#fff3cd; color:#856404; padding:2px 10px; border-radius:12px; font-size:0.85rem; font-weight:600;">
                        💬 ${c.cantidadComentarios} comentarios
                    </span>
                </div>
            </div>
        `).join('');

    } catch (e) {
        console.error(e);
        container.innerHTML = '<p style="color:red; text-align:center;">Error de conexión con el servidor.</p>';
    }
}

// =====================================================
// MODAL CLIENTE (VERSIÓN COMPLETA - SQL + MONGO)
// =====================================================
function verDetalleCliente(id) {
    fetch(`/admin/reportes/api/cliente/${id}`)
        .then(r => r.json())
        .then(data => {
             // 1. SQL Básico
             document.getElementById('mcId').textContent = data.cliente.idCliente;
             document.getElementById('mcNombre').textContent = data.cliente.nombre;
             document.getElementById('mcEmail').textContent = data.cliente.email;
             document.getElementById('mcTelefono').textContent = data.cliente.telefono || 'No registrado';
             document.getElementById('mcDireccion').textContent = data.cliente.direccion || 'No registrada';

             // 2. PREFERENCIAS (FORMATO LIMPIO)
             const boxPrefs = document.getElementById('boxPreferencias');
             if(data.clienteInfo && data.clienteInfo.preferencias) {
                 let html = '<ul style="padding-left:20px; margin:0;">';

                 // Iteramos las preferencias
                 for (const [key, val] of Object.entries(data.clienteInfo.preferencias)) {
                     // Si es un objeto (como notificaciones: {email: false, sms: true})
                     if (typeof val === 'object' && val !== null) {
                         // Filtramos SOLO lo que sea TRUE
                         const activos = Object.entries(val)
                             .filter(([k, v]) => v === true)
                             .map(([k, v]) => k.toUpperCase()); // Ej: ["SMS", "PROMOCIONES"]

                         if (activos.length > 0) {
                             html += `<li><strong>${esc(key)}:</strong> ${esc(activos.join(', '))}</li>`;
                         }
                     }
                     // Si es texto normal (idioma, metodoPago)
                     else if (val) {
                         html += `<li><strong>${esc(key)}:</strong> ${esc(val)}</li>`;
                     }
                 }
                 html += '</ul>';

                 // Si después de filtrar quedó vacío
                 if(html === '<ul style="padding-left:20px; margin:0;"></ul>') {
                     boxPrefs.innerHTML = '<p style="color:#999; font-style:italic;">Ninguna preferencia activa.</p>';
                 } else {
                     boxPrefs.innerHTML = html;
                 }
             } else {
                 boxPrefs.innerHTML = '<p style="color:#999; font-style:italic;">Sin preferencias registradas.</p>';
             }

             // 3. COMENTARIOS
             const boxCom = document.getElementById('listaComentariosMongo');
             boxCom.innerHTML = '';
             if(data.clienteInfo && data.clienteInfo.comentarios?.length) {
                 data.clienteInfo.comentarios.forEach(c => {
                     boxCom.innerHTML += `<div style="background:#eef2ff; padding:8px; margin-bottom:5px; border-radius:5px; border-left:3px solid #667eea;">
                        <b>${esc(c.texto)}</b><br>
                        <small style="color:#888;">${new Date(c.fecha).toLocaleString()}</small>
                     </div>`;
                 });
             } else { boxCom.innerHTML = '<p style="color:#999;">Sin mensajes.</p>'; }

             // Asegurar que la sección Mongo sea visible en Reportes
             if(document.getElementById('seccionMongo')) {
                 document.getElementById('seccionMongo').style.display = 'block';
             }

             document.getElementById('modalCliente').style.display = 'flex';
        });
}

function cerrarModalCliente() { document.getElementById('modalCliente').style.display = 'none'; }
window.onclick = function(e) { if(e.target.classList.contains('modal-overlay')) e.target.style.display='none'; }