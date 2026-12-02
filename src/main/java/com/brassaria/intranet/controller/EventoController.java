package com.brassaria.intranet.controller;

import com.brassaria.intranet.dto.EventoDTO;
import com.brassaria.intranet.service.EventoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/eventos")
@RequiredArgsConstructor
public class EventoController {

    private final EventoService service;

    @GetMapping
    public List<EventoDTO> listar(@RequestParam(required = false) String titulo) {
        return (titulo == null || titulo.isBlank()) ? service.listar() : service.pesquisar(titulo);
    }

    @GetMapping("/ultimos")
    public List<EventoDTO> ultimos() {
        return service.ultimos();
    }

    @GetMapping("/{id}")
    public EventoDTO buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventoDTO criar(@Valid @RequestBody EventoDTO dto) {
        return service.criar(dto);
    }

    @PutMapping("/{id}")
    public EventoDTO atualizar(@PathVariable Long id, @Valid @RequestBody EventoDTO dto) {
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }

    @PostMapping(value = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EventoDTO uploadImagem(@PathVariable Long id, @RequestParam("imagem") MultipartFile imagem) {
        return service.uploadImagem(id, imagem);
    }
}
