package com.brassaria.intranet.dto;

import java.util.List;

public record ResumoResponse(long clientes, long bebidas, long eventos, List<Inscritos> inscricoes) {

    public record Inscritos(String evento, int total) {}
}