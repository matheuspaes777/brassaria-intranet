package com.brassaria.intranet.dto;

import java.util.List;

/** Ids das bebidas favoritas e dos eventos em que o usuário está inscrito. */
public record MinhaContaResponse(List<Long> favoritas, List<Long> eventos) {}