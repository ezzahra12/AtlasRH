package com.atlasrh.mapper;

import com.atlasrh.dto.ContratRequestDto;
import com.atlasrh.dto.ContratResponseDto;
import com.atlasrh.model.Contrat;
import com.atlasrh.model.Employe;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ContratMapperTest {

    @Test
    public void devraitMapperUneRequeteVersUneEntite() {
        ContratRequestDto dto = new ContratRequestDto();
        dto.setType("CDI");
        dto.setDateDebut(LocalDate.of(2026, 1, 5));
        dto.setDateFin(LocalDate.of(2026, 12, 31));
        dto.setSalaireBrut(new BigDecimal("3000.00"));

        Contrat contrat = ContratMapper.toEntity(dto);

        assertEquals("CDI", contrat.getType());
        assertEquals(LocalDate.of(2026, 1, 5), contrat.getDateDebut());
        assertEquals(LocalDate.of(2026, 12, 31), contrat.getDateFin());
        assertEquals(new BigDecimal("3000.00"), contrat.getSalaireBrut());
    }

    @Test
    public void devraitMapperUnContratAvecSonEmploye() {
        Employe employe = new Employe();
        employe.setId(1L);
        employe.setPrenom("Sara");
        employe.setNom("Amrani");

        Contrat contrat = new Contrat();
        contrat.setId(5L);
        contrat.setType("CDI");
        contrat.setDateDebut(LocalDate.of(2026, 1, 5));
        contrat.setSalaireBrut(new BigDecimal("3000.00"));
        contrat.setEmploye(employe);

        ContratResponseDto dto = ContratMapper.toResponse(contrat);

        assertEquals(5L, dto.getId());
        assertEquals("CDI", dto.getType());
        assertEquals(1L, dto.getEmployeId());
        assertEquals("Sara Amrani", dto.getEmployeNomComplet());
    }

    @Test
    public void devraitMapperUnContratSansEmploye() {
        Contrat contrat = new Contrat();
        contrat.setId(6L);
        contrat.setType("STAGE");

        ContratResponseDto dto = ContratMapper.toResponse(contrat);

        assertEquals(6L, dto.getId());
        assertEquals("STAGE", dto.getType());
        assertNull(dto.getEmployeId());
        assertNull(dto.getEmployeNomComplet());
    }
}
