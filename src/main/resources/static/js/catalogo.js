// Carrito en localStorage
const KEY = 'carrito';
const leer = () => { try { return JSON.parse(localStorage.getItem(KEY)) || []; } catch { return []; } };
const guardar = xs => localStorage.setItem(KEY, JSON.stringify(xs));

function agregarAlCarrito(item) {
  const xs = leer();
  const i = xs.findIndex(x => x.id === item.id);
  if (i >= 0) {
    if (item.stock && xs[i].cantidad + item.cantidad > item.stock) {
      toast('Solo hay ' + item.stock + ' unidades disponibles');
      return;
    }
    xs[i].cantidad += item.cantidad;
    xs[i].stock = item.stock;
  } else {
    xs.push(item);
  }
  guardar(xs);
  const mensaje = typeof t === 'function' ? t('agregadoAlCarrito') : 'Agregado al carrito';
  toast(mensaje);
}

const formato = soles;

function toast(msg) {
  const div = document.createElement('div');
  div.className = 'toast';
  div.textContent = msg;
  document.body.appendChild(div);
  setTimeout(() => div.remove(), 2200);
}

// Variables globales para filtros
let todosLosProductos = [];
let categoriaActual = '';
let busquedaActual = '';

// Carga productos desde backend
async function cargarProductos() {
  const r = await fetch('/productos');
  todosLosProductos = await r.json();
  llenarCategorias();
  aplicarFiltros();

  // Buscador
  document.getElementById('buscador').addEventListener('input', e => {
    busquedaActual = e.target.value.toLowerCase();
    aplicarFiltros();
  });

  // Filtro por categoría
  document.getElementById('filtro').addEventListener('change', e => {
    categoriaActual = e.target.value;
    aplicarFiltros();
  });
}

// Las categorías del filtro salen de los productos que existen
function llenarCategorias() {
  const select = document.getElementById('filtro');
  const categorias = [...new Set(todosLosProductos.map(p => p.categoria || 'Otros'))].sort();
  select.innerHTML = '<option value="">Todas las categorías</option>' +
    categorias.map(c => `<option value="${esc(c)}">${esc(c)}</option>`).join('');
}

// Agrega al carrito a partir del id (evita armar el objeto dentro del HTML)
function agregarProducto(id) {
  const p = todosLosProductos.find(x => x.idProducto === id);
  if (!p) return;
  agregarAlCarrito({ id: p.idProducto, nombre: p.nombre, precio: parseFloat(p.precio || 0), cantidad: 1,
                     imagenUrl: p.imagenUrl || '', stock: p.stock || 0 });
}

// Aplicar ambos filtros (búsqueda y categoría)
function aplicarFiltros() {
  let productosFiltrados = todosLosProductos;

  // Aplicar filtro de categoría
  if (categoriaActual) {
    productosFiltrados = productosFiltrados.filter(p => (p.categoria || 'Otros') === categoriaActual);
  }

  // Aplicar filtro de búsqueda
  if (busquedaActual) {
    productosFiltrados = productosFiltrados.filter(p =>
      p.nombre.toLowerCase().includes(busquedaActual) ||
      (p.descripcion && p.descripcion.toLowerCase().includes(busquedaActual))
    );
  }

  pintar(productosFiltrados);
}

// Render de tarjetas
function pintar(lista) {
  const grid = document.getElementById('grid');

  if (!lista || lista.length === 0) {
    grid.innerHTML = '<div class="card" style="padding:2rem; text-align:center; grid-column: 1/-1;">No hay productos disponibles</div>';
    return;
  }

  grid.innerHTML = lista.map(p => {
    const stock = p.stock || 0;
    const imagenUrl = esc(p.imagenUrl || '/img/productos/generico.svg');
    const descripcion = esc(p.descripcion || `Producto de calidad: ${p.nombre}`);
    const categoria = esc(p.categoria || 'General');
    const nombre = esc(p.nombre);
    const precio = parseFloat(p.precio || 0);

    return `
    <article class="card">
      <div class="card-media">
        <img src="${imagenUrl}" alt="${nombre}" onerror="this.onerror=null; this.src='/img/productos/generico.svg'">
      </div>
      <div class="card-body">
        <div style="font-size:0.85rem; color:#888; margin-bottom:0.5rem;">${categoria}</div>
        <div class="card-title">${nombre}</div>
        <div class="card-desc">${descripcion}</div>
        <div class="card-row">
          <div class="price">${formato(precio)}</div>
          <span class="badge" style="${stock > 0 ? 'background:#d4edda; color:#155724;' : 'background:#f8d7da; color:#721c24;'}">
            Stock: ${stock}
          </span>
        </div>
        ${stock > 0 ? `
          <button class="btn btn-primary" onclick="agregarProducto(${Number(p.idProducto)})" data-i18n="agregarAlCarrito">
            🛒 Agregar al Carrito
          </button>
        ` : `
          <button class="btn" disabled style="background:#ccc; cursor:not-allowed;" data-i18n="sinStock">
            Sin Stock
          </button>
        `}
      </div>
    </article>
  `;
  }).join('');
}

// Inicio
cargarProductos().catch(() => {
  document.getElementById('grid').innerHTML =
    '<div class="card" style="padding:16px">No se pudieron cargar los productos.</div>';
});


