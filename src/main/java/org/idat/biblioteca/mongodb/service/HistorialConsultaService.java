package org.idat.biblioteca.mongodb.service;

import org.idat.biblioteca.mongodb.document.HistorialConsulta;
import org.idat.biblioteca.mongodb.repository.HistorialConsultaRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class HistorialConsultaService {

    private final HistorialConsultaRepository repository;

    public HistorialConsultaService(HistorialConsultaRepository repository) {
        this.repository = repository;
    }

    public HistorialConsulta registrar(HistorialConsulta historial) {
        // Evita reutilizar un ID recibido y deja que MongoDB genere uno nuevo.
        historial.setId(null);

        if (historial.getFecha() == null) {
            historial.setFecha(LocalDateTime.now());
        }

        return repository.save(historial);
    }

    public List<HistorialConsulta> listarTodos() {
        return repository.findAll();
    }

    public Optional<HistorialConsulta> buscarPorId(String id) {
        return repository.findById(id);
    }

    public List<HistorialConsulta> buscarPorUsuario(String usuario) {
        return repository.findByUsuario(usuario);
    }

    public List<HistorialConsulta> buscarPorAccion(String accion) {
        return repository.findByAccion(accion);
    }

    public boolean eliminar(String id) {
        if (!repository.existsById(id)) {
            return false;
        }

        repository.deleteById(id);
        return true;
    }
}
