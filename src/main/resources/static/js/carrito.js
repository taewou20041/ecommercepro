const KEY='carrito';
const leer=()=>{ try{return JSON.parse(localStorage.getItem(KEY))||[]}catch{return[]} };
const guardar=xs=>localStorage.setItem(KEY, JSON.stringify(xs));
const formato=soles;

function render(){
  const xs=leer();
  const empty=document.getElementById('empty');
  const list=document.getElementById('list');
  const summary=document.getElementById('summary');
  if(!xs.length){
    empty.style.display='block'; list.style.display='none'; summary.style.display='none';
    return;
  }
  empty.style.display='none'; list.style.display='grid'; summary.style.display='flex';

  list.innerHTML = xs.map(x=>{
    const imagenUrl = esc(x.imagenUrl || '/img/productos/generico.svg');
    const nombre = esc(x.nombre);
    return `
    <div class="card" style="display:flex; gap:12px; align-items:center; padding:12px; border-radius:12px">
      <img src="${imagenUrl}"
           style="width:120px; height:90px; object-fit:cover; border-radius:8px"
           alt="${nombre}"
           onerror="this.onerror=null; this.src='/img/productos/generico.svg'">
      <div style="flex:1">
        <div class="card-title">${nombre}</div>
        <div class="hero-sub">${formato(x.precio)} x ${x.cantidad}</div>
      </div>
      <div style="display:flex; gap:8px">
        <button class="btn btn-ghost" onclick="cambiarCantidad(${x.id}, -1)">-</button>
        <button class="btn btn-ghost" onclick="cambiarCantidad(${x.id}, 1)">+</button>
        <button class="btn btn-ghost" onclick="eliminar(${x.id})">Quitar</button>
      </div>
    </div>
  `}).join('');

  const tot = xs.reduce((s,x)=>s + x.precio * x.cantidad, 0);
  document.getElementById('total').textContent = formato(tot);
}

function cambiarCantidad(id, delta){
  const xs=leer();
  const i=xs.findIndex(x=>x.id===id);
  if(i>=0){
    if(delta>0 && xs[i].stock && xs[i].cantidad + delta > xs[i].stock){
      mostrarMensaje('Solo hay ' + xs[i].stock + ' unidades disponibles', 'error');
      return;
    }
    xs[i].cantidad += delta;
    if(xs[i].cantidad<=0) xs.splice(i,1);
    guardar(xs);
    render();
  }
}
function eliminar(id){
  guardar(leer().filter(x=>x.id!==id));
  render();
}
function vaciarCarrito(){
  guardar([]);
  render();
}

async function comprar(){
  const xs=leer();
  if(!xs.length){
    mostrarMensaje(typeof t === 'function' ? t('carritoVacio') : 'El carrito está vacío', 'error');
    return;
  }

  try {
    const items = xs.map(x=>({ idProducto:x.id, cantidad:x.cantidad }));
    console.log('Enviando pedido con items:', items);

    const r = await fetch('/pedidos', {
      method:'POST',
      headers:{'Content-Type':'application/json'},
      body: JSON.stringify({ items })
    });

    console.log('Response status:', r.status);

    if(r.status===401){
      mostrarMensaje('Debes iniciar sesión para realizar una compra', 'error');
      setTimeout(() => location.href='/login', 1500);
      return;
    }

    if(r.status===403){
      mostrarMensaje('ERROR: Acceso denegado. Por favor, cierra sesión y vuelve a iniciar sesión.', 'error');
      console.error('Error 403 Forbidden - Problema de permisos o CSRF');
      return;
    }

    if(!r.ok){
      try {
        const errorData = await r.json();
        console.error('Error del servidor:', errorData);
        const mensajeError = errorData.error || 'No se pudo crear el pedido';
        mostrarMensaje('ERROR: ' + mensajeError, 'error');
      } catch (parseError) {
        const errorText = await r.text();
        console.error('Error al crear pedido (texto):', errorText);
        mostrarMensaje('No se pudo crear el pedido. Código de error: ' + r.status, 'error');
      }
      return;
    }

    const resultado = await r.json();
    console.log('Pedido creado exitosamente:', resultado);

    guardar([]);
    const mensaje = typeof t === 'function' ? t('pedidoRealizado') : '¡Pedido creado con éxito!';
    mostrarMensaje(mensaje + ' ID: ' + resultado, 'success');
    setTimeout(() => location.href='/mi-cuenta', 1500);
  } catch (error) {
    console.error('Error inesperado:', error);
    const mensaje = typeof t === 'function' ? t('errorPedido') : 'Error al procesar la compra';
    mostrarMensaje(mensaje + ': ' + error.message, 'error');
  }
}

// Función para mostrar mensajes (toast)
function mostrarMensaje(mensaje, tipo = 'success') {
  const toast = document.createElement('div');
  toast.className = 'toast';
  toast.style.cssText = `
    position: fixed;
    bottom: 2rem;
    right: 2rem;
    background: ${tipo === 'success' ? '#4CAF50' : '#f44336'};
    color: white;
    padding: 1rem 2rem;
    border-radius: 8px;
    box-shadow: 0 4px 12px rgba(0,0,0,0.3);
    z-index: 10000;
    animation: slideIn 0.3s ease-out;
    font-weight: 500;
  `;
  toast.textContent = mensaje;
  document.body.appendChild(toast);
  setTimeout(() => {
    toast.style.animation = 'slideOut 0.3s ease-in';
    setTimeout(() => toast.remove(), 300);
  }, 2500);
}

document.addEventListener('DOMContentLoaded', render);

