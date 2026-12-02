package com.brassaria.intranet.dto;

import com.brassaria.intranet.model.Evento;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record EventoDTO(
        Long id,
        @NotBlank(message = "Título é obrigatório") String titulo,
        @Size(max = 1000) String descricao,
        @NotNull(message = "Data é obrigatória") LocalDate dataEvento,
        String imagemUrl) {

    public static EventoDTO from(Evento e) {
        return new EventoDTO(e.getId(), e.getTitulo(), e.getDescricao(), e.getDataEvento(), e.getImagemUrl());
    }

    public void aplicar(Evento e) {
        e.setTitulo(titulo);
        e.setDescricao(descricao);
        e.setDataEvento(dataEvento);
    }
}
