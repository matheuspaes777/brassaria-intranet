package com.brassaria.intranet.service;

import com.brassaria.intranet.dto.EventoDTO;
import com.brassaria.intranet.model.Evento;
import com.brassaria.intranet.repository.EventoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EventoService {

    private final EventoRepository repo;
    private final FileStorageService storage;

    public List<EventoDTO> listar() {
        return repo.findAllByOrderByDataEventoDesc().stream().map(EventoDTO::from).toList();
    }

    public List<EventoDTO> ultimos() {
        return repo.findTop3ByOrderByDataCadastroDesc().stream().map(EventoDTO::from).toList();
    }

    public List<EventoDTO> pesquisar(String titulo) {
        return repo.findByTituloContainingIgnoreCaseOrderByDataEventoDesc(titulo.trim()).stream().map(EventoDTO::from).toList();
    }

    public EventoDTO buscar(Long id) {
        return EventoDTO.from(obter(id));
    }

    public EventoDTO criar(EventoDTO dto) {
        Evento e = new Evento();
        dto.aplicar(e);
        return EventoDTO.from(repo.save(e));
    }

    @Transactional
    public EventoDTO atualizar(Long id, EventoDTO dto) {
        Evento e = obter(id);
        dto.aplicar(e);
        return EventoDTO.from(repo.save(e));
    }

    @Transactional
    public void deletar(Long id) {
        Evento e = obter(id);
        repo.delete(e);
        storage.remover(e.getImagemUrl());
    }

    public EventoDTO uploadImagem(Long id, MultipartFile arquivo) {
        Evento e = obter(id);
        String antiga = e.getImagemUrl();
        e.setImagemUrl(storage.salvar(arquivo));
        repo.save(e);
        storage.remover(antiga);
        return EventoDTO.from(e);
    }

    private Evento obter(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento não encontrado"));
    }
}
