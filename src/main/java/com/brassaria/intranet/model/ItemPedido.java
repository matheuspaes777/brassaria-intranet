package com.brassaria.intranet.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Getter
@NoArgsConstructor
public class ItemPedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Pedido pedido;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Bebida bebida;

    private int quantidade;

    // preço do momento da compra: se a bebida mudar de preço, o pedido antigo não muda
    @Column(nullable = false)
    private BigDecimal precoUnitario;

    ItemPedido(Pedido pedido, Bebida bebida, int quantidade) {
        this.pedido = pedido;
        this.bebida = bebida;
        this.quantidade = quantidade;
        this.precoUnitario = bebida.getPreco();
    }
}
