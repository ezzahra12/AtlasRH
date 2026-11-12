package com.atlasrh.service;

import com.atlasrh.dto.ContratRequestDto;
import com.atlasrh.dto.ContratResponseDto;
import com.atlasrh.exception.BadRequestException;
import com.atlasrh.exception.ConflictException;
import com.atlasrh.exception.NotFoundException;
import com.atlasrh.mapper.ContratMapper;
import com.atlasrh.model.Contrat;
import com.atlasrh.model.Employe;
import com.atlasrh.repository.ContratRepository;
import com.atlasrh.repository.EmployeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ContratService {

    private final ContratRepository contratRepository;
    private final EmployeRepository employeRepository;

    public ContratService(
            ContratRepository contratRepository,
            EmployeRepository employeRepository) {
        this.contratRepository = contratRepository;
        this.employeRepository = employeRepository;
    }

    public List<ContratResponseDto> getAllContrats() {
        return contratRepository.findAll().stream()
                .map(ContratMapper::toResponse)
                .toList();
    }

    public ContratResponseDto getContratById(Long id) {
        return ContratMapper.toResponse(findContrat(id));
    }

    public ContratResponseDto createContrat(ContratRequestDto dto) {
        if (dto.getType() == null ||
                !List.of("CDI", "CDD", "STAGE")
                        .contains(dto.getType().toUpperCase())) {
            throw new BadRequestException(
                    "Le type doit être CDI, CDD ou STAGE.");
        }

        if (dto.getDateDebut() == null) {
            throw new BadRequestException(
                    "La date de début est obligatoire.");
        }

        if (dto.getSalaireBrut() == null ||
                dto.getSalaireBrut().signum() < 0) {
            throw new BadRequestException(
                    "Le salaire brut doit être positif ou nul.");
        }

        if (dto.getDateFin() != null &&
                dto.getDateFin().isBefore(dto.getDateDebut())) {
            throw new BadRequestException(
                    "La date de fin doit être après la date de début.");
        }

        if (dto.getEmployeId() == null) {
            throw new BadRequestException(
                    "L'identifiant de l'employé est obligatoire.");
        }

        Employe employe = employeRepository
                .findById(dto.getEmployeId())
                .orElseThrow(() ->
                        new NotFoundException("Employé introuvable."));

        Contrat contrat = ContratMapper.toEntity(dto);
        contrat.setEmploye(employe);
        contrat.setType(dto.getType().toUpperCase());

        return ContratMapper.toResponse(contratRepository.save(contrat));
    }

    public List<ContratResponseDto> getHistoriqueEmploye(Long employeId) {
        if (!employeRepository.existsById(employeId)) {
            throw new NotFoundException("Employé introuvable.");
        }

        return contratRepository
                .findByEmployeIdOrderByDateDebutDesc(employeId).stream()
                .map(ContratMapper::toResponse)
                .toList();
    }

    public ContratResponseDto terminerContrat(Long id) {
        Contrat contrat = findContrat(id);

        if (contrat.getDateFin() != null) {
            throw new ConflictException(
                    "Ce contrat est déjà terminé.");
        }

        contrat.setDateFin(LocalDate.now());

        return ContratMapper.toResponse(contratRepository.save(contrat));
    }

    private Contrat findContrat(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Contrat introuvable : " + id));
    }
}
