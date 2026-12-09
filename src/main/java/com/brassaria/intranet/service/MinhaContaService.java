package com.brassaria.intranet.service;

import com.brassaria.intranet.dto.MinhaContaResponse;
import com.brassaria.intranet.model.Bebida;
import com.brassaria.intranet.model.Evento;
import com.brassaria.intranet.model.Usuario;
import com.brassaria.intranet.repository.BebidaRepository;
import com.brassaria.intranet.repository.EventoRepository;
import com.brassaria.intranet.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

/** Favoritos e inscrições do usuário logado. As alterações nas coleções são salvas no commit da transação. */
@Service
@RequiredArgsConstructor
@Transactional
public class MinhaContaService {

    private final UsuarioRepository usuarios;
    private final BebidaRepository bebidas;
    private final EventoRepository eventos;

    @Transactional(readOnly = true)
    public MinhaContaResponse resumo(Long usuarioId) {
        return new MinhaContaResponse(
                bebidas.findByFavoritadaPorId(usuarioId).stream().map(Bebida::getId).toList(),
                eventos.findByParticipantesId(usuarioId).stream().map(Evento::getId).toList());
    }

    public void favoritar(Long usuarioId, Long bebidaId) {
        adicionar(bebida(bebidaId).getFavoritadaPor(), usuarioId);
    }

    public void desfavoritar(Long usuarioId, Long bebidaId) {
        bebida(bebidaId).getFavoritadaPor().removeIf(u -> u.getId().equals(usuarioId));
    }

    public void inscrever(Long usuarioId, Long eventoId) {
        adicionar(evento(eventoId).getParticipantes(), usuarioId);
    }

    public void cancelarInscricao(Long usuarioId, Long eventoId) {
        evento(eventoId).getParticipantes().removeIf(u -> u.getId().equals(usuarioId));
    }

    private void adicionar(Set<Usuario> conjunto, Long usuarioId) {
        if (conjunto.stream().noneMatch(u -> u.getId().equals(usuarioId)))
            conjunto.add(usuarios.findById(usuarioId).orElseThrow());
    }

    private Bebida bebida(Long id) {
        return bebidas.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bebida não encontrada"));
    }

    private Evento evento(Long id) {
        return eventos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado"));
    }
}