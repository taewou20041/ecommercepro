package com.Config;

import com.Entidad.Cliente;
import com.Entidad.Rol;
import com.Entidad.Usuario;
import com.Repositorio.ClienteRepositorio;
import com.Repositorio.RolRepositorio;
import com.Repositorio.UsuarioRepositorio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Al arrancar: crea los roles si faltan y, si se configuraron ADMIN_EMAIL y ADMIN_PASSWORD,
 * crea ese administrador cuando aún no existe. Así una base de datos nueva queda lista para usar.
 */
@Component
public class InicializadorDatos implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(InicializadorDatos.class);

    private final RolRepositorio rolRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final ClienteRepositorio clienteRepositorio;
    private final PasswordEncoder codificador;
    private final String adminEmail;
    private final String adminPassword;

    public InicializadorDatos(RolRepositorio rolRepositorio,
                              UsuarioRepositorio usuarioRepositorio,
                              ClienteRepositorio clienteRepositorio,
                              PasswordEncoder codificador,
                              @Value("${app.admin.email:}") String adminEmail,
                              @Value("${app.admin.password:}") String adminPassword) {
        this.rolRepositorio = rolRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.clienteRepositorio = clienteRepositorio;
        this.codificador = codificador;
        this.adminEmail = adminEmail == null ? "" : adminEmail.trim();
        this.adminPassword = adminPassword == null ? "" : adminPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Rol rolUser = asegurarRol("ROLE_USER");
        Rol rolAdmin = asegurarRol("ROLE_ADMIN");

        if (adminEmail.isEmpty() || adminPassword.isEmpty()) return;
        if (usuarioRepositorio.findByCliente_Email(adminEmail).isPresent()) return;
        if (adminPassword.length() < 8) {
            log.warn("ADMIN_PASSWORD debe tener al menos 8 caracteres; no se creó el administrador.");
            return;
        }

        Cliente cliente = new Cliente();
        cliente.setNombre("Administrador");
        cliente.setEmail(adminEmail);
        cliente = clienteRepositorio.save(cliente);

        Usuario admin = new Usuario();
        admin.setNombreUsuario(nombreUsuarioLibre());
        admin.setContrasena(codificador.encode(adminPassword));
        admin.setHabilitado(true);
        admin.setCliente(cliente);
        admin.getRoles().add(rolAdmin);
        admin.getRoles().add(rolUser);
        usuarioRepositorio.save(admin);
        log.info("Administrador inicial creado: {}", adminEmail);
    }

    private Rol asegurarRol(String nombre) {
        return rolRepositorio.findByNombre(nombre).orElseGet(() -> {
            Rol r = new Rol();
            r.setNombre(nombre);
            return rolRepositorio.save(r);
        });
    }

    private String nombreUsuarioLibre() {
        String base = "admin";
        String candidato = base;
        for (int i = 1; usuarioRepositorio.existsByNombreUsuario(candidato); i++) {
            candidato = base + i;
        }
        return candidato;
    }
}
