package com.cibertec.dawi_t2_carrillo_fernando.controllers;

import com.cibertec.dawi_t2_carrillo_fernando.models.LibroDTO;
import com.cibertec.dawi_t2_carrillo_fernando.models.ReservaDTO;
import com.cibertec.dawi_t2_carrillo_fernando.services.ILibroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {
    private final ILibroService iLibroService;

    @GetMapping
    public ResponseEntity<List<LibroDTO>> getAllLibros() {
        return ResponseEntity.ok(iLibroService.getAllLibros());
    }

    @PostMapping
    public ResponseEntity<LibroDTO> saveLibro(@Valid @RequestBody LibroDTO libroDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(iLibroService.saveLibro(libroDTO));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LibroDTO> getLibro(@PathVariable Integer id) {
        return ResponseEntity.ok(iLibroService.getLibro(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<LibroDTO> updateLibro(@PathVariable Integer id,
                                                @Valid @RequestBody LibroDTO libroDTO) {
        return ResponseEntity.ok(iLibroService.updateLibro(id, libroDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLibro(@PathVariable Integer id) {
        iLibroService.deleteLibro(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reservas")
    public ResponseEntity<LibroDTO> reservarLibro(@PathVariable Integer id,
                                                  @Valid @RequestBody ReservaDTO reservaDTO) {
        return ResponseEntity.ok(iLibroService.reservarLibro(id, reservaDTO));
    }
}