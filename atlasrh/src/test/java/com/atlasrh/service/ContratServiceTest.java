package com.atlasrh.service;

import com.atlasrh.dto.ContratRequestDto;
import com.atlasrh.dto.ContratResponseDto;
import com.atlasrh.exception.BadRequestException;
import com.atlasrh.exception.ConflictException;
import com.atlasrh.exception.NotFoundException;
import com.atlasrh.model.Contrat;
import com.atlasrh.model.Employe;
import com.atlasrh.repository.ContratRepository;
import com.atlasrh.repository.EmployeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ContratServiceTest {

    @Mock
    private ContratRepository contratRepository;

    @Mock
    private EmployeRepository employeRepository;

    @InjectMocks
    private ContratService service;

    private ContratRequestDto requeteValide() {
        ContratRequestDto dto = new ContratRequestDto();
        dto.setType("cdi");
        dto.setDateDebut(LocalDate.of(2026, 1, 5));
        dto.setSalaireBrut(new BigDecimal("3000.00"));
        dto.setEmployeId(1L);
        return dto;
    }

    @Test
    public void devraitCreerUnContratCdiAvecLeTypeNormalise() {
        Employe employe = new Employe();
        employe.setId(1L);
        employe.setPrenom("Sara");
        employe.setNom("Amrani");
        when(employeRepository.findById(1L)).thenReturn(Optional.of(employe));
        when(contratRepository.save(any(Contrat.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ContratResponseDto resultat = service.createContrat(requeteValide());

        assertEquals("CDI", resultat.getType());
        assertEquals(1L, resultat.getEmployeId());
        assertEquals("Sara Amrani", resultat.getEmployeNomComplet());
        assertEquals(new BigDecimal("3000.00"), resultat.getSalaireBrut());
        assertNull(resultat.getDateFin());
    }

    @Test
    public void devraitRefuserUnTypeInvalide() {
        ContratRequestDto dto = requeteValide();
        dto.setType("FREELANCE");

        BadRequestException erreur = assertThrows(
                BadRequestException.class, () -> service.createContrat(dto));

        assertEquals("Le type doit être CDI, CDD ou STAGE.", erreur.getMessage());
    }

    @Test
    public void devraitRefuserUnSalaireNegatif() {
        ContratRequestDto dto = requeteValide();
        dto.setSalaireBrut(new BigDecimal("-100"));

        BadRequestException erreur = assertThrows(
                BadRequestException.class, () -> service.createContrat(dto));

        assertEquals("Le salaire brut doit être positif ou nul.", erreur.getMessage());
    }

    @Test
    public void devraitRefuserUneDateFinAvantLaDateDebut() {
        ContratRequestDto dto = requeteValide();
        dto.setDateFin(LocalDate.of(2026, 1, 3));

        BadRequestException erreur = assertThrows(
                BadRequestException.class, () -> service.createContrat(dto));

        assertEquals("La date de fin doit être après la date de début.",
                erreur.getMessage());
    }

    @Test
    public void devraitRefuserLaCreationSiLEmployeEstIntrouvable() {
        when(employeRepository.findById(9L)).thenReturn(Optional.empty());

        ContratRequestDto dto = requeteValide();
        dto.setEmployeId(9L);

        NotFoundException erreur = assertThrows(
                NotFoundException.class, () -> service.createContrat(dto));

        assertEquals("Employé introuvable.", erreur.getMessage());
    }

    @Test
    public void devraitListerTousLesContrats() {
        when(contratRepository.findAll()).thenReturn(List.of(
                new Contrat(), new Contrat(), new Contrat()));

        assertEquals(3, service.getAllContrats().size());
    }

    @Test
    public void devraitRetournerLHistoriqueDunEmployeExistant() {
        Employe employe = new Employe();
        employe.setId(1L);
        when(employeRepository.existsById(1L)).thenReturn(true);
        when(contratRepository.findByEmployeIdOrderByDateDebutDesc(1L))
                .thenReturn(List.of(new Contrat(), new Contrat()));

        assertEquals(2, service.getHistoriqueEmploye(1L).size());
    }

    @Test
    public void devraitRefuserLHistoriqueSiLEmployeEstIntrouvable() {
        when(employeRepository.existsById(9L)).thenReturn(false);

        NotFoundException erreur = assertThrows(
                NotFoundException.class, () -> service.getHistoriqueEmploye(9L));

        assertEquals("Employé introuvable.", erreur.getMessage());
    }

    @Test
    public void devraitTerminerUnContratActifAvecLaDateDuJour() {
        Contrat contrat = new Contrat();
        contrat.setId(1L);
        contrat.setType("CDI");
        contrat.setDateDebut(LocalDate.of(2026, 1, 5));
        when(contratRepository.findById(1L)).thenReturn(Optional.of(contrat));
        when(contratRepository.save(any(Contrat.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ContratResponseDto resultat = service.terminerContrat(1L);

        assertEquals(LocalDate.now(), resultat.getDateFin());
        verify(contratRepository).save(contrat);
    }

    @Test
    public void devraitRefuserDeTerminerUnContratDejaTermine() {
        Contrat contrat = new Contrat();
        contrat.setId(1L);
        contrat.setDateDebut(LocalDate.of(2026, 1, 5));
        contrat.setDateFin(LocalDate.of(2026, 6, 30));
        when(contratRepository.findById(1L)).thenReturn(Optional.of(contrat));

        ConflictException erreur = assertThrows(
                ConflictException.class, () -> service.terminerContrat(1L));

        assertEquals("Ce contrat est déjà terminé.", erreur.getMessage());
    }

    @Test
    public void devraitRetournerUneErreurSiLeContratEstIntrouvable() {
        when(contratRepository.findById(9L)).thenReturn(Optional.empty());

        NotFoundException erreur = assertThrows(
                NotFoundException.class, () -> service.terminerContrat(9L));

        assertEquals("Contrat introuvable : 9", erreur.getMessage());
    }
}
