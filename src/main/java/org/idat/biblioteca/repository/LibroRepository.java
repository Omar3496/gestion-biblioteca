package org.idat.biblioteca.repository;

import org.idat.biblioteca.model.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LibroRepository extends JpaRepository<Libro, Integer> {

    // Métodos derivados de Spring Data JPA
    List<Libro> findByTituloContaining(String titulo);

    Optional<Libro> findByIsbn(String isbn);

    List<Libro> findByIdCategoria(Integer idCategoria);

    List<Libro> findByStockGreaterThan(int stock);

    // CONSULTA PERSONALIZADA 1: Buscar libros por autor
    @Query("SELECT l FROM Libro l WHERE LOWER(l.autor) LIKE LOWER(CONCAT('%', :autor, '%'))")
    List<Libro> buscarPorAutor(@Param("autor") String autor);

    // CONSULTA PERSONALIZADA 2: Buscar libros disponibles por categoría
    @Query("SELECT l FROM Libro l WHERE l.idCategoria = :idCategoria AND l.stock > 0 ORDER BY l.titulo ASC")
    List<Libro> buscarDisponiblesPorCategoria(@Param("idCategoria") Integer idCategoria);
}