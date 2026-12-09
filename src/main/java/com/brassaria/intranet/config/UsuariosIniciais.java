package com.brassaria.intranet.config;

import com.brassaria.intranet.model.Perfil;
import com.brassaria.intranet.model.Usuario;
import com.brassaria.intranet.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Cria as contas de demonstração na primeira execução (feito em Java para gravar o hash da senha). */
@Component
@RequiredArgsConstructor
public class UsuariosIniciais implements CommandLineRunner {

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (repo.count() > 0) return;
        repo.save(new Usuario("Administrador", "admin", encoder.encode("admin123"), Perfil.ADMIN));
        repo.save(new Usuario("Cliente Demo", "cliente", encoder.encode("cliente123"), Perfil.CLIENTE));
    }
}