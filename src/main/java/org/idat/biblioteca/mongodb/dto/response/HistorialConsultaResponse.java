package org.idat.biblioteca.mongodb.dto.response;

import java.time.LocalDateTime;

/**
 * Datos que la API devuelve al consultar un registro del historial.
 */
public class HistorialConsultaResponse {

    private String id;
    private String usuario;
    private String accion;
    private String detalle;
    private LocalDateTime fecha;

    public HistorialConsultaResponse() {
    }

    public HistorialConsultaResponse(
            String id,
            String usuario,
            String accion,
            String detalle,
            LocalDateTime fecha) {
        this.id = id;
        this.usuario = usuario;
        this.accion = accion;
        this.detalle = detalle;
        this.fecha = fecha;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getAccion() {
        return accion;
    }

    public void setAccion(String accion) {
        this.accion = accion;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
