package com.Repositorio;

import com.Entidad.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByNombreUsuario(String nombreUsuario);
    boolean existsByNombreUsuario(String nombreUsuario);
    // Permitir login por correo
    Optional<Usuario> findByCliente_Email(String email);
    List<Usuario> findByCliente_IdCliente(Long idCliente);
}
