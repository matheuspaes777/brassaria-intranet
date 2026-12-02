package com.brassaria.intranet.service;

import com.brassaria.intranet.dto.LoginRequest;
import com.brassaria.intranet.dto.LoginResponse;
import com.brassaria.intranet.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository repo;
    // shortcut: tokens em memória, sem expiração; somem ao reiniciar o servidor
    private final Set<String> tokens = ConcurrentHashMap.newKeySet();

    public LoginResponse login(LoginRequest req) {
        return repo.findByLogin(req.login())
                .filter(u -> u.getSenha().equals(req.senha()))
                .map(u -> {
                    String token = UUID.randomUUID().toString();
                    tokens.add(token);
                    return new LoginResponse(token, u.getLogin());
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login ou senha inválidos"));
    }

    public boolean tokenValido(String token) {
        return token != null && tokens.contains(token);
    }
}
