package com.atlasrh.mapper;

import com.atlasrh.dto.LeaveTypeRequestDto;
import com.atlasrh.dto.LeaveTypeResponseDto;
import com.atlasrh.model.LeaveType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LeaveTypeMapperTest {

    @Test
    public void devraitMapperUneRequeteVersUneEntite() {
        LeaveTypeRequestDto dto = new LeaveTypeRequestDto();
        dto.setNom("Congé annuel");
        dto.setJoursParAn(25);

        LeaveType type = LeaveTypeMapper.toEntity(dto);

        assertEquals("Congé annuel", type.getNom());
        assertEquals(25, type.getJoursParAn());
    }

    @Test
    public void devraitMettreAJourUneEntiteExistante() {
        LeaveType type = new LeaveType();
        type.setNom("Ancien nom");
        type.setJoursParAn(20);

        LeaveTypeRequestDto dto = new LeaveTypeRequestDto();
        dto.setNom("Congé annuel");
        dto.setJoursParAn(25);

        LeaveTypeMapper.updateEntity(type, dto);

        assertEquals("Congé annuel", type.getNom());
        assertEquals(25, type.getJoursParAn());
    }

    @Test
    public void devraitMapperUneEntiteVersUneReponse() {
        LeaveType type = new LeaveType();
        type.setId(2L);
        type.setNom("Congé annuel");
        type.setJoursParAn(25);

        LeaveTypeResponseDto dto = LeaveTypeMapper.toResponse(type);

        assertEquals(2L, dto.getId());
        assertEquals("Congé annuel", dto.getNom());
        assertEquals(25, dto.getJoursParAn());
    }
}
