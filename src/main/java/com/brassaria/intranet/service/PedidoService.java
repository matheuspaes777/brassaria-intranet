package com.brassaria.intranet.service;

import com.brassaria.intranet.dto.PedidoRequest;
import com.brassaria.intranet.dto.PedidoResponse;
import com.brassaria.intranet.model.Bebida;
import com.brassaria.intranet.model.Pedido;
import com.brassaria.intranet.repository.BebidaRepository;
import com.brassaria.intranet.repository.PedidoRepository;
import com.brassaria.intranet.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PedidoService {

    private final PedidoRepository pedidos;
    private final BebidaRepository bebidas;
    private final UsuarioRepository usuarios;

    public PedidoResponse criar(Long usuarioId, PedidoRequest request) {
        Pedido pedido = new Pedido(usuarios.findById(usuarioId).orElseThrow());
        for (PedidoRequest.Item item : request.itens()) {
            Bebida bebida = bebidas.findById(item.bebidaId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bebida não encontrada"));
            if (bebida.getPreco() == null)
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, bebida.getNome() + " ainda não está à venda");
            pedido.adicionar(bebida, item.quantidade());
        }
        return PedidoResponse.from(pedidos.save(pedido));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> doUsuario(Long usuarioId) {
        return pedidos.findByUsuarioIdOrderByIdDesc(usuarioId).stream().map(PedidoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponse> todos() {
        return pedidos.findAllByOrderByIdDesc().stream().map(PedidoResponse::from).toList();
    }
}
