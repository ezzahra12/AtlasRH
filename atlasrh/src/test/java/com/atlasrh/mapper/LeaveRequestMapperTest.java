package com.atlasrh.mapper;

import com.atlasrh.dto.LeaveRequestCreateDto;
import com.atlasrh.dto.LeaveRequestResponseDto;
import com.atlasrh.model.Employe;
import com.atlasrh.model.LeaveRequest;
import com.atlasrh.model.LeaveType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class LeaveRequestMapperTest {

    @Test
    public void devraitMapperUneRequeteVersUneEntite() {
        LeaveRequestCreateDto dto = new LeaveRequestCreateDto();
        dto.setDateDebut(LocalDate.of(2026, 11, 9));
        dto.setDateFin(LocalDate.of(2026, 11, 13));
        dto.setReason("Vacances annuelles");

        LeaveRequest demande = LeaveRequestMapper.toEntity(dto);

        assertEquals(LocalDate.of(2026, 11, 9), demande.getDateDebut());
        assertEquals(LocalDate.of(2026, 11, 13), demande.getDateFin());
        assertEquals("Vacances annuelles", demande.getReason());
    }

    @Test
    public void devraitMapperUneDemandeAvecEmployeEtTypeDeConge() {
        Employe employe = new Employe();
        employe.setId(1L);
        employe.setPrenom("Sara");
        employe.setNom("Amrani");

        LeaveType typeConge = new LeaveType();
        typeConge.setId(2L);
        typeConge.setNom("Congé annuel");

        LeaveRequest demande = new LeaveRequest();
        demande.setId(10L);
        demande.setDateDebut(LocalDate.of(2026, 11, 9));
        demande.setDateFin(LocalDate.of(2026, 11, 13));
        demande.setStatus("EN_ATTENTE");
        demande.setReason("Vacances annuelles");
        demande.setEmploye(employe);
        demande.setTypeConge(typeConge);

        LeaveRequestResponseDto dto = LeaveRequestMapper.toResponse(demande);

        assertEquals(10L, dto.getId());
        assertEquals(5, dto.getNbJoursOuvres());
        assertEquals("EN_ATTENTE", dto.getStatus());
        assertEquals(1L, dto.getEmployeId());
        assertEquals("Sara Amrani", dto.getEmployeNomComplet());
        assertEquals(2L, dto.getTypeCongeId());
        assertEquals("Congé annuel", dto.getTypeCongeNom());
    }

    @Test
    public void devraitCompterLesJoursOuvresSansLeWeekend() {
        LeaveRequest demande = new LeaveRequest();
        demande.setDateDebut(LocalDate.of(2026, 11, 9));
        demande.setDateFin(LocalDate.of(2026, 11, 15));

        LeaveRequestResponseDto dto = LeaveRequestMapper.toResponse(demande);

        assertEquals(5, dto.getNbJoursOuvres());
        assertNull(dto.getEmployeId());
        assertNull(dto.getTypeCongeId());
    }
}
