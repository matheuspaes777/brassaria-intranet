package com.brassaria.intranet.service;

import com.brassaria.intranet.dto.ResumoResponse;
import com.brassaria.intranet.model.Perfil;
import com.brassaria.intranet.repository.BebidaRepository;
import com.brassaria.intranet.repository.EventoRepository;
import com.brassaria.intranet.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UsuarioRepository usuarios;
    private final BebidaRepository bebidas;
    private final EventoRepository eventos;

    @Transactional(readOnly = true)
    public ResumoResponse resumo() {
        var inscricoes = eventos.findComParticipantesByOrderByDataEventoDesc().stream()
                .map(e -> new ResumoResponse.Inscritos(e.getTitulo(), e.getParticipantes().size()))
                .toList();
        return new ResumoResponse(
                usuarios.countByPerfil(Perfil.CLIENTE), bebidas.count(), eventos.count(), inscricoes);
    }
}