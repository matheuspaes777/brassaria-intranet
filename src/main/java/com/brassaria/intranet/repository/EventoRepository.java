package com.brassaria.intranet.repository;

import com.brassaria.intranet.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {
    List<Evento> findTop3ByOrderByDataCadastroDesc();
    List<Evento> findAllByOrderByDataEventoDesc();
    List<Evento> findByTituloContainingIgnoreCaseOrderByDataEventoDesc(String titulo);
}
