// Script de diagnóstico para verificar el estado del usuario
// Abrir la consola del navegador (F12) y ejecutar: verificarEstadoUsuario()

async function verificarEstadoUsuario() {
    try {
        const response = await fetch('/pedidos/diagnostico');
        const data = await response.json();

        console.log('=== DIAGNÓSTICO DEL USUARIO ===');
        console.log('Usuario ID:', data.usuarioId);
        console.log('Nombre de Usuario:', data.nombreUsuario);
        console.log('Habilitado:', data.habilitado);
        console.log('Tiene Cliente:', data.tieneCliente);

        if (data.tieneCliente) {
            console.log('Cliente ID:', data.clienteId);
            console.log('Cliente Nombre:', data.clienteNombre);
            console.log('Cliente Email:', data.clienteEmail);
            console.log('El usuario tiene un cliente asociado correctamente');
        } else {
            console.log('PROBLEMA: El usuario NO tiene cliente asociado');
            console.log('Mensaje:', data.mensaje);
            console.log('\nSOLUCIÓN:');
            console.log('1. Ejecutar el script fix_usuarios_sin_cliente.sql en la base de datos');
            console.log('2. O crear un nuevo usuario desde el formulario de registro');
        }

        return data;
    } catch (error) {
        console.error('Error al verificar estado:', error);
        return null;
    }
}

// Ejecutar automáticamente al cargar este script
console.log('Script de diagnóstico cargado.');
console.log('Ejecuta: verificarEstadoUsuario()');

