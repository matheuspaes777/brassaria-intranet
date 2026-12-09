package com.brassaria.intranet.repository;

import com.brassaria.intranet.model.Bebida;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BebidaRepository extends JpaRepository<Bebida, Long> {
    List<Bebida> findAllByOrderByNomeAsc();

    List<Bebida> findByNomeContainingIgnoreCase(String nome);
    List<Bebida> findByFavoritadaPorId(Long usuarioId);
}