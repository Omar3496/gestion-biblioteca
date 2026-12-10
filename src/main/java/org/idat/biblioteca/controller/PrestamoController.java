package org.idat.biblioteca.controller;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.idat.biblioteca.dto.PrestamoRequest;
import org.idat.biblioteca.model.EstadoPrestamo;
import org.idat.biblioteca.model.Prestamo;
import org.idat.biblioteca.service.PrestamoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
@Tag(name = "Préstamos", description = "Registro, consulta, actualización, devolución y búsqueda de préstamos.")
@SecurityRequirement(name = "Bearer Authentication")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar préstamo", description = "Registra un préstamo y descuenta un ejemplar disponible del libro dentro de una transacción. Si ocurre un error durante la operación, la transacción debe revertirse.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Préstamo registrado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos de solicitud inválidos"),
        @ApiResponse(responseCode = "401", description = "Token JWT ausente o inválido"),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso para registrar préstamos"),
        @ApiResponse(responseCode = "409", description = "No hay ejemplares disponibles o existe un conflicto de negocio")
    })
    public Prestamo crear(@Valid @RequestBody PrestamoRequest datos) {
        return prestamoService.crear(datos);
    }

    @GetMapping
    @Operation(summary = "Listar préstamos", description = "Devuelve todos los préstamos registrados.")
    public List<Prestamo> listar() {
        return prestamoService.listar();
    }

    @GetMapping("/pendientes")
    @Operation(summary = "Listar préstamos pendientes", description = "Devuelve los préstamos cuyo estado es PENDIENTE.")
    public List<Prestamo> pendientes() {
        return prestamoService.listarPendientes();
    }

    @GetMapping("/lector/{idLector}")
    @Operation(summary = "Listar préstamos por lector", description = "Devuelve el historial de préstamos de un lector.")
    public List<Prestamo> porLector(@Parameter(description = "Identificador único del préstamo.", example = "1", required = true) @PathVariable Integer idLector) {
        return prestamoService.listarPorLector(idLector);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar préstamo por ID", description = "Obtiene un préstamo por su identificador.")
    public Prestamo buscar(@Parameter(description = "Identificador único del préstamo.", example = "1") @PathVariable Integer id) {
        return prestamoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar préstamo", description = "Actualiza los datos de un préstamo que todavía no ha sido devuelto.")
    public Prestamo actualizar(@Parameter(description = "Identificador único del préstamo.", example = "1") @PathVariable Integer id, @Valid @RequestBody PrestamoRequest datos) {
        return prestamoService.actualizar(id, datos);
    }

    @PatchMapping("/{id}/devolver")
    @Operation(summary = "Registrar devolución", description = "Marca el préstamo como DEVUELTO y registra la fecha real de devolución.")
    public Prestamo devolver(@Parameter(description = "Identificador único del préstamo.", example = "1") @PathVariable Integer id) {
        return prestamoService.devolver(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar préstamo", description = "Elimina un préstamo por su identificador.")
    public void eliminar(@Parameter(description = "Identificador único del préstamo.", example = "1") @PathVariable Integer id) {
        prestamoService.eliminar(id);
    }

    @GetMapping("/buscar/entre-fechas")
    @Operation(summary = "Buscar préstamos entre fechas (JPQL BETWEEN)", description = "Consulta JPQL que devuelve los préstamos cuya fecha de registro está dentro del intervalo indicado, incluyendo los límites. Recibe fechaInicio y fechaFin.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resultados encontrados; puede ser una lista vacía"),
        @ApiResponse(responseCode = "400", description = "Fechas ausentes o con formato inválido"),
        @ApiResponse(responseCode = "401", description = "Token JWT ausente o inválido"),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso para consultar préstamos")
    })
    public List<Prestamo> buscarEntreFechas(
            @Parameter(description = "Fecha inicial del intervalo, formato yyyy-MM-dd.", example = "2026-01-01", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @Parameter(description = "Fecha final del intervalo, formato yyyy-MM-dd.", example = "2026-12-31", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin) {
        return prestamoService.buscarEntreFechas(fechaInicio, fechaFin);
    }

    @GetMapping("/buscar/lector-estado")
    @Operation(summary = "Buscar préstamos por lector y estado (JPQL)", description = "Consulta JPQL que filtra los préstamos por el identificador del lector y el estado actual. Requiere exactamente dos parámetros.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resultados encontrados; puede ser una lista vacía"),
        @ApiResponse(responseCode = "400", description = "Identificador o estado inválido"),
        @ApiResponse(responseCode = "401", description = "Token JWT ausente o inválido"),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso para consultar préstamos")
    })
    public List<Prestamo> buscarPorLectorYEstado(
            @Parameter(description = "Identificador del lector.", example = "1", required = true) @RequestParam Integer idLector,
            @Parameter(description = "Estado del préstamo.", example = "PENDIENTE", required = true) @RequestParam EstadoPrestamo estado) {
        return prestamoService.buscarPorLectorYEstado(idLector, estado);
    }
}
