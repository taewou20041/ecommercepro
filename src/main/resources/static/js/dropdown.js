// dropdown.js - Manejo del menú desplegable de cuenta
// Se usa en todas las páginas con navegación

(function() {
  'use strict';

  function inicializarDropdown() {
    const dropdown = document.querySelector(".dropdown");

    if (!dropdown) {
      console.log('No se encontró dropdown en esta página');
      return;
    }

    const button = dropdown.querySelector(".btn-cuenta");

    if (!button) {
      console.warn('No se encontró el botón de cuenta en el dropdown');
      return;
    }

    console.log('Inicializando dropdown...');

    // Manejador de click en el botón
    button.addEventListener("click", function(e) {
      e.preventDefault();
      e.stopPropagation();

      // Toggle la clase active
      const wasActive = dropdown.classList.contains("active");
      dropdown.classList.toggle("active");

      console.log('Dropdown', wasActive ? 'cerrado' : 'abierto');
    });

    // Cerrar cuando se hace click fuera del dropdown
    document.addEventListener("click", function(e) {
      if (!dropdown.contains(e.target)) {
        if (dropdown.classList.contains("active")) {
          dropdown.classList.remove("active");
          console.log('Dropdown cerrado por click externo');
        }
      }
    });

    // Cerrar con tecla ESC
    document.addEventListener("keydown", function(e) {
      if (e.key === "Escape" && dropdown.classList.contains("active")) {
        dropdown.classList.remove("active");
        console.log('Dropdown cerrado con ESC');
      }
    });

    console.log('Dropdown inicializado correctamente');
  }

  // Auto-inicializar cuando el DOM esté listo
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', inicializarDropdown);
  } else {
    // DOM ya está listo
    inicializarDropdown();
  }

  // Exponer función globalmente por si se necesita reinicializar
  window.reiniciarDropdown = inicializarDropdown;
})();

