package com.brassaria.intranet.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Evento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(length = 1000)
    private String descricao;

    @Column(nullable = false)
    private LocalDate dataEvento;

    private String imagemUrl;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    // N:N: inscrições dos clientes nos eventos (tabela de junção "inscricao")
    @ManyToMany
    @JoinTable(name = "inscricao",
            joinColumns = @JoinColumn(name = "evento_id"),
            inverseJoinColumns = @JoinColumn(name = "usuario_id"))
    private Set<Usuario> participantes = new HashSet<>();

    @PrePersist
    void aoCadastrar() {
        dataCadastro = LocalDateTime.now();
    }
}