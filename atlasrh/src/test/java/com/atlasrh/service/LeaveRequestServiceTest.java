package com.atlasrh.service;

import com.atlasrh.dto.DecisionRequestDto;
import com.atlasrh.dto.LeaveRequestCreateDto;
import com.atlasrh.dto.LeaveRequestResponseDto;
import com.atlasrh.dto.RefusRequestDto;
import com.atlasrh.dto.SoldeResponseDto;
import com.atlasrh.exception.NotFoundException;
import com.atlasrh.model.Employe;
import com.atlasrh.model.LeaveRequest;
import com.atlasrh.model.LeaveType;
import com.atlasrh.repository.EmployeRepository;
import com.atlasrh.repository.LeaveRequestRepository;
import com.atlasrh.repository.LeaveTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
public class LeaveRequestServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeRepository employeRepository;

    @Mock
    private LeaveTypeRepository leaveTypeRepository;

    @InjectMocks
    private LeaveRequestService service;

    private Employe employe;
    private Employe manager;
    private LeaveType type;
    private LeaveRequestCreateDto dto;
    private LocalDate lundi;

    @BeforeEach
    public void setUp() {
        manager = new Employe();
        manager.setId(5L);
        manager.setPrenom("Marie");
        manager.setNom("Martin");

        employe = new Employe();
        employe.setId(1L);
        employe.setPrenom("Jean");
        employe.setNom("Dupont");
        employe.setManager(manager);

        type = new LeaveType();
        type.setId(2L);
        type.setNom("Congé payé");
        type.setJoursParAn(25);

        lundi = prochainLundi(LocalDate.now().plusWeeks(2));

        dto = new LeaveRequestCreateDto();
        dto.setEmployeId(1L);
        dto.setTypeCongeId(2L);
        dto.setDateDebut(lundi);
        dto.setDateFin(lundi.plusDays(4));
        dto.setReason("Vacances");
    }

    private LocalDate prochainLundi(LocalDate date) {
        LocalDate resultat = date;
        while (resultat.getDayOfWeek() != DayOfWeek.MONDAY) {
            resultat = resultat.plusDays(1);
        }
        return resultat;
    }

    private LeaveRequest demande(
            LocalDate dateDebut, LocalDate dateFin, String status) {

        LeaveRequest demande = new LeaveRequest();
        demande.setId(10L);
        demande.setEmploye(employe);
        demande.setTypeConge(type);
        demande.setDateDebut(dateDebut);
        demande.setDateFin(dateFin);
        demande.setStatus(status);
        return demande;
    }

    private void mockEmployeEtType() {
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(leaveTypeRepository.findById(2L)).thenReturn(Optional.of(type));
    }

    private DecisionRequestDto decision(Long managerId, String comment) {
        DecisionRequestDto decision = new DecisionRequestDto();
        decision.setManagerId(managerId);
        decision.setComment(comment);
        return decision;
    }

    private RefusRequestDto refus(Long managerId, String comment) {
        RefusRequestDto refus = new RefusRequestDto();
        refus.setManagerId(managerId);
        refus.setComment(comment);
        return refus;
    }

    @Test
    public void devraitCreerUneDemandeEnAttenteAvecJoursOuvres() {
        mockEmployeEtType();
        when(leaveRequestRepository.findByEmployeIdAndStatusIn(
                1L, List.of("EN_ATTENTE", "ACCEPTEE")))
                .thenReturn(List.of());
        when(leaveRequestRepository
                .findByEmployeIdAndTypeCongeIdAndStatusAndDateDebutBetween(
                        any(), any(), any(), any(), any()))
                .thenReturn(List.of());
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponseDto resultat = service.create(dto);

        assertEquals("EN_ATTENTE", resultat.getStatus());
        assertEquals(5L, resultat.getNbJoursOuvres());
        assertEquals(1L, resultat.getEmployeId());
        assertEquals("Congé payé", resultat.getTypeCongeNom());
    }

    @Test
    public void devraitRefuserUneDateDeDebutDansLePasse() {
        dto.setDateDebut(LocalDate.now().minusDays(10));
        dto.setDateFin(LocalDate.now().minusDays(6));

        IllegalArgumentException erreur = assertThrows(
                IllegalArgumentException.class, () -> service.create(dto));

        assertEquals(
                "La date de début ne peut pas être dans le passé.",
                erreur.getMessage());
    }

    @Test
    public void devraitRefuserUnChevauchementAvecUneDemandeExistante() {
        mockEmployeEtType();
        LeaveRequest existante = demande(
                lundi.minusDays(3), lundi.plusDays(2), "ACCEPTEE");
        when(leaveRequestRepository.findByEmployeIdAndStatusIn(
                1L, List.of("EN_ATTENTE", "ACCEPTEE")))
                .thenReturn(List.of(existante));

        IllegalArgumentException erreur = assertThrows(
                IllegalArgumentException.class, () -> service.create(dto));

        assertTrue(erreur.getMessage().contains("chevauche"));
    }

    @Test
    public void devraitIgnorerLesDemandesRefuseesPourLeChevauchement() {
        mockEmployeEtType();
        LeaveRequest refusee = demande(
                lundi.minusDays(3), lundi.plusDays(2), "REFUSEE");
        when(leaveRequestRepository.findByEmployeIdAndStatusIn(
                1L, List.of("EN_ATTENTE", "ACCEPTEE")))
                .thenReturn(List.of());
        when(leaveRequestRepository
                .findByEmployeIdAndTypeCongeIdAndStatusAndDateDebutBetween(
                        any(), any(), any(), any(), any()))
                .thenReturn(List.of());
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponseDto resultat = service.create(dto);

        assertEquals("EN_ATTENTE", resultat.getStatus());
    }

    @Test
    public void devraitRefuserUnSoldeInsuffisant() {
        mockEmployeEtType();
        type.setJoursParAn(5);

        LocalDate autreLundi = prochainLundi(LocalDate.now().plusWeeks(6));
        LeaveRequest approuvee = demande(
                autreLundi, autreLundi.plusDays(4), "ACCEPTEE");

        when(leaveRequestRepository.findByEmployeIdAndStatusIn(
                1L, List.of("EN_ATTENTE", "ACCEPTEE")))
                .thenReturn(List.of());
        when(leaveRequestRepository
                .findByEmployeIdAndTypeCongeIdAndStatusAndDateDebutBetween(
                        any(), any(), any(), any(), any()))
                .thenReturn(List.of(approuvee));

        IllegalArgumentException erreur = assertThrows(
                IllegalArgumentException.class, () -> service.create(dto));

        assertTrue(erreur.getMessage().contains("Solde insuffisant"));
    }

    @Test
    public void devraitAnnulerUneDemandeEnAttente() {
        LeaveRequest demande = demande(
                lundi, lundi.plusDays(4), "EN_ATTENTE");
        when(leaveRequestRepository.findById(10L))
                .thenReturn(Optional.of(demande));
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponseDto resultat = service.annuler(10L);

        assertEquals("ANNULEE", resultat.getStatus());
    }

    @Test
    public void devraitRefuserAnnulationSiDemandePasEnAttente() {
        LeaveRequest demande = demande(
                lundi, lundi.plusDays(4), "ACCEPTEE");
        when(leaveRequestRepository.findById(10L))
                .thenReturn(Optional.of(demande));

        assertThrows(IllegalStateException.class, () -> service.annuler(10L));
    }

    @Test
    public void devraitListerLesDemandesEnAttenteDeLEquipeDuManager() {
        when(employeRepository.existsById(5L)).thenReturn(true);
        when(leaveRequestRepository.findByEmployeManagerIdAndStatus(
                5L, "EN_ATTENTE"))
                .thenReturn(List.of(
                        demande(lundi, lundi.plusDays(4), "EN_ATTENTE"),
                        demande(lundi.plusWeeks(3), lundi.plusWeeks(3).plusDays(2),
                                "EN_ATTENTE")));

        List<LeaveRequestResponseDto> result =
                service.getDemandesEnAttenteParManager(5L);

        assertEquals(2, result.size());
        assertEquals("EN_ATTENTE", result.get(0).getStatus());
        assertEquals("EN_ATTENTE", result.get(1).getStatus());
    }

    @Test
    public void devraitRetournerErreurSiManagerIntrouvablePourLaVueEquipe() {
        when(employeRepository.existsById(5L)).thenReturn(false);

        RuntimeException erreur = assertThrows(RuntimeException.class,
                () -> service.getDemandesEnAttenteParManager(5L));

        assertEquals("Manager introuvable : 5", erreur.getMessage());
    }

    @Test
    public void devraitAccepterUneDemandeParLeManagerDeLEmploye() {
        LeaveRequest demande = demande(lundi, lundi.plusDays(4), "EN_ATTENTE");
        when(leaveRequestRepository.findById(10L))
                .thenReturn(Optional.of(demande));
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponseDto resultat =
                service.accepter(10L, decision(5L, "Bonne période, validé."));

        assertEquals("ACCEPTEE", resultat.getStatus());
        assertEquals("Bonne période, validé.", resultat.getComment());
    }

    @Test
    public void devraitRefuserUneDemandeAvecUnCommentaire() {
        LeaveRequest demande = demande(lundi, lundi.plusDays(4), "EN_ATTENTE");
        when(leaveRequestRepository.findById(10L))
                .thenReturn(Optional.of(demande));
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestResponseDto resultat =
                service.refuser(10L, refus(5L, "Trop de monde cette semaine."));

        assertEquals("REFUSEE", resultat.getStatus());
        assertEquals("Trop de monde cette semaine.", resultat.getComment());
    }

    @Test
    public void devraitExigerUnCommentairePourRefuser() {
        LeaveRequest demande = demande(lundi, lundi.plusDays(4), "EN_ATTENTE");
        when(leaveRequestRepository.findById(10L))
                .thenReturn(Optional.of(demande));

        IllegalArgumentException erreur = assertThrows(
                IllegalArgumentException.class,
                () -> service.refuser(10L, refus(5L, null)));

        assertEquals(
                "Un commentaire est obligatoire pour refuser une demande.",
                erreur.getMessage());
    }

    @Test
    public void devraitExigerUnCommentaireNonVidePourRefuser() {
        LeaveRequest demande = demande(lundi, lundi.plusDays(4), "EN_ATTENTE");
        when(leaveRequestRepository.findById(10L))
                .thenReturn(Optional.of(demande));

        IllegalArgumentException erreur = assertThrows(
                IllegalArgumentException.class,
                () -> service.refuser(10L, refus(5L, "   ")));

        assertEquals(
                "Un commentaire est obligatoire pour refuser une demande.",
                erreur.getMessage());
    }

    @Test
    public void devraitRefuserLaDecisionSiCeNestPasLeBonManager() {
        LeaveRequest demande = demande(lundi, lundi.plusDays(4), "EN_ATTENTE");
        when(leaveRequestRepository.findById(10L))
                .thenReturn(Optional.of(demande));

        RuntimeException erreur = assertThrows(RuntimeException.class,
                () -> service.accepter(10L, decision(99L, "Je valide.")));

        assertEquals(
                "Seul le manager de l'employé peut traiter cette demande.",
                erreur.getMessage());
    }

    @Test
    public void devraitRefuserLaDecisionSiLeManagerEstManquant() {
        LeaveRequest demande = demande(lundi, lundi.plusDays(4), "EN_ATTENTE");
        when(leaveRequestRepository.findById(10L))
                .thenReturn(Optional.of(demande));

        RuntimeException erreur = assertThrows(RuntimeException.class,
                () -> service.refuser(10L, refus(null, "Refus.")));

        assertEquals(
                "L'identifiant du manager est obligatoire.",
                erreur.getMessage());
    }

    @Test
    public void devraitRefuserLaDecisionSiEmployeNAPasDeManager() {
        employe.setManager(null);
        LeaveRequest demande = demande(lundi, lundi.plusDays(4), "EN_ATTENTE");
        when(leaveRequestRepository.findById(10L))
                .thenReturn(Optional.of(demande));

        RuntimeException erreur = assertThrows(RuntimeException.class,
                () -> service.accepter(10L, decision(5L, "Je valide.")));

        assertEquals(
                "Seul le manager de l'employé peut traiter cette demande.",
                erreur.getMessage());
    }

    @Test
    public void devraitRefuserAcceptationSiDemandePasEnAttente() {
        LeaveRequest demande = demande(lundi, lundi.plusDays(4), "ACCEPTEE");
        when(leaveRequestRepository.findById(10L))
                .thenReturn(Optional.of(demande));

        IllegalStateException erreur = assertThrows(IllegalStateException.class,
                () -> service.accepter(10L, decision(5L, "Encore une fois.")));

        assertEquals(
                "Seules les demandes en attente peuvent être acceptées.",
                erreur.getMessage());
    }

    @Test
    public void devraitCalculerLesSoldesPourTousLesTypesDeConges() {
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));

        LeaveType typeRtt = new LeaveType();
        typeRtt.setId(3L);
        typeRtt.setNom("RTT");
        typeRtt.setJoursParAn(10);

        when(leaveTypeRepository.findAll())
                .thenReturn(List.of(type, typeRtt));

        LeaveRequest approuvee = demande(
                lundi, lundi.plusDays(4), "ACCEPTEE");
        when(leaveRequestRepository
                .findByEmployeIdAndTypeCongeIdAndStatusAndDateDebutBetween(
                        eq(1L), eq(2L), eq("ACCEPTEE"), any(), any()))
                .thenReturn(List.of(approuvee));
        when(leaveRequestRepository
                .findByEmployeIdAndTypeCongeIdAndStatusAndDateDebutBetween(
                        eq(1L), eq(3L), eq("ACCEPTEE"), any(), any()))
                .thenReturn(List.of());

        List<SoldeResponseDto> soldes = service.getSoldesConges(1L);

        assertEquals(2, soldes.size());

        SoldeResponseDto soldeCongePaye = soldes.get(0);
        assertEquals(2L, soldeCongePaye.getTypeCongeId().longValue());
        assertEquals("Congé payé", soldeCongePaye.getTypeCongeNom());
        assertEquals(25, soldeCongePaye.getJoursParAn().intValue());
        assertEquals(5L, soldeCongePaye.getJoursUtilises().longValue());
        assertEquals(20L, soldeCongePaye.getJoursRestants().longValue());
        assertEquals(LocalDate.now().getYear(),
                soldeCongePaye.getAnnee().intValue());

        SoldeResponseDto soldeRtt = soldes.get(1);
        assertEquals(0L, soldeRtt.getJoursUtilises().longValue());
        assertEquals(10L, soldeRtt.getJoursRestants().longValue());
    }

    @Test
    public void devraitRetournerErreurSiEmployeIntrouvablePourLesSoldes() {
        when(employeRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException erreur = assertThrows(RuntimeException.class,
                () -> service.getSoldesConges(1L));

        assertEquals("Employé introuvable : 1", erreur.getMessage());
    }

    @Test
    void rejectsEndDateBeforeStartDateWithoutQueryingRepositories() {
        // Given
        dto.setDateFin(lundi.minusDays(1));

        // When / Then
        var error = assertThrows(IllegalArgumentException.class, () -> service.create(dto));
        assertEquals("La date de fin doit être après la date de début.", error.getMessage());
        verifyNoInteractions(employeRepository, leaveTypeRepository, leaveRequestRepository);
    }

    @Test
    void allowsRequestThatUsesExactlyTheRemainingBalance() {
        // Given
        mockEmployeEtType();
        type.setJoursParAn(5);
        int year = lundi.getYear();
        when(leaveRequestRepository.findByEmployeIdAndTypeCongeIdAndStatusAndDateDebutBetween(
                1L, 2L, "ACCEPTEE", LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31)))
                .thenReturn(List.of());
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(call -> call.getArgument(0));

        // When
        var result = service.create(dto);

        // Then
        assertEquals(5L, result.getNbJoursOuvres());
        assertEquals("EN_ATTENTE", result.getStatus());
        verify(leaveRequestRepository).save(any(LeaveRequest.class));
    }

    @Test
    void rejectsCreationWhenLeaveTypeDoesNotExist() {
        // Given
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(leaveTypeRepository.findById(2L)).thenReturn(Optional.empty());

        // When / Then
        var error = assertThrows(NotFoundException.class, () -> service.create(dto));
        assertEquals("Type de congé introuvable : 2", error.getMessage());
        verifyNoInteractions(leaveRequestRepository);
    }

    @Test
    void rejectsRefusalOfAlreadyApprovedRequestWithoutSaving() {
        // Given
        LeaveRequest approved = demande(lundi, lundi.plusDays(4), "ACCEPTEE");
        when(leaveRequestRepository.findById(10L)).thenReturn(Optional.of(approved));

        // When / Then
        var error = assertThrows(IllegalStateException.class,
                () -> service.refuser(10L, refus(5L, "Too late")));
        assertEquals("Seules les demandes en attente peuvent être refusées.", error.getMessage());
        assertEquals("ACCEPTEE", approved.getStatus());
        verify(leaveRequestRepository, never()).save(any());
    }
}
