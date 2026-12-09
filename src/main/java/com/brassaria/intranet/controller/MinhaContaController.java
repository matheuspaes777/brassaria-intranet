package com.brassaria.intranet.controller;

import com.brassaria.intranet.dto.PedidoRequest;
import com.brassaria.intranet.dto.PedidoResponse;
import com.brassaria.intranet.service.PedidoService;
import jakarta.validation.Valid;
import java.util.List;
import com.brassaria.intranet.config.AreaLogada;
import com.brassaria.intranet.dto.MinhaContaResponse;
import com.brassaria.intranet.service.MinhaContaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** O id vem da sessão (definido pelo AuthInterceptor), nunca da URL: ninguém mexe na conta de outro. */
@AreaLogada
@RestController
@RequestMapping("/api/minha-conta")
@RequiredArgsConstructor
public class MinhaContaController {

    private final MinhaContaService service;
    private final PedidoService pedidos;

    @PostMapping("/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse comprar(@RequestAttribute Long usuarioId, @Valid @RequestBody PedidoRequest request) {
        return pedidos.criar(usuarioId, request);
    }

    @GetMapping("/pedidos")
    public List<PedidoResponse> meusPedidos(@RequestAttribute Long usuarioId) {
        return pedidos.doUsuario(usuarioId);
    }

    @GetMapping
    public MinhaContaResponse resumo(@RequestAttribute Long usuarioId) {
        return service.resumo(usuarioId);
    }

    @PutMapping("/favoritas/{bebidaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void favoritar(@RequestAttribute Long usuarioId, @PathVariable Long bebidaId) {
        service.favoritar(usuarioId, bebidaId);
    }

    @DeleteMapping("/favoritas/{bebidaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void desfavoritar(@RequestAttribute Long usuarioId, @PathVariable Long bebidaId) {
        service.desfavoritar(usuarioId, bebidaId);
    }

    @PutMapping("/eventos/{eventoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inscrever(@RequestAttribute Long usuarioId, @PathVariable Long eventoId) {
        service.inscrever(usuarioId, eventoId);
    }

    @DeleteMapping("/eventos/{eventoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(@RequestAttribute Long usuarioId, @PathVariable Long eventoId) {
        service.cancelarInscricao(usuarioId, eventoId);
    }
}