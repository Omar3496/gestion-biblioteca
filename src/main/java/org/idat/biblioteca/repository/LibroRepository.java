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

    // QUERY 1: autor y categoría (2 parámetros)
    @Query("SELECT l FROM Libro l WHERE LOWER(l.autor) LIKE LOWER(CONCAT('%', :autor, '%')) AND l.idCategoria = :idCategoria")
    List<Libro> buscarPorAutorYCategoria(@Param("autor") String autor,
                                         @Param("idCategoria") Integer idCategoria);

    // QUERY 2: título y stock mínimo (2 parámetros)
    @Query("SELECT l FROM Libro l WHERE LOWER(l.titulo) LIKE LOWER(CONCAT('%', :titulo, '%')) AND l.stock >= :stockMinimo")
    List<Libro> buscarPorTituloYStockMinimo(@Param("titulo") String titulo,
                                            @Param("stockMinimo") Integer stockMinimo);

    // QUERY 3: categoría y stock mínimo (2 parámetros)
    @Query("SELECT l FROM Libro l WHERE l.idCategoria = :idCategoria AND l.stock >= :stockMinimo ORDER BY l.titulo ASC")
    List<Libro> buscarPorCategoriaYStockMinimo(@Param("idCategoria") Integer idCategoria,
                                               @Param("stockMinimo") Integer stockMinimo);

    // QUERY 4: título y autor (2 parámetros)
    @Query("SELECT l FROM Libro l WHERE LOWER(l.titulo) LIKE LOWER(CONCAT('%', :titulo, '%')) AND LOWER(l.autor) LIKE LOWER(CONCAT('%', :autor, '%'))")
    List<Libro> buscarPorTituloYAutor(@Param("titulo") String titulo,
                                      @Param("autor") String autor);
}
