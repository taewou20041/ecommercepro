package com.Servicio;
import com.Repositorio.UsuarioRepositorio;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepositorio usuarioRepositorio;

    public UsuarioDetailsServiceImpl(UsuarioRepositorio usuarioRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var usuario = usuarioRepositorio.findByCliente_Email(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado por email"));

        var autoridades = usuario.getRoles().stream()
                .map(rol -> new org.springframework.security.core.authority.SimpleGrantedAuthority(rol.getNombre()))
                .toList();

        return new org.springframework.security.core.userdetails.User(
                usuario.getCliente().getEmail(),      // principal visible (email)
                usuario.getContrasena(),
                usuario.isHabilitado(),
                true, true, true,
                autoridades
        );
    }
}