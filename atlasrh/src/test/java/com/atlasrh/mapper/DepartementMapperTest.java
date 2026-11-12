package com.atlasrh.mapper;

import com.atlasrh.dto.DepartementRequestDto;
import com.atlasrh.dto.DepartementResponseDto;
import com.atlasrh.model.Departement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DepartementMapperTest {

    @Test
    public void devraitMapperUneRequeteVersUneEntite() {
        DepartementRequestDto dto = new DepartementRequestDto();
        dto.setNom("Informatique");
        dto.setDescription("Développement et infrastructure");

        Departement departement = DepartementMapper.toEntity(dto);

        assertEquals("Informatique", departement.getNom());
        assertEquals("Développement et infrastructure",
                departement.getDescription());
    }

    @Test
    public void devraitMettreAJourUneEntiteExistante() {
        Departement departement = new Departement();
        departement.setNom("Ancien nom");

        DepartementRequestDto dto = new DepartementRequestDto();
        dto.setNom("Informatique");
        dto.setDescription("Développement et infrastructure");

        DepartementMapper.updateEntity(departement, dto);

        assertEquals("Informatique", departement.getNom());
        assertEquals("Développement et infrastructure",
                departement.getDescription());
    }

    @Test
    public void devraitMapperUneEntiteVersUneReponse() {
        Departement departement = new Departement();
        departement.setId(4L);
        departement.setNom("Informatique");
        departement.setDescription("Développement et infrastructure");

        DepartementResponseDto dto = DepartementMapper.toResponse(departement);

        assertEquals(4L, dto.getId());
        assertEquals("Informatique", dto.getNom());
        assertEquals("Développement et infrastructure", dto.getDescription());
    }
}
