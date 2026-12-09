package com.brassaria.intranet.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // N:1: um cliente faz vários pedidos
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Usuario usuario;

    private LocalDateTime criadoEm;

    // 1:N: os itens são salvos junto com o pedido (cascade)
    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL)
    private List<ItemPedido> itens = new ArrayList<>();

    public Pedido(Usuario usuario) {
        this.usuario = usuario;
    }

    @PrePersist
    void aoCriar() {
        criadoEm = LocalDateTime.now();
    }

    public void adicionar(Bebida bebida, int quantidade) {
        itens.add(new ItemPedido(this, bebida, quantidade));
    }

    public BigDecimal getTotal() {
        return itens.stream()
                .map(i -> i.getPrecoUnitario().multiply(BigDecimal.valueOf(i.getQuantidade())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
