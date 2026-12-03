package com.cibertec.dawi_t2_carrillo_fernando.services;

import com.cibertec.dawi_t2_carrillo_fernando.models.LibroDTO;
import com.cibertec.dawi_t2_carrillo_fernando.models.LibroEntity;
import com.cibertec.dawi_t2_carrillo_fernando.repositories.ILibroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import com.cibertec.dawi_t2_carrillo_fernando.models.ReservaDTO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LibroServiceTest {
    @Mock
    private ILibroRepository iLibroRepository;

    @InjectMocks
    private LibroService libroService;

    private LibroDTO libroDto;
    private LibroEntity libroEntity;

    @BeforeEach
    void setUp() {
        libroDto = LibroDTO.builder()
                .id(1)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();

        libroEntity = LibroEntity.builder()
                .id(1)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();
    }

    @Test
    void getAllLibros_RetornoDeLibros() {
        when(iLibroRepository.findAll())
                .thenReturn(List.of(libroEntity, libroEntity));

        List<LibroDTO> resultado = libroService.getAllLibros();

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals(libroDto.getTitulo(), resultado.getFirst().getTitulo());

        verify(iLibroRepository, times(1)).findAll();
    }

    @Test
    void saveLibro_RegistroCorrecto() {
        when(iLibroRepository.existsByIsbn(libroDto.getIsbn()))
                .thenReturn(false);
        when(iLibroRepository.save(any(LibroEntity.class)))
                .thenReturn(libroEntity);

        LibroDTO resultado = libroService.saveLibro(libroDto);

        assertNotNull(resultado);
        assertEquals(libroDto.getId(), resultado.getId());
        assertEquals(libroDto.getTitulo(), resultado.getTitulo());
        assertEquals(libroDto.getIsbn(), resultado.getIsbn());

        verify(iLibroRepository, times(1)).save(any(LibroEntity.class));
    }

    @Test
    void saveLibro_IsbnDuplicado() {
        when(iLibroRepository.existsByIsbn(libroDto.getIsbn()))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.saveLibro(libroDto));

        assertEquals(409, exception.getStatusCode().value());
        assertEquals("El ISBN ya existe", exception.getReason());

        verify(iLibroRepository, never()).save(any(LibroEntity.class));
    }

    @Test
    void getLibro_LibroEncontrado() {
        when(iLibroRepository.findById(1))
                .thenReturn(Optional.of(libroEntity));

        LibroDTO resultado = libroService.getLibro(1);

        assertNotNull(resultado);
        assertEquals(libroDto.getId(), resultado.getId());
        assertEquals(libroDto.getTitulo(), resultado.getTitulo());

        verify(iLibroRepository, times(1)).findById(1);
    }

    @Test
    void getLibro_LibroNoEncontrado() {
        when(iLibroRepository.findById(999))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.getLibro(999));

        assertEquals(404, exception.getStatusCode().value());
        assertEquals("No se encontró el libro", exception.getReason());

        verify(iLibroRepository, times(1)).findById(999);
    }

    @Test
    void updateLibro_ActualizacionCorrecta() {
        when(iLibroRepository.findById(1))
                .thenReturn(Optional.of(libroEntity));
        when(iLibroRepository.existsByIsbnAndIdNot(libroDto.getIsbn(), 1))
                .thenReturn(false);
        when(iLibroRepository.save(any(LibroEntity.class)))
                .thenReturn(libroEntity);

        libroDto.setTitulo("Clean Code - Segunda edición");
        libroDto.setStock(15);

        LibroDTO resultado = libroService.updateLibro(1, libroDto);

        assertNotNull(resultado);
        assertEquals(1, resultado.getId());
        assertEquals("Clean Code - Segunda edición", resultado.getTitulo());
        assertEquals(15, resultado.getStock());

        verify(iLibroRepository, times(1)).save(any(LibroEntity.class));
    }

    @Test
    void updateLibro_LibroNoEncontrado() {
        when(iLibroRepository.findById(999))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.updateLibro(999, libroDto));

        assertEquals(404, exception.getStatusCode().value());

        verify(iLibroRepository, never()).save(any(LibroEntity.class));
    }

    @Test
    void updateLibro_IsbnDuplicado() {
        when(iLibroRepository.findById(1))
                .thenReturn(Optional.of(libroEntity));
        when(iLibroRepository.existsByIsbnAndIdNot(libroDto.getIsbn(), 1))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.updateLibro(1, libroDto));

        assertEquals(409, exception.getStatusCode().value());
        assertEquals("El ISBN ya existe", exception.getReason());

        verify(iLibroRepository, never()).save(any(LibroEntity.class));
    }

    @Test
    void deleteLibro_EliminacionCorrecta() {
        when(iLibroRepository.findById(1))
                .thenReturn(Optional.of(libroEntity));

        libroService.deleteLibro(1);

        verify(iLibroRepository, times(1)).delete(libroEntity);
    }

    @Test
    void deleteLibro_LibroNoEncontrado() {
        when(iLibroRepository.findById(999))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.deleteLibro(999));

        assertEquals(404, exception.getStatusCode().value());
        assertEquals("No se encontró el libro", exception.getReason());

        verify(iLibroRepository, never()).delete(any(LibroEntity.class));
    }

    @Test
    void reservarLibro_ReservaCorrecta() {
        ReservaDTO reservaDTO = new ReservaDTO(3);

        when(iLibroRepository.findById(1))
                .thenReturn(Optional.of(libroEntity));
        when(iLibroRepository.save(any(LibroEntity.class)))
                .thenReturn(libroEntity);

        LibroDTO resultado = libroService.reservarLibro(1, reservaDTO);

        assertNotNull(resultado);
        assertEquals(7, resultado.getStock());

        verify(iLibroRepository, times(1)).save(libroEntity);
    }

    @Test
    void reservarLibro_CantidadInvalida() {
        ReservaDTO reservaDTO = new ReservaDTO(-5);

        when(iLibroRepository.findById(1))
                .thenReturn(Optional.of(libroEntity));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.reservarLibro(1, reservaDTO));

        assertEquals(400, exception.getStatusCode().value());

        verify(iLibroRepository, never()).save(any(LibroEntity.class));
    }

    @Test
    void reservarLibro_LibroNoEncontrado() {
        ReservaDTO reservaDTO = new ReservaDTO(3);

        when(iLibroRepository.findById(999))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.reservarLibro(999, reservaDTO));

        assertEquals(404, exception.getStatusCode().value());

        verify(iLibroRepository, never()).save(any(LibroEntity.class));
    }

    @Test
    void reservarLibro_StockAgotado() {
        ReservaDTO reservaDTO = new ReservaDTO(1);
        libroEntity.setStock(0);

        when(iLibroRepository.findById(1))
                .thenReturn(Optional.of(libroEntity));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.reservarLibro(1, reservaDTO));

        assertEquals(409, exception.getStatusCode().value());

        verify(iLibroRepository, never()).save(any(LibroEntity.class));
    }

    @Test
    void reservarLibro_StockInsuficiente() {
        ReservaDTO reservaDTO = new ReservaDTO(100);

        when(iLibroRepository.findById(1))
                .thenReturn(Optional.of(libroEntity));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> libroService.reservarLibro(1, reservaDTO));

        assertEquals(422, exception.getStatusCode().value());

        verify(iLibroRepository, never()).save(any(LibroEntity.class));
    }
}