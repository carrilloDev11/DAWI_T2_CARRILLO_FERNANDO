package com.cibertec.dawi_t2_carrillo_fernando.models;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LibroDTO {
    private Integer id;
    @NotBlank
    @Size(max = 150)
    private String titulo;
    @NotBlank
    @Size(max = 100)
    private String autor;
    @NotBlank
    @Pattern(regexp = "[0-9]{13}")
    private String isbn;
    @NotNull
    @Min(0)
    private Integer stock;
}