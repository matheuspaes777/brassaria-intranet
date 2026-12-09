package com.brassaria.intranet.dto;

import com.brassaria.intranet.model.Institucional;

public record InstitucionalDTO(String chave, String titulo, String texto) {

    public static InstitucionalDTO from(Institucional i) {
        return new InstitucionalDTO(i.getChave(), i.getTitulo(), i.getTexto());
    }
}
