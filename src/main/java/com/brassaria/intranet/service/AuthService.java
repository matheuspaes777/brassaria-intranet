package com.brassaria.intranet.service;

import com.brassaria.intranet.dto.CadastroRequest;
import com.brassaria.intranet.dto.LoginRequest;
import com.brassaria.intranet.dto.LoginResponse;
import com.brassaria.intranet.model.Perfil;
import com.brassaria.intranet.model.Usuario;
import com.brassaria.intranet.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthService {

    public record Sessao(Long usuarioId, Perfil perfil, Instant expiraEm) {}

    private static final Duration VALIDADE = Duration.ofHours(8);

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    // shortcut: sessões em memória (somem ao reiniciar); com várias instâncias, usar JWT ou Redis
    private final Map<String, Sessao> sessoes = new ConcurrentHashMap<>();

    public LoginResponse login(LoginRequest req) {
        Usuario u = repo.findByLogin(req.login().trim().toLowerCase())
                .filter(usuario -> encoder.matches(req.senha(), usuario.getSenha()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Login ou senha inválidos"));
        return abrirSessao(u);
    }

    /** Cadastro público: sempre cria perfil CLIENTE (ninguém se registra como admin). */
    public LoginResponse cadastrar(CadastroRequest req) {
        String login = req.login().toLowerCase();
        if (repo.existsByLogin(login))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Este login já está em uso");
        return abrirSessao(repo.save(
                new Usuario(req.nome().trim(), login, encoder.encode(req.senha()), Perfil.CLIENTE)));
    }

    /** Recebe o header "Authorization: Bearer <token>". */
    public Optional<Sessao> sessao(String authorization) {
        String token = token(authorization);
        Sessao s = token == null ? null : sessoes.get(token);
        if (s != null && s.expiraEm().isBefore(Instant.now())) {
            sessoes.remove(token);
            return Optional.empty();
        }
        return Optional.ofNullable(s);
    }

    public void logout(String authorization) {
        String token = token(authorization);
        if (token != null) sessoes.remove(token);
    }

    private static String token(String authorization) {
        return authorization != null && authorization.startsWith("Bearer ") ? authorization.substring(7) : null;
    }

    private LoginResponse abrirSessao(Usuario u) {
        String token = UUID.randomUUID().toString();
        sessoes.put(token, new Sessao(u.getId(), u.getPerfil(), Instant.now().plus(VALIDADE)));
        return new LoginResponse(token, u.getLogin(), u.getNome(), u.getPerfil());
    }
}