package com.atlasrh.service;

import com.atlasrh.dto.DepartementRequestDto;
import com.atlasrh.dto.DepartementResponseDto;
import com.atlasrh.exception.NotFoundException;
import com.atlasrh.model.Departement;
import com.atlasrh.repository.DepartementRepository;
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
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DepartementServiceTest {

    @Mock
    private DepartementRepository repository;

    @InjectMocks
    private DepartementService service;

    private DepartementRequestDto requeteValide() {
        DepartementRequestDto dto = new DepartementRequestDto();
        dto.setNom("Informatique");
        dto.setDescription("Développement et infrastructure");
        return dto;
    }

    @Test
    public void devraitListerTousLesDepartements() {
        when(repository.findAll()).thenReturn(List.of(
                new Departement(), new Departement()));

        assertEquals(2, service.getAllDepartements().size());
    }

    @Test
    public void devraitCreerUnDepartement() {
        when(repository.save(any(Departement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DepartementResponseDto resultat = service.createDepartement(requeteValide());

        assertEquals("Informatique", resultat.getNom());
        assertEquals("Développement et infrastructure",
                resultat.getDescription());
    }

    @Test
    public void devraitMettreAJourUnDepartement() {
        Departement existant = new Departement();
        existant.setId(1L);
        existant.setNom("Ancien nom");
        when(repository.findById(1L)).thenReturn(Optional.of(existant));
        when(repository.save(any(Departement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DepartementResponseDto resultat =
                service.updateDepartement(1L, requeteValide());

        assertEquals(1L, resultat.getId());
        assertEquals("Informatique", resultat.getNom());
    }

    @Test
    public void devraitRetournerUneErreurSiLeDepartementEstIntrouvable() {
        when(repository.findById(9L)).thenReturn(Optional.empty());

        NotFoundException erreur = assertThrows(
                NotFoundException.class,
                () -> service.updateDepartement(9L, requeteValide()));

        assertEquals("Département introuvable : 9", erreur.getMessage());
    }

    @Test
    public void devraitSupprimerUnDepartementExistant() {
        when(repository.existsById(1L)).thenReturn(true);

        service.deleteDepartement(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    public void devraitRefuserLaSuppressionSiLeDepartementEstIntrouvable() {
        when(repository.existsById(9L)).thenReturn(false);

        NotFoundException erreur = assertThrows(
                NotFoundException.class, () -> service.deleteDepartement(9L));

        assertEquals("Département introuvable : 9", erreur.getMessage());
    }
}
