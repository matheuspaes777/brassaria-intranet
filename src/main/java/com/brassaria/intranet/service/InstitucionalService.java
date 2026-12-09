package com.brassaria.intranet.service;

import com.brassaria.intranet.dto.InstitucionalDTO;
import com.brassaria.intranet.repository.InstitucionalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InstitucionalService {

    private final InstitucionalRepository repo;

    public List<InstitucionalDTO> listar() {
        return repo.findAllByOrderByIdAsc().stream().map(InstitucionalDTO::from).toList();
    }
}
