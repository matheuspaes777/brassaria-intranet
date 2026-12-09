package com.brassaria.intranet.dto;

import com.brassaria.intranet.model.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PedidoResponse(Long id, LocalDateTime criadoEm, String cliente, BigDecimal total, List<Linha> itens) {

    public record Linha(String bebida, int quantidade, BigDecimal precoUnitario) {}

    public static PedidoResponse from(Pedido p) {
        return new PedidoResponse(p.getId(), p.getCriadoEm(), p.getUsuario().getNome(), p.getTotal(),
                p.getItens().stream()
                        .map(i -> new Linha(i.getBebida().getNome(), i.getQuantidade(), i.getPrecoUnitario()))
                        .toList());
    }
}
