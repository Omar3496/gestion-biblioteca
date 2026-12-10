package org.idat.biblioteca.controller;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.idat.biblioteca.model.Libro;
import org.idat.biblioteca.service.LibroService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/libros")
@Tag(name = "Libros", description = "Operaciones del catálogo: registro, consulta, actualización, eliminación y búsquedas JPQL.")
@SecurityRequirement(name = "Bearer Authentication")
public class LibroController {

    private final LibroService libroService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar libro", description = "Registra un nuevo libro en el catálogo. El cuerpo debe contener los datos del libro y su categoría.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Libro registrado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
        @ApiResponse(responseCode = "401", description = "Token JWT ausente o inválido"),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso para registrar libros")
    })
    public Libro nuevoLibro(@RequestBody Libro libro) {
        return libroService.guardarLibro(libro);
    }

    @GetMapping
    @Operation(summary = "Listar libros", description = "Devuelve todos los libros registrados.")
    public List<Libro> listarLibros() {
        return libroService.listarLibros();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar libro por ID", description = "Obtiene los datos de un libro usando su identificador.")
    public Libro buscarLibroPorId(@Parameter(description = "Identificador único del libro.", example = "1") @PathVariable Integer id) {
        return libroService.buscarPorId(id);
    }

    @GetMapping("/isbn/{isbn}")
    @Operation(summary = "Buscar libro por ISBN", description = "Busca un libro mediante su código ISBN.")
    public Libro buscarLibroPorIsbn(@Parameter(description = "Código ISBN del libro.", example = "9780134685991") @PathVariable String isbn) {
        return libroService.buscarPorIsbn(isbn);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar libro", description = "Actualiza los datos de un libro existente.")
    public Libro actualizarLibro(@Parameter(description = "Identificador único del libro.", example = "1") @PathVariable Integer id, @RequestBody Libro libro) {
        return libroService.actualizarLibro(id, libro);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar libro", description = "Elimina un libro del catálogo mediante su ID.")
    public void eliminarLibro(@Parameter(description = "Identificador único del libro.", example = "1") @PathVariable Integer id) {
        libroService.eliminarLibro(id);
    }

    @GetMapping("/buscar/autor-categoria")
    @Operation(summary = "Buscar libros por autor y categoría", description = "Consulta JPQL que combina coincidencia parcial del autor con el identificador de categoría. Requiere exactamente dos parámetros.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resultados de la búsqueda; puede ser una lista vacía"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos o incompletos"),
        @ApiResponse(responseCode = "401", description = "Token JWT ausente o inválido"),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso para consultar libros")
    })
    public List<Libro> buscarPorAutorYCategoria(
            @Parameter(description = "Nombre o fragmento del autor.", example = "Joshua Bloch", required = true) @RequestParam String autor,
            @Parameter(description = "Identificador de la categoría del libro.", example = "1", required = true) @RequestParam Integer idCategoria) {
        return libroService.buscarPorAutorYCategoria(autor, idCategoria);
    }

    @GetMapping("/buscar/titulo-stock")
    @Operation(summary = "Buscar libros por título y stock mínimo", description = "Consulta JPQL que filtra por coincidencia parcial del título y por una cantidad mínima de ejemplares disponibles. Requiere exactamente dos parámetros.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resultados de la búsqueda; puede ser una lista vacía"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos o incompletos"),
        @ApiResponse(responseCode = "401", description = "Token JWT ausente o inválido"),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso para consultar libros")
    })
    public List<Libro> buscarPorTituloYStockMinimo(
            @Parameter(description = "Título o fragmento del título.", example = "Java", required = true) @RequestParam String titulo,
            @Parameter(description = "Cantidad mínima de ejemplares disponibles.", example = "1", required = true) @RequestParam Integer stockMinimo) {
        return libroService.buscarPorTituloYStockMinimo(titulo, stockMinimo);
    }

    @GetMapping("/buscar/categoria-stock")
    @Operation(summary = "Buscar libros por categoría y stock mínimo", description = "Consulta JPQL que filtra por identificador de categoría y cantidad mínima de ejemplares disponibles. Requiere exactamente dos parámetros.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resultados de la búsqueda; puede ser una lista vacía"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos o incompletos"),
        @ApiResponse(responseCode = "401", description = "Token JWT ausente o inválido"),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso para consultar libros")
    })
    public List<Libro> buscarPorCategoriaYStockMinimo(
            @Parameter(description = "Identificador de la categoría del libro.", example = "1", required = true) @RequestParam Integer idCategoria,
            @Parameter(description = "Cantidad mínima de ejemplares disponibles.", example = "1", required = true) @RequestParam Integer stockMinimo) {
        return libroService.buscarPorCategoriaYStockMinimo(idCategoria, stockMinimo);
    }

    @GetMapping("/buscar/titulo-autor")
    @Operation(summary = "Buscar libros por título y autor", description = "Consulta JPQL que filtra por coincidencia parcial del título y del autor. Requiere exactamente dos parámetros.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Resultados de la búsqueda; puede ser una lista vacía"),
        @ApiResponse(responseCode = "400", description = "Parámetros inválidos o incompletos"),
        @ApiResponse(responseCode = "401", description = "Token JWT ausente o inválido"),
        @ApiResponse(responseCode = "403", description = "El rol no tiene permiso para consultar libros")
    })
    public List<Libro> buscarPorTituloYAutor(
            @Parameter(description = "Título o fragmento del título.", example = "Java", required = true) @RequestParam String titulo,
            @Parameter(description = "Nombre o fragmento del autor.", example = "Joshua Bloch", required = true) @RequestParam String autor) {
        return libroService.buscarPorTituloYAutor(titulo, autor);
    }
}
