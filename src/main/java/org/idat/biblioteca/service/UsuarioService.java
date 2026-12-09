package org.idat.biblioteca.service;

import org.idat.biblioteca.model.Rol;
import org.idat.biblioteca.model.Usuario;
import org.idat.biblioteca.repository.RolRepository;
import org.idat.biblioteca.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario obtener(Integer id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Usuario no encontrado"));
    }

    public Usuario crear(Usuario usuario) {
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "El email ya está registrado");
        }

        if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "La contraseña es obligatoria");
        }

        usuario.setIdUsuario(null);
        usuario.setRol(buscarRol(usuario));
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        return usuarioRepository.save(usuario);
    }

    public Usuario actualizar(Integer id, Usuario datos) {
        Usuario usuario = obtener(id);

        if (!usuario.getEmail().equals(datos.getEmail())
                && usuarioRepository.existsByEmail(datos.getEmail())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "El email ya está registrado");
        }

        usuario.setNombre(datos.getNombre());
        usuario.setApellido(datos.getApellido());
        usuario.setEmail(datos.getEmail());
        usuario.setRol(buscarRol(datos));

        if (datos.getPassword() != null && !datos.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(datos.getPassword()));
        }

        return usuarioRepository.save(usuario);
    }

    public void eliminar(Integer id) {
        usuarioRepository.delete(obtener(id));
    }

    private Rol buscarRol(Usuario usuario) {
        if (usuario.getRol() == null || usuario.getRol().getIdRol() == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Debe indicar el rol");
        }

        return rolRepository.findById(usuario.getRol().getIdRol())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Rol no existe"));
    }
}
