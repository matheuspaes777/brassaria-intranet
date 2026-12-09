package com.brassaria.intranet.controller;

import com.brassaria.intranet.config.SomenteAdmin;
import com.brassaria.intranet.dto.ResumoResponse;
import com.brassaria.intranet.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@SomenteAdmin
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService service;

    @GetMapping("/resumo")
    public ResumoResponse resumo() {
        return service.resumo();
    }
}