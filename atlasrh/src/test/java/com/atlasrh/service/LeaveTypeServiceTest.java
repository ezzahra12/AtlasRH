package com.atlasrh.service;

import com.atlasrh.dto.LeaveTypeRequestDto;
import com.atlasrh.dto.LeaveTypeResponseDto;
import com.atlasrh.exception.BadRequestException;
import com.atlasrh.exception.ConflictException;
import com.atlasrh.exception.NotFoundException;
import com.atlasrh.model.LeaveType;
import com.atlasrh.repository.LeaveTypeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
public class LeaveTypeServiceTest {

    @Mock
    private LeaveTypeRepository repository;

    @InjectMocks
    private LeaveTypeService service;

    private LeaveTypeRequestDto requeteValide() {
        LeaveTypeRequestDto dto = new LeaveTypeRequestDto();
        dto.setNom("Congé sans solde");
        dto.setJoursParAn(0);
        return dto;
    }

    @Test
    public void devraitCreerUnTypeDeConge() {
        when(repository.existsByNom("Congé sans solde")).thenReturn(false);
        when(repository.save(any(LeaveType.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveTypeResponseDto resultat = service.create(requeteValide());

        assertEquals("Congé sans solde", resultat.getNom());
        assertEquals(0, resultat.getJoursParAn());
    }

    @Test
    public void devraitRefuserUnNomVide() {
        LeaveTypeRequestDto dto = requeteValide();
        dto.setNom("   ");

        BadRequestException erreur = assertThrows(
                BadRequestException.class, () -> service.create(dto));

        assertEquals("Le nom est obligatoire.", erreur.getMessage());
    }

    @Test
    public void devraitRefuserDesJoursNegatifs() {
        LeaveTypeRequestDto dto = requeteValide();
        dto.setJoursParAn(-5);

        BadRequestException erreur = assertThrows(
                BadRequestException.class, () -> service.create(dto));

        assertEquals("Le nombre de jours doit être positif ou nul.",
                erreur.getMessage());
    }

    @Test
    public void devraitRefuserUnDoublonDeNom() {
        when(repository.existsByNom("Congé sans solde")).thenReturn(true);

        ConflictException erreur = assertThrows(
                ConflictException.class, () -> service.create(requeteValide()));

        assertEquals("Ce type de congé existe déjà.", erreur.getMessage());
    }

    @Test
    public void devraitMettreAJourUnTypeDeConge() {
        LeaveType existant = new LeaveType();
        existant.setId(1L);
        existant.setNom("Ancien nom");
        existant.setJoursParAn(20);
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.findByNom("Congé sans solde")).thenReturn(Optional.empty());
        when(repository.save(any(LeaveType.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveTypeResponseDto resultat = service.update(1L, requeteValide());

        assertEquals(1L, resultat.getId());
        assertEquals("Congé sans solde", resultat.getNom());
        assertEquals(0, resultat.getJoursParAn());
    }

    @Test
    public void devraitRefuserLaMiseAJourSiUnAutreTypePorteCeNom() {
        LeaveType existant = new LeaveType();
        existant.setId(1L);
        existant.setNom("Ancien nom");
        when(repository.findById(1L)).thenReturn(Optional.of(existant));

        LeaveType autreType = new LeaveType();
        autreType.setId(2L);
        autreType.setNom("Congé sans solde");
        when(repository.findByNom("Congé sans solde"))
                .thenReturn(Optional.of(autreType));

        ConflictException erreur = assertThrows(
                ConflictException.class, () -> service.update(1L, requeteValide()));

        assertEquals("Ce type de congé existe déjà.", erreur.getMessage());
    }

    @Test
    public void devraitRetournerUneErreurSiLeTypeEstIntrouvable() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        NotFoundException erreur = assertThrows(
                NotFoundException.class, () -> service.getById(9L));

        assertEquals("Type de congé introuvable : 9", erreur.getMessage());
    }

    @Test
    public void devraitListerTousLesTypesDeConges() {
        when(repository.findAll()).thenReturn(List.of(new LeaveType(), new LeaveType()));

        assertEquals(2, service.getAll().size());
    }

    @Test
    void deletesExistingLeaveType() {

        LeaveType type = new LeaveType();
        type.setId(2L);
        when(repository.findById(2L)).thenReturn(Optional.of(type));


        service.delete(2L);


        verify(repository).delete(type);
    }

    @Test
    void rejectsNegativeQuotaOnUpdateWithoutSaving() {
        // Given
        LeaveType existing = new LeaveType();
        existing.setId(2L);
        when(repository.findById(2L)).thenReturn(Optional.of(existing));
        LeaveTypeRequestDto request = requeteValide();
        request.setJoursParAn(-1);


        var error = assertThrows(BadRequestException.class, () -> service.update(2L, request));
        assertEquals("Le nombre de jours doit être positif ou nul.", error.getMessage());
        verify(repository, never()).save(any());
    }
}
