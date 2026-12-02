package com.brassaria.intranet.controller;

import com.brassaria.intranet.dto.LoginRequest;
import com.brassaria.intranet.dto.LoginResponse;
import com.brassaria.intranet.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest req) {
        return service.login(req);
    }
}
