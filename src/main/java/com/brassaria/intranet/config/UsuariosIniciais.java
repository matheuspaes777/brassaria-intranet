package com.brassaria.intranet.config;

import com.brassaria.intranet.model.Perfil;
import com.brassaria.intranet.model.Usuario;
import com.brassaria.intranet.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Cria as contas de demonstração na primeira execução (feito em Java para gravar o hash da senha). */
@Slf4j
@Component
@RequiredArgsConstructor
public class UsuariosIniciais implements CommandLineRunner {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    /** Vem de segredo.properties ou da variável APP_ADMIN_SENHA: nunca fica no código. */
    @Value("${app.admin-senha:}")
    private String senhaAdmin;

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        if (senhaAdmin.isBlank()) {
            senhaAdmin = UUID.randomUUID().toString().substring(0, 13);
            log.warn("Senha do admin não configurada. Senha gerada para esta execução: {}", senhaAdmin);
        }
        repo.save(new Usuario("Administrador", "admin", encoder.encode(senhaAdmin), Perfil.ADMIN));
        repo.save(new Usuario("Cliente Demo", "cliente", encoder.encode("cliente123"), Perfil.CLIENTE));
    }
}