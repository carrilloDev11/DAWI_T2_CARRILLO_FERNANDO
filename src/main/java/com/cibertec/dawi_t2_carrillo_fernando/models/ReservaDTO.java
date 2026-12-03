package com.cibertec.dawi_t2_carrillo_fernando.models;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReservaDTO {
    @NotNull
    @Min(1)
    private Integer cantidad;
}