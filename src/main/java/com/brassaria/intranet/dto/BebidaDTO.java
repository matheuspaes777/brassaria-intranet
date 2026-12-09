package com.brassaria.intranet.dto;

import jakarta.validation.constraints.Digits;
import java.math.BigDecimal;
import com.brassaria.intranet.model.Bebida;
import jakarta.validation.constraints.*;

public record BebidaDTO(
        Long id,
        @NotBlank(message = "Nome é obrigatório") String nome,
        String tipo,
        @PositiveOrZero @Max(100) Double teorAlcoolico,
        @Size(max = 1000) String descricao,
        String imagemUrl,
        @PositiveOrZero(message = "Preço não pode ser negativo") @Digits(integer = 6, fraction = 2) BigDecimal preco) {

    public static BebidaDTO from(Bebida b) {
        return new BebidaDTO(b.getId(), b.getNome(), b.getTipo(), b.getTeorAlcoolico(), b.getDescricao(), b.getImagemUrl(), b.getPreco());
    }

    // imagemUrl não é aplicada: só muda pelo endpoint de upload
    public void aplicar(Bebida b) {
        b.setNome(nome);
        b.setTipo(tipo);
        b.setTeorAlcoolico(teorAlcoolico);
        b.setDescricao(descricao);
        b.setPreco(preco);
    }
}
