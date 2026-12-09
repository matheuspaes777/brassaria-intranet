package com.brassaria.intranet.repository;

import com.brassaria.intranet.model.Evento;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {
    List<Evento> findTop3ByOrderByDataCadastroDesc();
    List<Evento> findAllByOrderByDataEventoDesc();
    List<Evento> findByTituloContainingIgnoreCaseOrderByDataEventoDesc(String titulo);
    List<Evento> findByParticipantesId(Long usuarioId);

    // traz os participantes na mesma consulta (evita o problema N+1)
    @EntityGraph(attributePaths = "participantes")
    List<Evento> findComParticipantesByOrderByDataEventoDesc();
}