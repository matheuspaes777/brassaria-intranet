package com.brassaria.intranet.controller;

import com.brassaria.intranet.dto.InstitucionalDTO;
import com.brassaria.intranet.service.InstitucionalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/institucional")
@RequiredArgsConstructor
public class InstitucionalController {

    private final InstitucionalService service;

    @GetMapping
    public List<InstitucionalDTO> listar() {
        return service.listar();
    }
}
