package com.brassaria.intranet.repository;

import com.brassaria.intranet.model.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @EntityGraph(attributePaths = {"usuario", "itens", "itens.bebida"})
    List<Pedido> findByUsuarioIdOrderByIdDesc(Long usuarioId);

    @EntityGraph(attributePaths = {"usuario", "itens", "itens.bebida"})
    List<Pedido> findAllByOrderByIdDesc();

    boolean existsByItensBebidaId(Long bebidaId);
}
