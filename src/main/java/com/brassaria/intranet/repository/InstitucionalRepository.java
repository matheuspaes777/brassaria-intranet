package com.brassaria.intranet.repository;

import com.brassaria.intranet.model.Institucional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InstitucionalRepository extends JpaRepository<Institucional, Long> {
    List<Institucional> findAllByOrderByIdAsc();
}
