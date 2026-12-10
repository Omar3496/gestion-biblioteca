package org.idat.biblioteca.mongodb.dto.request;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

/**
 * Datos permitidos para registrar una consulta en el historial.
 * El identificador no se recibe: MongoDB lo genera automáticamente.
 */
public class HistorialConsultaRequest {

    @NotBlank(message = "El usuario es obligatorio.")
    private String usuario;

    @NotBlank(message = "La acción es obligatoria.")
    private String accion;

    @NotBlank(message = "El detalle es obligatorio.")
    private String detalle;

    private LocalDateTime fecha;

    public HistorialConsultaRequest() {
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
