package com.brassaria.intranet.model;

import java.math.BigDecimal;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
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

    // BigDecimal: dinheiro não pode usar double (erro de arredondamento)
    private BigDecimal preco;

    // N:N: um cliente favorita várias bebidas e uma bebida é favorita de vários clientes
    @ManyToMany
    @JoinTable(name = "favorito",
            joinColumns = @JoinColumn(name = "bebida_id"),
            inverseJoinColumns = @JoinColumn(name = "usuario_id"))
    private Set<Usuario> favoritadaPor = new HashSet<>();
}