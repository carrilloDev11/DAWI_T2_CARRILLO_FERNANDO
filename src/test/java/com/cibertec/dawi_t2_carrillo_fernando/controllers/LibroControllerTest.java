package com.cibertec.dawi_t2_carrillo_fernando.controllers;

import com.cibertec.dawi_t2_carrillo_fernando.models.LibroDTO;
import com.cibertec.dawi_t2_carrillo_fernando.services.ILibroService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.server.ResponseStatusException;
import com.cibertec.dawi_t2_carrillo_fernando.models.ReservaDTO;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(LibroController.class)
class LibroControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ILibroService iLibroService;

    private LibroDTO libroDTO;

    @BeforeEach
    void setUp() {
        libroDTO = LibroDTO.builder()
                .id(1)
                .titulo("Clean Code")
                .autor("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();
    }

    @Test
    void getAllLibros_RetornoDeLibros() throws Exception {
        when(iLibroService.getAllLibros())
                .thenReturn(List.of(libroDTO));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Clean Code"));

        verify(iLibroService, times(1)).getAllLibros();
    }

    @Test
    void saveLibro_RegistroCorrecto() throws Exception {
        when(iLibroService.saveLibro(any(LibroDTO.class)))
                .thenReturn(libroDTO);

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "titulo": "Clean Code",
                                "autor": "Robert C. Martin",
                                "isbn": "9780132350884",
                                "stock": 10
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Clean Code"));

        verify(iLibroService, times(1)).saveLibro(any(LibroDTO.class));
    }

    @Test
    void saveLibro_DatosInvalidos() throws Exception {
        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "titulo": "",
                                "autor": "Robert C. Martin",
                                "isbn": "12345",
                                "stock": -10
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(iLibroService, never()).saveLibro(any(LibroDTO.class));
    }

    @Test
    void saveLibro_IsbnDuplicado() throws Exception {
        when(iLibroService.saveLibro(any(LibroDTO.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT, "El ISBN ya existe"));

        mockMvc.perform(post("/api/libros")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "titulo": "Clean Code",
                                "autor": "Robert C. Martin",
                                "isbn": "9780132350884",
                                "stock": 10
                            }
                            """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("El ISBN ya existe"));
    }

    @Test
    void getLibro_LibroEncontrado() throws Exception {
        when(iLibroService.getLibro(1))
                .thenReturn(libroDTO);

        mockMvc.perform(get("/api/libros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Clean Code"))
                .andExpect(jsonPath("$.stock").value(10));

        verify(iLibroService, times(1)).getLibro(1);
    }

    @Test
    void getLibro_LibroNoEncontrado() throws Exception {
        when(iLibroService.getLibro(999))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró el libro"));

        mockMvc.perform(get("/api/libros/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("No se encontró el libro"))
                .andExpect(jsonPath("$.path").value("/api/libros/999"));

        verify(iLibroService, times(1)).getLibro(999);
    }

    @Test
    void updateLibro_ActualizacionCorrecta() throws Exception {
        libroDTO.setStock(15);

        when(iLibroService.updateLibro(eq(1), any(LibroDTO.class)))
                .thenReturn(libroDTO);

        mockMvc.perform(put("/api/libros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "titulo": "Clean Code",
                                "autor": "Robert C. Martin",
                                "isbn": "9780132350884",
                                "stock": 15
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.stock").value(15));

        verify(iLibroService, times(1))
                .updateLibro(eq(1), any(LibroDTO.class));
    }

    @Test
    void updateLibro_DatosInvalidos() throws Exception {
        mockMvc.perform(put("/api/libros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "titulo": "",
                                "autor": "Robert C. Martin",
                                "isbn": "12345",
                                "stock": -10
                            }
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(iLibroService, never())
                .updateLibro(anyInt(), any(LibroDTO.class));
    }

    @Test
    void updateLibro_LibroNoEncontrado() throws Exception {
        when(iLibroService.updateLibro(eq(999), any(LibroDTO.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró el libro"));

        mockMvc.perform(put("/api/libros/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "titulo": "Clean Code",
                                "autor": "Robert C. Martin",
                                "isbn": "9780132350884",
                                "stock": 15
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateLibro_IsbnDuplicado() throws Exception {
        when(iLibroService.updateLibro(eq(1), any(LibroDTO.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT, "El ISBN ya existe"));

        mockMvc.perform(put("/api/libros/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "titulo": "Clean Code",
                                "autor": "Robert C. Martin",
                                "isbn": "9780135957059",
                                "stock": 15
                            }
                            """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("El ISBN ya existe"));
    }

    @Test
    void deleteLibro_EliminacionCorrecta() throws Exception {
        doNothing().when(iLibroService).deleteLibro(1);

        mockMvc.perform(delete("/api/libros/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(iLibroService, times(1)).deleteLibro(1);
    }

    @Test
    void deleteLibro_LibroNoEncontrado() throws Exception {
        doThrow(new ResponseStatusException(
                HttpStatus.NOT_FOUND, "No se encontró el libro"))
                .when(iLibroService).deleteLibro(999);

        mockMvc.perform(delete("/api/libros/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("No se encontró el libro"));

        verify(iLibroService, times(1)).deleteLibro(999);
    }

    @Test
    void reservarLibro_ReservaCorrecta() throws Exception {
        libroDTO.setStock(7);

        when(iLibroService.reservarLibro(eq(1), any(ReservaDTO.class)))
                .thenReturn(libroDTO);

        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"cantidad": 3}
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.stock").value(7));

        verify(iLibroService, times(1))
                .reservarLibro(eq(1), any(ReservaDTO.class));
    }

    @Test
    void reservarLibro_CantidadInvalida() throws Exception {
        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"cantidad": -5}
                            """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(iLibroService, never())
                .reservarLibro(anyInt(), any(ReservaDTO.class));
    }

    @Test
    void reservarLibro_LibroNoEncontrado() throws Exception {
        when(iLibroService.reservarLibro(eq(999), any(ReservaDTO.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró el libro"));

        mockMvc.perform(post("/api/libros/999/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"cantidad": 3}
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void reservarLibro_StockAgotado() throws Exception {
        when(iLibroService.reservarLibro(eq(1), any(ReservaDTO.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.CONFLICT, "No existe stock disponible"));

        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"cantidad": 1}
                            """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("No existe stock disponible"));
    }

    @Test
    void reservarLibro_StockInsuficiente() throws Exception {
        when(iLibroService.reservarLibro(eq(1), any(ReservaDTO.class)))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.valueOf(422), "Stock insuficiente"));

        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"cantidad": 100}
                            """))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.message").value("Stock insuficiente"));
    }

    @Test
    void getAllLibros_ErrorInterno() throws Exception {
        when(iLibroService.getAllLibros())
                .thenThrow(new RuntimeException("Error inesperado"));

        mockMvc.perform(get("/api/libros"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("Error interno del servidor"))
                .andExpect(jsonPath("$.path").value("/api/libros"));
    }

    @Test
    void reservarLibro_JsonIncorrecto() throws Exception {
        mockMvc.perform(post("/api/libros/1/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cantidad\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("JSON incorrecto"));

        verify(iLibroService, never())
                .reservarLibro(anyInt(), any(ReservaDTO.class));
    }
}