package com.cibertec.dawi_t2_carrillo_fernando.models;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "libros")
public class LibroEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(nullable = false, length = 150)
    private String titulo;
    @Column(nullable = false, length = 100)
    private String autor;
    @Column(nullable = false, unique = true, length = 150)
    private String isbn;
    @Column(nullable = false)
    private Integer stock;
}