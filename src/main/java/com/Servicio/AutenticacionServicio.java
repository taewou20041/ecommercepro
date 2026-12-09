package com.Servicio;
import com.Entidad.Cliente;
import com.Entidad.Rol;
import com.Entidad.Usuario;
import com.Repositorio.ClienteRepositorio;
import com.Repositorio.RolRepositorio;
import com.Repositorio.UsuarioRepositorio;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticacionServicio {

    private final UsuarioRepositorio usuarioRepositorio;
    private final RolRepositorio rolRepositorio;
    private final PasswordEncoder codificadorContrasena;
    private final ClienteRepositorio clienteRepositorio;

    public AutenticacionServicio(UsuarioRepositorio usuarioRepositorio,
                                 RolRepositorio rolRepositorio,
                                 PasswordEncoder codificadorContrasena,
                                 ClienteRepositorio clienteRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.rolRepositorio = rolRepositorio;
        this.codificadorContrasena = codificadorContrasena;
        this.clienteRepositorio = clienteRepositorio;
    }

    @Transactional
    public Usuario registrarUsuarioBasico(String nombreUsuario, String contrasenaPlano,
                                          String nombre, String email, String telefono) {
        // Validaciones de entrada
        if (nombreUsuario == null || nombreUsuario.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio");
        }
        if (nombreUsuario.length() < 4) {
            throw new IllegalArgumentException("El nombre de usuario debe tener al menos 4 caracteres");
        }
        if (!nombreUsuario.matches("^[a-zA-Z0-9_-]+$")) {
            throw new IllegalArgumentException("El nombre de usuario solo puede contener letras, números, guiones y guiones bajos");
        }

        if (usuarioRepositorio.existsByNombreUsuario(nombreUsuario)) {
            throw new IllegalArgumentException("El nombre de usuario ya existe");
        }

        // Validación de contraseña
        if (contrasenaPlano == null || contrasenaPlano.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña es obligatoria");
        }
        if (contrasenaPlano.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres");
        }
        if (contrasenaPlano.length() > 100) {
            throw new IllegalArgumentException("La contraseña es demasiado larga");
        }

        // Validación de email
        if (email != null && !email.trim().isEmpty()) {
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                throw new IllegalArgumentException("El formato del email no es válido");
            }
            // Verificar si el email ya existe
            if (clienteRepositorio.existsByEmailIgnoreCase(email.trim())) {
                throw new IllegalArgumentException("El email ya está registrado");
            }
        }

        // 1) Crear Cliente y guardar en tabla clientes
        Cliente cli = new Cliente();
        cli.setNombre(nombre != null && !nombre.isBlank() ? nombre : nombreUsuario);
        cli.setEmail(email != null && !email.isBlank() ? email : (nombreUsuario + "@example.com"));
        cli.setTelefono(telefono);
        cli = clienteRepositorio.save(cli);

        // 2) Crear Usuario y asociar cliente
        var usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setContrasena(codificadorContrasena.encode(contrasenaPlano));
        usuario.setHabilitado(true);
        usuario.setCliente(cli);

        var rolUsuario = rolRepositorio.findByNombre("ROLE_USER")
                .orElseGet(() -> {
                    var nuevoRol = new Rol();
                    nuevoRol.setNombre("ROLE_USER");
                    return rolRepositorio.save(nuevoRol);
                });

        usuario.getRoles().add(rolUsuario);
        return usuarioRepositorio.save(usuario);
    }
}