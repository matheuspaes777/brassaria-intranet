package com.brassaria.intranet.controller;

import com.brassaria.intranet.dto.BebidaDTO;
import com.brassaria.intranet.service.BebidaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/bebidas")
@RequiredArgsConstructor
public class BebidaController {

    private final BebidaService service;

    @GetMapping
    public List<BebidaDTO> listar(@RequestParam(required = false) String nome) {
        return (nome == null || nome.isBlank()) ? service.listar() : service.pesquisar(nome);
    }

    @GetMapping("/{id}")
    public BebidaDTO buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BebidaDTO criar(@Valid @RequestBody BebidaDTO dto) {
        return service.criar(dto);
    }

    @PutMapping("/{id}")
    public BebidaDTO atualizar(@PathVariable Long id, @Valid @RequestBody BebidaDTO dto) {
        return service.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletar(@PathVariable Long id) {
        service.deletar(id);
    }

    @PostMapping(value = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public BebidaDTO uploadImagem(@PathVariable Long id, @RequestParam("imagem") MultipartFile imagem) {
        return service.uploadImagem(id, imagem);
    }
}
