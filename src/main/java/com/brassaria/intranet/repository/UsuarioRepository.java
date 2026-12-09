package com.brassaria.intranet.repository;

import com.brassaria.intranet.model.Perfil;
import com.brassaria.intranet.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByLogin(String login);
    boolean existsByLogin(String login);
    long countByPerfil(Perfil perfil);
}