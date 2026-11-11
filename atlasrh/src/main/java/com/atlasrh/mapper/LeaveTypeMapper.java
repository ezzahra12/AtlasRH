package com.atlasrh.mapper;

import com.atlasrh.dto.LeaveTypeRequestDto;
import com.atlasrh.dto.LeaveTypeResponseDto;
import com.atlasrh.model.LeaveType;

public class LeaveTypeMapper {

    private LeaveTypeMapper() {
    }

    public static LeaveType toEntity(LeaveTypeRequestDto dto) {
        LeaveType type = new LeaveType();
        updateEntity(type, dto);
        return type;
    }

    public static void updateEntity(LeaveType type, LeaveTypeRequestDto dto) {
        type.setNom(dto.getNom());
        type.setJoursParAn(dto.getJoursParAn());
    }

    public static LeaveTypeResponseDto toResponse(LeaveType type) {
        LeaveTypeResponseDto dto = new LeaveTypeResponseDto();
        dto.setId(type.getId());
        dto.setNom(type.getNom());
        dto.setJoursParAn(type.getJoursParAn());
        return dto;
    }
}
