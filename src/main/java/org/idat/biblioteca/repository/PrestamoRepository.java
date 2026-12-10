package org.idat.biblioteca.repository;

import org.idat.biblioteca.model.EstadoPrestamo;
import org.idat.biblioteca.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PrestamoRepository extends JpaRepository<Prestamo, Integer> {

    List<Prestamo> findByEstado(EstadoPrestamo estado);
    List<Prestamo> findByIdLector(Integer idLector);

    boolean existsByIdLectorAndIdLibroAndEstado(
            Integer idLector, Integer idLibro, EstadoPrestamo estado);

    boolean existsByIdLectorAndIdLibroAndEstadoAndIdPrestamoNot(
            Integer idLector, Integer idLibro,
            EstadoPrestamo estado, Integer idPrestamo);

    // QUERY 5: BETWEEN para consultar préstamos en un rango de fechas.
    @Query("SELECT p FROM Prestamo p WHERE p.fechaPrestamo BETWEEN :fechaInicio AND :fechaFin ORDER BY p.fechaPrestamo ASC")
    List<Prestamo> buscarEntreFechas(@Param("fechaInicio") LocalDate fechaInicio,
                                     @Param("fechaFin") LocalDate fechaFin);

    // QUERY 6: lector y estado del préstamo (2 parámetros).
    @Query("SELECT p FROM Prestamo p WHERE p.idLector = :idLector AND p.estado = :estado ORDER BY p.fechaPrestamo DESC")
    List<Prestamo> buscarPorLectorYEstado(@Param("idLector") Integer idLector,
                                          @Param("estado") EstadoPrestamo estado);
}
