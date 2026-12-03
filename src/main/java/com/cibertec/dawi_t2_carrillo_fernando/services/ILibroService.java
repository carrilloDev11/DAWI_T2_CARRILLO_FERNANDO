package com.cibertec.dawi_t2_carrillo_fernando.services;

import com.cibertec.dawi_t2_carrillo_fernando.models.LibroDTO;
import com.cibertec.dawi_t2_carrillo_fernando.models.ReservaDTO;

import java.util.List;

public interface ILibroService {
    List<LibroDTO> getAllLibros();

    LibroDTO saveLibro(LibroDTO libroDTO);

    LibroDTO getLibro(Integer id);

    LibroDTO updateLibro(Integer id, LibroDTO libroDTO);

    void deleteLibro(Integer id);

    LibroDTO reservarLibro(Integer id, ReservaDTO reservaDTO);
}