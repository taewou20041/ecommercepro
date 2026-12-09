let idClienteActual = null;

document.addEventListener('DOMContentLoaded', async () => {
  // Cargar perfil básico (PostgreSQL)
  try {
    const r = await fetch('/clientes/mi-perfil');
    if (!r.ok) throw new Error('No se pudo obtener el perfil');
    const data = await r.json();
    const c = data.cliente || {};
    idClienteActual = c.idCliente;

    document.getElementById('nombre').textContent = c.nombre || 'Usuario';
    document.getElementById('email').textContent = c.email || '-';
    document.getElementById('telefono').textContent = c.telefono || '-';
    document.getElementById('fecha').textContent = c.fechaRegistro || '-';

    // Cargar perfil completo (PostgreSQL + MongoDB)
    if (idClienteActual) {
      await cargarPerfilCompleto(idClienteActual);
    }
  } catch (e) {
    console.error('Error cargando perfil:', e);
    document.getElementById('nombre').textContent = 'Usuario';
    document.getElementById('email').textContent = '-';
    document.getElementById('telefono').textContent = '-';
    document.getElementById('fecha').textContent = '-';
  }

  // Configurar formularios
  configurarFormularios();
});

// Cargar datos completos integrando PostgreSQL y MongoDB
async function cargarPerfilCompleto(idCliente) {
  try {
    const r = await fetch(`/api/perfil/${idCliente}`);
    if (!r.ok) return;

    const data = await r.json();

    // Cargar preferencias (MongoDB)
    if (data.clienteInfo && data.clienteInfo.preferencias) {
      const prefs = data.clienteInfo.preferencias;
      if (prefs.idioma) document.getElementById('idioma').value = prefs.idioma;
      if (prefs.metodoPago) document.getElementById('metodoPago').value = prefs.metodoPago;

      if (prefs.notificaciones) {
        document.getElementById('notifEmail').checked = prefs.notificaciones.email || false;
        document.getElementById('notifSMS').checked = prefs.notificaciones.sms || false;
        document.getElementById('notifPromo').checked = prefs.notificaciones.promociones || false;
      }
    }

    // Cargar comentarios (MongoDB)
    if (data.clienteInfo && data.clienteInfo.comentarios && data.clienteInfo.comentarios.length > 0) {
      mostrarComentarios(data.clienteInfo.comentarios);
    }

    // Cargar pedidos (PostgreSQL)
    if (data.pedidos && data.pedidos.length > 0) {
      mostrarPedidos(data.pedidos);
    }
  } catch (e) {
    console.error('Error cargando perfil completo:', e);
  }
}

// Mostrar comentarios
function mostrarComentarios(comentarios) {
  const lista = document.getElementById('listaComentarios');
  const noComentarios = document.getElementById('noComentarios');

  if (comentarios.length === 0) {
    noComentarios.style.display = 'flex';
    return;
  }

  noComentarios.style.display = 'none';
  lista.innerHTML = comentarios.map(c => `
    <div style="padding:12px; background:#f9f9f9; border-radius:6px; border-left:3px solid #2196F3;">
      <div style="font-size:14px; color:#333; margin-bottom:4px;">${esc(c.texto)}</div>
      <div class="muted" style="font-size:12px;">${formatearFecha(c.fecha)}</div>
    </div>
  `).join('');
}

// Mostrar pedidos
function mostrarPedidos(pedidos) {
  const contenedor = document.getElementById('pedidos');
  const noPedidos = document.getElementById('nop');

  if (pedidos.length === 0) {
    noPedidos.style.display = 'flex';
    return;
  }

  noPedidos.style.display = 'none';
  contenedor.innerHTML = pedidos.map(p => `
    <div style="padding:12px; background:#f9f9f9; border-radius:6px;">
      <div style="display:flex; justify-content:space-between; margin-bottom:4px;">
        <strong>Pedido #${esc(p.idPedido)}</strong>
        <span style="color:#4CAF50; font-weight:bold;">${soles(p.total)}</span>
      </div>
      <div style="display:flex; justify-content:space-between; align-items:center;">
        <span class="muted" style="font-size:12px;">${esc(p.fechaPedido)}</span>
        ${etiquetaEstado(p.estado)}
      </div>
    </div>
  `).join('');
}

// Formatear fecha
function formatearFecha(fecha) {
  if (!fecha) return '';
  const f = new Date(fecha);
  return f.toLocaleDateString('es-ES', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  });
}

// Configurar formularios
function configurarFormularios() {
  // Formulario de preferencias
  document.getElementById('formPreferencias').addEventListener('submit', async (e) => {
    e.preventDefault();

    if (!idClienteActual) {
      mostrarNotificacion('No se pudo identificar el cliente', 'error');
      return;
    }

    const preferencias = {
      idioma: document.getElementById('idioma').value,
      metodoPago: document.getElementById('metodoPago').value,
      notificaciones: {
        email: document.getElementById('notifEmail').checked,
        sms: document.getElementById('notifSMS').checked,
        promociones: document.getElementById('notifPromo').checked
      }
    };

    try {
      const r = await fetch(`/api/perfil/${idClienteActual}/preferencias`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(preferencias)
      });

      if (r.ok) {
        // CAMBIO: Notificación flotante
        mostrarNotificacion('Preferencias guardadas exitosamente', 'success');
      } else {
        mostrarNotificacion('Error al guardar preferencias', 'error');
      }
    } catch (e) {
      console.error('Error:', e);
      mostrarNotificacion('Error de conexión', 'error');
    }
  });

  // Formulario de comentarios
  document.getElementById('formComentario').addEventListener('submit', async (e) => {
    e.preventDefault();

    if (!idClienteActual) {
      mostrarNotificacion('No se pudo identificar el cliente', 'error');
      return;
    }

    const texto = document.getElementById('nuevoComentario').value.trim();
    if (!texto) {
      mostrarNotificacion('El comentario no puede estar vacío', 'error');
      return;
    }

    try {
      const r = await fetch(`/api/perfil/${idClienteActual}/comentarios`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ texto })
      });

      if (r.ok) {
        document.getElementById('nuevoComentario').value = '';
        // CAMBIO: Notificación flotante y recarga
        mostrarNotificacion('Comentario agregado exitosamente', 'success');
        await cargarPerfilCompleto(idClienteActual);
      } else {
        mostrarNotificacion('Error al agregar comentario', 'error');
      }
    } catch (e) {
      console.error('Error:', e);
      mostrarNotificacion('Error de conexión', 'error');
    }
  });
}

// =========================================================
// NUEVA FUNCIÓN: NOTIFICACIÓN FLOTANTE (TOAST)
// =========================================================
function mostrarNotificacion(mensaje, tipo) {
    const div = document.createElement('div');
    div.className = `toast-msg ${tipo}`;

    // Icono dinámico según tipo (usando tus PNG)
    const iconoUrl = tipo === 'success' ? '/Iconos/actualizar.png' : '/Iconos/reporte.png';

    div.innerHTML = `
        <img src="${iconoUrl}" style="width:20px; height:20px; margin-right:10px; vertical-align:middle; filter: brightness(0) invert(1);">
        <span>${mensaje}</span>
    `;

    document.body.appendChild(div);

    // Animación Entrada
    setTimeout(() => div.classList.add('show'), 10);

    // Animación Salida (2 segundos)
    setTimeout(() => {
        div.classList.remove('show');
        setTimeout(() => div.remove(), 300);
    }, 2000);
}


