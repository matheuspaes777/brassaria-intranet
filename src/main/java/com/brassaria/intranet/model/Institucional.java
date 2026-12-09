package com.brassaria.intranet.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Institucional {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // identificador estável: "missao", "visao" ou "valores"
    @Column(nullable = false, unique = true)
    private String chave;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false, length = 1000)
    private String texto;
}
