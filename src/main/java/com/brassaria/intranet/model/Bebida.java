package com.brassaria.intranet.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Bebida {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private String tipo;
    private Double teorAlcoolico;

    @Column(length = 1000)
    private String descricao;

    private String imagemUrl;
}
