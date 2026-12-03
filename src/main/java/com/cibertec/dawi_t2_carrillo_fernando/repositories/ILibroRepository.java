package com.cibertec.dawi_t2_carrillo_fernando.repositories;

import com.cibertec.dawi_t2_carrillo_fernando.models.LibroEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ILibroRepository extends JpaRepository<LibroEntity, Integer> {
    boolean existsByIsbn(String isbn);
    boolean existsByIsbnAndIdNot(String isbn, Integer id);
}