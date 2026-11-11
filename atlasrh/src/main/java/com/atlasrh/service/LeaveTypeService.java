package com.atlasrh.service;

import com.atlasrh.dto.LeaveTypeRequestDto;
import com.atlasrh.dto.LeaveTypeResponseDto;
import com.atlasrh.exception.BadRequestException;
import com.atlasrh.exception.ConflictException;
import com.atlasrh.exception.NotFoundException;
import com.atlasrh.mapper.LeaveTypeMapper;
import com.atlasrh.model.LeaveType;
import com.atlasrh.repository.LeaveTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LeaveTypeService {

    private final LeaveTypeRepository repository;

    public LeaveTypeService(LeaveTypeRepository repository) {
        this.repository = repository;
    }

    public List<LeaveTypeResponseDto> getAll() {
        return repository.findAll().stream()
                .map(LeaveTypeMapper::toResponse)
                .toList();
    }

    public LeaveTypeResponseDto getById(Long id) {
        return LeaveTypeMapper.toResponse(findType(id));
    }

    public LeaveTypeResponseDto create(LeaveTypeRequestDto dto) {
        if (dto.getNom() == null || dto.getNom().isBlank()) {
            throw new BadRequestException("Le nom est obligatoire.");
        }

        if (dto.getJoursParAn() == null || dto.getJoursParAn() < 0) {
            throw new BadRequestException(
                    "Le nombre de jours doit être positif ou nul.");
        }

        if (repository.existsByNom(dto.getNom())) {
            throw new ConflictException("Ce type de congé existe déjà.");
        }

        LeaveType type = LeaveTypeMapper.toEntity(dto);
        return LeaveTypeMapper.toResponse(repository.save(type));
    }

    public LeaveTypeResponseDto update(Long id, LeaveTypeRequestDto dto) {
        LeaveType existing = findType(id);

        if (dto.getNom() == null || dto.getNom().isBlank()) {
            throw new BadRequestException("Le nom est obligatoire.");
        }

        if (dto.getJoursParAn() == null || dto.getJoursParAn() < 0) {
            throw new BadRequestException(
                    "Le nombre de jours doit être positif ou nul.");
        }

        repository.findByNom(dto.getNom())
                .filter(t -> !t.getId().equals(id))
                .ifPresent(t -> {
                    throw new ConflictException(
                            "Ce type de congé existe déjà.");
                });

        LeaveTypeMapper.updateEntity(existing, dto);
        return LeaveTypeMapper.toResponse(repository.save(existing));
    }

    public void delete(Long id) {
        LeaveType type = findType(id);
        repository.delete(type);
    }

    private LeaveType findType(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Type de congé introuvable : " + id));
    }
}
