package com.brassaria.intranet.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

/** O cliente manda só o que quer e quanto. O preço nunca vem da tela: o servidor busca no banco. */
public record PedidoRequest(
        @NotEmpty(message = "O carrinho está vazio") List<@Valid Item> itens,
        @AssertTrue(message = "Confirme que você tem 18 anos ou mais") boolean maiorDeIdade) {

    public record Item(
            @NotNull(message = "Bebida não informada") Long bebidaId,
            @Min(value = 1, message = "Quantidade mínima: 1") @Max(value = 99, message = "Quantidade máxima: 99") int quantidade) {}
}
