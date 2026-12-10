package org.idat.biblioteca.mongodb.controller;

import jakarta.validation.Valid;
import org.idat.biblioteca.mongodb.document.HistorialConsulta;
import org.idat.biblioteca.mongodb.dto.request.HistorialConsultaRequest;
import org.idat.biblioteca.mongodb.dto.response.HistorialConsultaResponse;
import org.idat.biblioteca.mongodb.mapper.HistorialConsultaMapper;
import org.idat.biblioteca.mongodb.service.HistorialConsultaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mongodb/historial")
public class HistorialConsultaController {

    private final HistorialConsultaService service;

    public HistorialConsultaController(HistorialConsultaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<HistorialConsultaResponse> registrar(
            @Valid @RequestBody HistorialConsultaRequest request) {

        HistorialConsulta documento = HistorialConsultaMapper.toDocument(request);
        HistorialConsulta registrado = service.registrar(documento);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(HistorialConsultaMapper.toResponse(registrado));
    }

    @GetMapping
    public ResponseEntity<List<HistorialConsultaResponse>> listarTodos() {
        List<HistorialConsultaResponse> respuesta = service.listarTodos()
                .stream()
                .map(HistorialConsultaMapper::toResponse)
                .toList();

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/{id}")
    public ResponseEntity<HistorialConsultaResponse> buscarPorId(
            @PathVariable String id) {
        return service.buscarPorId(id)
                .map(HistorialConsultaMapper::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/usuario/{usuario}")
    public ResponseEntity<List<HistorialConsultaResponse>> buscarPorUsuario(
            @PathVariable String usuario) {
        List<HistorialConsultaResponse> respuesta = service.buscarPorUsuario(usuario)
                .stream()
                .map(HistorialConsultaMapper::toResponse)
                .toList();

        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/accion/{accion}")
    public ResponseEntity<List<HistorialConsultaResponse>> buscarPorAccion(
            @PathVariable String accion) {
        List<HistorialConsultaResponse> respuesta = service.buscarPorAccion(accion)
                .stream()
                .map(HistorialConsultaMapper::toResponse)
                .toList();

        return ResponseEntity.ok(respuesta);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable String id) {
        if (!service.eliminar(id)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
}
