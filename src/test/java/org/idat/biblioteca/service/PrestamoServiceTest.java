package org.idat.biblioteca.service;

import org.idat.biblioteca.dto.PrestamoRequest;
import org.idat.biblioteca.model.EstadoPrestamo;
import org.idat.biblioteca.model.Libro;
import org.idat.biblioteca.model.Prestamo;
import org.idat.biblioteca.repository.LibroRepository;
import org.idat.biblioteca.repository.PrestamoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PrestamoServiceTest {

    private PrestamoRepository repository;
    private LibroRepository libroRepository;
    private PrestamoService servicio;

    @BeforeEach
    void configurar() {
        repository = mock(PrestamoRepository.class);
        libroRepository = mock(LibroRepository.class);
        servicio = new PrestamoService(repository, libroRepository);
    }

    @Test
    void registrarPrestamoYDescontarStock() {
        PrestamoRequest datos = datosValidos();
        Libro libro = libroConStock(3);

        when(repository.existsByIdLectorAndIdLibroAndEstado(
                1, 2, EstadoPrestamo.PENDIENTE)).thenReturn(false);
        when(libroRepository.findById(2)).thenReturn(Optional.of(libro));
        when(repository.saveAndFlush(any(Prestamo.class)))
                .thenAnswer(invocacion -> {
                    Prestamo prestamo = invocacion.getArgument(0);
                    prestamo.setIdPrestamo(10);
                    return prestamo;
                });

        Prestamo resultado = servicio.crear(datos);

        assertEquals(EstadoPrestamo.PENDIENTE, resultado.getEstado());
        assertEquals(2, libro.getStock());
        verify(repository).saveAndFlush(any(Prestamo.class));
        verify(libroRepository).save(libro);
    }

    @Test
    void noRegistraPrestamoCuandoNoHayStock() {
        PrestamoRequest datos = datosValidos();
        Libro libro = libroConStock(0);

        when(repository.existsByIdLectorAndIdLibroAndEstado(
                1, 2, EstadoPrestamo.PENDIENTE)).thenReturn(false);
        when(libroRepository.findById(2)).thenReturn(Optional.of(libro));

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class,
                () -> servicio.crear(datos)
        );

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(repository, never()).saveAndFlush(any(Prestamo.class));
        verify(libroRepository, never()).save(any(Libro.class));
    }

    @Test
    void buscarPrestamo() {
        Prestamo prestamo = new Prestamo();
        prestamo.setIdPrestamo(1);
        when(repository.findById(1)).thenReturn(Optional.of(prestamo));

        Prestamo resultado = servicio.buscarPorId(1);

        assertEquals(1, resultado.getIdPrestamo());
    }

    @Test
    void devolverPrestamo() {
        Prestamo prestamo = new Prestamo();
        prestamo.setIdPrestamo(1);
        prestamo.setFechaPrestamo(LocalDate.now());
        prestamo.setEstado(EstadoPrestamo.PENDIENTE);

        when(repository.findById(1)).thenReturn(Optional.of(prestamo));
        when(repository.save(any(Prestamo.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        Prestamo resultado = servicio.devolver(1);

        assertEquals(EstadoPrestamo.DEVUELTO, resultado.getEstado());
        assertNotNull(resultado.getFechaDevolucionReal());
        verify(repository).save(prestamo);
    }

    private PrestamoRequest datosValidos() {
        return new PrestamoRequest(
                1, 2, 1, LocalDate.now(), LocalDate.now().plusDays(7)
        );
    }

    private Libro libroConStock(int stock) {
        Libro libro = new Libro();
        libro.setId(2);
        libro.setTitulo("Libro de prueba");
        libro.setAutor("Autor de prueba");
        libro.setIsbn("TEST-ISBN-001");
        libro.setIdCategoria(1);
        libro.setStock(stock);
        return libro;
    }
}
