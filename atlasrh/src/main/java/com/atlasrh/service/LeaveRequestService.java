package com.atlasrh.service;

import com.atlasrh.dto.DecisionRequestDto;
import com.atlasrh.dto.LeaveRequestCreateDto;
import com.atlasrh.dto.LeaveRequestResponseDto;
import com.atlasrh.dto.RefusRequestDto;
import com.atlasrh.dto.SoldeResponseDto;
import com.atlasrh.exception.BadRequestException;
import com.atlasrh.exception.ForbiddenException;
import com.atlasrh.exception.NotFoundException;
import com.atlasrh.mapper.LeaveRequestMapper;
import com.atlasrh.model.Employe;
import com.atlasrh.model.LeaveRequest;
import com.atlasrh.model.LeaveType;
import com.atlasrh.repository.EmployeRepository;
import com.atlasrh.repository.LeaveRequestRepository;
import com.atlasrh.repository.LeaveTypeRepository;
import com.atlasrh.util.JoursOuvresUtil;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeRepository employeRepository;
    private final LeaveTypeRepository leaveTypeRepository;

    public LeaveRequestService(
            LeaveRequestRepository leaveRequestRepository,
            EmployeRepository employeRepository,
            LeaveTypeRepository leaveTypeRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.employeRepository = employeRepository;
        this.leaveTypeRepository = leaveTypeRepository;
    }

    public List<LeaveRequestResponseDto> getAll() {
        return leaveRequestRepository.findAll().stream()
                .map(LeaveRequestMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LeaveRequestResponseDto getById(Long id) {
        return LeaveRequestMapper.toResponse(findDemande(id));
    }

    public LeaveRequestResponseDto create(LeaveRequestCreateDto dto) {
        if (dto.getEmployeId() == null) {
            throw new IllegalArgumentException("L'employé est obligatoire.");
        }

        if (dto.getTypeCongeId() == null) {
            throw new IllegalArgumentException("Le type de congé est obligatoire.");
        }

        if (dto.getDateDebut() == null || dto.getDateFin() == null) {
            throw new IllegalArgumentException("Les dates sont obligatoires.");
        }

        if (dto.getDateFin().isBefore(dto.getDateDebut())) {
            throw new IllegalArgumentException(
                    "La date de fin doit être après la date de début.");
        }

        if (dto.getDateDebut().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La date de début ne peut pas être dans le passé.");
        }

        Employe employe = employeRepository.findById(dto.getEmployeId())
                .orElseThrow(() ->
                        new NotFoundException(
                                "Employé introuvable : " + dto.getEmployeId()));

        LeaveType type = leaveTypeRepository.findById(dto.getTypeCongeId())
                .orElseThrow(() ->
                        new NotFoundException(
                                "Type de congé introuvable : " + dto.getTypeCongeId()));

        verifierChevauchement(employe, dto.getDateDebut(), dto.getDateFin());
        verifierSoldeDisponible(employe, type, dto.getDateDebut(), dto.getDateFin());

        LeaveRequest demande = LeaveRequestMapper.toEntity(dto);
        demande.setEmploye(employe);
        demande.setTypeConge(type);
        demande.setStatus("EN_ATTENTE");

        return LeaveRequestMapper.toResponse(
                leaveRequestRepository.save(demande));
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponseDto> getByEmploye(Long employeId) {
        if (!employeRepository.existsById(employeId)) {
            throw new NotFoundException("Employé introuvable : " + employeId);
        }

        return leaveRequestRepository
                .findByEmployeIdOrderByDateDebutDesc(employeId).stream()
                .map(LeaveRequestMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponseDto> getByStatus(String status) {
        return leaveRequestRepository.findByStatus(status).stream()
                .map(LeaveRequestMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponseDto> getDemandesEnAttenteParManager(
            Long managerId) {

        if (!employeRepository.existsById(managerId)) {
            throw new NotFoundException("Manager introuvable : " + managerId);
        }

        return leaveRequestRepository
                .findByEmployeManagerIdAndStatus(managerId, "EN_ATTENTE").stream()
                .map(LeaveRequestMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SoldeResponseDto> getSoldesConges(Long employeId) {
        Employe employe = employeRepository.findById(employeId)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Employé introuvable : " + employeId));

        int annee = LocalDate.now().getYear();

        List<SoldeResponseDto> soldes = new ArrayList<>();
        for (LeaveType type : leaveTypeRepository.findAll()) {
            soldes.add(calculerSolde(employe, type, annee));
        }

        return soldes;
    }

    private SoldeResponseDto calculerSolde(
            Employe employe, LeaveType type, int annee) {

        long joursUtilises = calculerJoursUtilises(employe, type, annee);

        SoldeResponseDto solde = new SoldeResponseDto();
        solde.setTypeCongeId(type.getId());
        solde.setTypeCongeNom(type.getNom());
        solde.setJoursParAn(type.getJoursParAn());
        solde.setJoursUtilises(joursUtilises);
        solde.setJoursRestants(type.getJoursParAn() - joursUtilises);
        solde.setAnnee(annee);
        return solde;
    }

    public LeaveRequestResponseDto accepter(Long id, DecisionRequestDto decision) {
        LeaveRequest demande = findDemande(id);

        verifierManager(demande, decision.getManagerId());

        if (!"EN_ATTENTE".equals(demande.getStatus())) {
            throw new IllegalStateException(
                    "Seules les demandes en attente peuvent être acceptées.");
        }

        demande.setStatus("ACCEPTEE");
        demande.setComment(commentaireDe(decision));

        return LeaveRequestMapper.toResponse(
                leaveRequestRepository.save(demande));
    }

    public LeaveRequestResponseDto refuser(Long id, RefusRequestDto refus) {
        LeaveRequest demande = findDemande(id);

        verifierManager(demande, refus.getManagerId());

        if (!"EN_ATTENTE".equals(demande.getStatus())) {
            throw new IllegalStateException(
                    "Seules les demandes en attente peuvent être refusées.");
        }

        String commentaire = refus.getComment();
        if (commentaire == null || commentaire.isBlank()) {
            throw new IllegalArgumentException(
                    "Un commentaire est obligatoire pour refuser une demande.");
        }

        demande.setStatus("REFUSEE");
        demande.setComment(commentaire);

        return LeaveRequestMapper.toResponse(
                leaveRequestRepository.save(demande));
    }

    public LeaveRequestResponseDto annuler(Long id) {
        LeaveRequest demande = findDemande(id);

        if (!"EN_ATTENTE".equals(demande.getStatus())) {
            throw new IllegalStateException(
                    "Seules les demandes en attente peuvent être annulées.");
        }

        demande.setStatus("ANNULEE");

        return LeaveRequestMapper.toResponse(
                leaveRequestRepository.save(demande));
    }

    private void verifierChevauchement(
            Employe employe, LocalDate dateDebut, LocalDate dateFin) {

        List<LeaveRequest> demandesActives =
                leaveRequestRepository.findByEmployeIdAndStatusIn(
                        employe.getId(), List.of("EN_ATTENTE", "ACCEPTEE"));

        for (LeaveRequest demande : demandesActives) {
            boolean chevauche = !demande.getDateDebut().isAfter(dateFin)
                    && !demande.getDateFin().isBefore(dateDebut);

            if (chevauche) {
                throw new IllegalArgumentException(
                        "Cette période chevauche une demande existante du "
                        + demande.getDateDebut() + " au " + demande.getDateFin() + ".");
            }
        }
    }

    private void verifierSoldeDisponible(
            Employe employe, LeaveType type,
            LocalDate dateDebut, LocalDate dateFin) {

        long joursOuvres = JoursOuvresUtil.calculer(dateDebut, dateFin);
        long joursUtilises = calculerJoursUtilises(
                employe, type, dateDebut.getYear());
        long joursRestants = type.getJoursParAn() - joursUtilises;

        if (joursOuvres > joursRestants) {
            throw new IllegalArgumentException(
                    "Solde insuffisant : " + joursRestants
                    + " jour(s) ouvré(s) restant(s) pour "
                    + "une demande de " + joursOuvres + " jour(s).");
        }
    }

    private long calculerJoursUtilises(
            Employe employe, LeaveType type, int annee) {

        List<LeaveRequest> demandesApprouvees =
                leaveRequestRepository
                        .findByEmployeIdAndTypeCongeIdAndStatusAndDateDebutBetween(
                                employe.getId(),
                                type.getId(),
                                "ACCEPTEE",
                                LocalDate.of(annee, 1, 1),
                                LocalDate.of(annee, 12, 31));

        long total = 0;
        for (LeaveRequest demande : demandesApprouvees) {
            total += JoursOuvresUtil.calculer(
                    demande.getDateDebut(), demande.getDateFin());
        }
        return total;
    }

    private void verifierManager(LeaveRequest demande, Long managerId) {
        if (managerId == null) {
            throw new BadRequestException(
                    "L'identifiant du manager est obligatoire.");
        }

        Employe manager = demande.getEmploye().getManager();

        if (manager == null || !managerId.equals(manager.getId())) {
            throw new ForbiddenException(
                    "Seul le manager de l'employé peut traiter cette demande.");
        }
    }

    private LeaveRequest findDemande(Long id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() ->
                        new NotFoundException(
                                "Demande de congé introuvable : " + id));
    }

    private String commentaireDe(DecisionRequestDto decision) {
        return decision == null ? null : decision.getComment();
    }
}
