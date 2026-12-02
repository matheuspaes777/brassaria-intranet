package com.brassaria.intranet.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String login;

    // shortcut: senha em texto puro (projeto acadêmico); em produção use BCrypt
    @Column(nullable = false)
    private String senha;
}
