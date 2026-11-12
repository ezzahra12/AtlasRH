package com.atlasrh.service;

import com.atlasrh.dto.DepartementRequestDto;
import com.atlasrh.dto.DepartementResponseDto;
import com.atlasrh.exception.NotFoundException;
import com.atlasrh.mapper.DepartementMapper;
import com.atlasrh.model.Departement;
import com.atlasrh.repository.DepartementRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartementService {

    private final DepartementRepository repository;

    public DepartementService(DepartementRepository repository) {
        this.repository = repository;
    }

    public List<DepartementResponseDto> getAllDepartements() {
        return repository.findAll().stream()
                .map(DepartementMapper::toResponse)
                .toList();
    }

    public DepartementResponseDto createDepartement(DepartementRequestDto dto) {
        Departement departement = DepartementMapper.toEntity(dto);
        return DepartementMapper.toResponse(repository.save(departement));
    }

    public DepartementResponseDto updateDepartement(Long id, DepartementRequestDto dto) {
        Departement existing = findDepartement(id);
        DepartementMapper.updateEntity(existing, dto);
        return DepartementMapper.toResponse(repository.save(existing));
    }

    public void deleteDepartement(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Département introuvable : " + id);
        }

        repository.deleteById(id);
    }

    private Departement findDepartement(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Département introuvable : " + id));
    }
}
