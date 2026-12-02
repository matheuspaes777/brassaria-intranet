package com.brassaria.intranet.dto;

import java.util.List;

public record PesquisaResponse(List<BebidaDTO> bebidas, List<EventoDTO> eventos) {}
