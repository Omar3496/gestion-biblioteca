package org.idat.biblioteca.mongodb.mapper;

import org.idat.biblioteca.mongodb.document.HistorialConsulta;
import org.idat.biblioteca.mongodb.dto.request.HistorialConsultaRequest;
import org.idat.biblioteca.mongodb.dto.response.HistorialConsultaResponse;

/**
 * Convierte entre el documento MongoDB y los DTO de la API.
 */
public final class HistorialConsultaMapper {

    private HistorialConsultaMapper() {
    }

    public static HistorialConsulta toDocument(HistorialConsultaRequest request) {
        HistorialConsulta documento = new HistorialConsulta();
        documento.setUsuario(request.getUsuario());
        documento.setAccion(request.getAccion());
        documento.setDetalle(request.getDetalle());
        documento.setFecha(request.getFecha());
        // No asignamos id: MongoDB debe generarlo.
        return documento;
    }

    public static HistorialConsultaResponse toResponse(HistorialConsulta documento) {
        return new HistorialConsultaResponse(
                documento.getId(),
                documento.getUsuario(),
                documento.getAccion(),
                documento.getDetalle(),
                documento.getFecha()
        );
    }
}
