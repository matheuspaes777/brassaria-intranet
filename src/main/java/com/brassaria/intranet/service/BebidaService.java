package com.brassaria.intranet.service;

import com.brassaria.intranet.dto.BebidaDTO;
import com.brassaria.intranet.model.Bebida;
import com.brassaria.intranet.repository.BebidaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BebidaService {

    private final BebidaRepository repo;
    private final FileStorageService storage;

    public List<BebidaDTO> listar() {
        return repo.findAll().stream().map(BebidaDTO::from).toList();
    }

    public List<BebidaDTO> pesquisar(String nome) {
        return repo.findByNomeContainingIgnoreCase(nome.trim()).stream().map(BebidaDTO::from).toList();
    }

    public BebidaDTO buscar(Long id) {
        return BebidaDTO.from(obter(id));
    }

    public BebidaDTO criar(BebidaDTO dto) {
        Bebida b = new Bebida();
        dto.aplicar(b);
        return BebidaDTO.from(repo.save(b));
    }

    @Transactional
    public BebidaDTO atualizar(Long id, BebidaDTO dto) {
        Bebida b = obter(id);
        dto.aplicar(b);
        return BebidaDTO.from(repo.save(b));
    }

    @Transactional
    public void deletar(Long id) {
        Bebida b = obter(id);
        repo.delete(b);
        storage.remover(b.getImagemUrl());
    }

    public BebidaDTO uploadImagem(Long id, MultipartFile arquivo) {
        Bebida b = obter(id);
        String antiga = b.getImagemUrl();
        b.setImagemUrl(storage.salvar(arquivo));
        repo.save(b);
        storage.remover(antiga);
        return BebidaDTO.from(b);
    }

    private Bebida obter(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bebida não encontrada"));
    }
}
