package com.brassaria.intranet.controller;

import com.brassaria.intranet.dto.PesquisaResponse;
import com.brassaria.intranet.service.BebidaService;
import com.brassaria.intranet.service.EventoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pesquisa")
@RequiredArgsConstructor
public class PesquisaController {

    private final BebidaService bebidas;
    private final EventoService eventos;

    @GetMapping
    public PesquisaResponse pesquisar(@RequestParam(defaultValue = "") String q) {
        return new PesquisaResponse(bebidas.pesquisar(q), eventos.pesquisar(q));
    }
}
