package com.atlasrh.service;

import com.atlasrh.dto.AncienneteResponseDto;
import com.atlasrh.dto.EmployeRequestDto;
import com.atlasrh.dto.EmployeResponseDto;
import com.atlasrh.exception.BadRequestException;
import com.atlasrh.exception.ConflictException;
import com.atlasrh.exception.NotFoundException;
import com.atlasrh.mapper.EmployeMapper;
import com.atlasrh.model.Departement;
import com.atlasrh.model.Employe;
import com.atlasrh.repository.DepartementRepository;
import com.atlasrh.repository.EmployeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.jta.ManagedTransactionAdapter;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmployeService {

    private final EmployeRepository employeRepository;
    private final DepartementRepository departementRepository;

    public EmployeService(
            EmployeRepository employeRepository,
            DepartementRepository departementRepository) {
        this.employeRepository = employeRepository;
        this.departementRepository = departementRepository;
    }

    public List<EmployeResponseDto> getAllEmployes() {
        return employeRepository.findAll().stream()
                .map(EmployeMapper::toResponse)
                .toList();
    }











    public EmployeResponseDto getEmployeById(Long id) {
        return EmployeMapper.toResponse(findEmploye(id));
    }

    public EmployeResponseDto createEmploye(EmployeRequestDto dto) {
        if (employeRepository.findByMatricule(dto.getMatricule()).isPresent()) {
            throw new ConflictException("Ce matricule existe déjà.");
        }

        if (employeRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new ConflictException("Cet email existe déjà.");
        }

        Employe employe = EmployeMapper.toEntity(dto);
        employe.setDepartement(findDepartement(dto.getDepartementId()));

        if (dto.getManagerId() != null) {
            employe.setManager(findEmploye(dto.getManagerId()));
        } else {
            employe.setManager(null);
        }

        return EmployeMapper.toResponse(employeRepository.save(employe));
    }


    public EmployeResponseDto updateEmploye(Long id, EmployeRequestDto dto) {
        Employe existing = findEmploye(id);

        employeRepository.findByMatricule(dto.getMatricule())
                .filter(e -> !e.getId().equals(id))
                .ifPresent(e -> {
                    throw new ConflictException("Ce matricule existe déjà.");
                });

        employeRepository.findByEmail(dto.getEmail())
                .filter(e -> !e.getId().equals(id))
                .ifPresent(e -> {
                    throw new ConflictException("Cet email existe déjà.");
                });

        EmployeMapper.updateEntity(existing, dto);
        existing.setDepartement(findDepartement(dto.getDepartementId()));

        if (dto.getManagerId() != null) {
            if (dto.getManagerId().equals(id)) {
                throw new BadRequestException(
                        "Un employé ne peut pas être son propre manager.");
            }

            existing.setManager(findEmploye(dto.getManagerId()));
        } else {
            existing.setManager(null);
        }

        return EmployeMapper.toResponse(employeRepository.save(existing));
    }

    public void deleteEmploye(Long id) {
        Employe employe = findEmploye(id);
        employeRepository.delete(employe);
    }

    public List<EmployeResponseDto> getEmployesByDepartement(Long departementId) {
        return employeRepository.findByDepartementId(departementId).stream()
                .map(EmployeMapper::toResponse)
                .toList();
    }

    public List<EmployeResponseDto> getEmployesByManager(Long managerId) {
        return employeRepository.findByManagerId(managerId).stream()
                .map(EmployeMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AncienneteResponseDto getAnciennete(Long id) {
        Employe employe = findEmploye(id);

        if (employe.getDateEmbauche() == null) {
            throw new ConflictException(
                    "Cet employé n'a pas de date d'embauche.");
        }

        Period anciennete = Period.between(
                employe.getDateEmbauche(), LocalDate.now());

        AncienneteResponseDto dto = new AncienneteResponseDto();
        dto.setAnnees(anciennete.getYears());
        dto.setMois(anciennete.getMonths());
        dto.setDateEmbauche(employe.getDateEmbauche());
        return dto;
    }

    private Employe findEmploye(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Employé introuvable : " + id));
    }

    private Departement findDepartement(Long id) {
        if (id == null) {
            throw new BadRequestException("Le département est obligatoire.");
        }

        return departementRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException("Département introuvable : " + id));
    }
}
