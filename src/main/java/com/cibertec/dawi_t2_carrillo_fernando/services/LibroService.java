package com.cibertec.dawi_t2_carrillo_fernando.services;

import com.cibertec.dawi_t2_carrillo_fernando.models.LibroDTO;
import com.cibertec.dawi_t2_carrillo_fernando.models.LibroEntity;
import com.cibertec.dawi_t2_carrillo_fernando.models.ReservaDTO;
import com.cibertec.dawi_t2_carrillo_fernando.repositories.ILibroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroService implements ILibroService {
    private final ILibroRepository iLibroRepository;

    @Override
    public List<LibroDTO> getAllLibros() {
        return iLibroRepository.findAll()
                .stream()
                .map(this::convertirDTO)
                .toList();
    }

    @Override
    public LibroDTO saveLibro(LibroDTO libroDTO) {
        if (iLibroRepository.existsByIsbn(libroDTO.getIsbn())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El ISBN ya existe");
        }

        LibroEntity libro = LibroEntity.builder()
                .titulo(libroDTO.getTitulo())
                .autor(libroDTO.getAutor())
                .isbn(libroDTO.getIsbn())
                .stock(libroDTO.getStock())
                .build();

        return convertirDTO(iLibroRepository.save(libro));
    }

    @Override
    public LibroDTO getLibro(Integer id) {
        return convertirDTO(buscarLibro(id));
    }

    @Override
    public LibroDTO updateLibro(Integer id, LibroDTO libroDTO) {
        LibroEntity libro = buscarLibro(id);

        if (iLibroRepository.existsByIsbnAndIdNot(libroDTO.getIsbn(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El ISBN ya existe");
        }

        libro.setTitulo(libroDTO.getTitulo());
        libro.setAutor(libroDTO.getAutor());
        libro.setIsbn(libroDTO.getIsbn());
        libro.setStock(libroDTO.getStock());

        return convertirDTO(iLibroRepository.save(libro));
    }

    @Override
    public void deleteLibro(Integer id) {
        LibroEntity libro = buscarLibro(id);
        iLibroRepository.delete(libro);
    }

    @Override
    public LibroDTO reservarLibro(Integer id, ReservaDTO reservaDTO) {
        LibroEntity libro = buscarLibro(id);
        Integer cantidad = reservaDTO.getCantidad();

        if (cantidad == null || cantidad <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cantidad inválida");
        }

        if (libro.getStock() == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No existe stock disponible");
        }

        if (cantidad > libro.getStock()) {
            throw new ResponseStatusException(HttpStatus.valueOf(422), "Stock insuficiente");
        }

        libro.setStock(libro.getStock() - cantidad);

        return convertirDTO(iLibroRepository.save(libro));
    }

    private LibroEntity buscarLibro(Integer id) {
        return iLibroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró el libro"));
    }

    private LibroDTO convertirDTO(LibroEntity libro) {
        return LibroDTO.builder()
                .id(libro.getId())
                .titulo(libro.getTitulo())
                .autor(libro.getAutor())
                .isbn(libro.getIsbn())
                .stock(libro.getStock())
                .build();
    }
}