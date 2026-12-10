package org.idat.biblioteca.mongodb.repository;

import org.idat.biblioteca.mongodb.document.HistorialConsulta;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface HistorialConsultaRepository
        extends MongoRepository<HistorialConsulta, String> {

    List<HistorialConsulta> findByUsuario(String usuario);

    List<HistorialConsulta> findByAccion(String accion);
}
