package com.atlasrh.mapper;

import com.atlasrh.dto.DepartementRequestDto;
import com.atlasrh.dto.DepartementResponseDto;
import com.atlasrh.model.Departement;

public class DepartementMapper {

    private DepartementMapper() {
    }

    public static Departement toEntity(DepartementRequestDto dto) {
        Departement departement = new Departement();
        updateEntity(departement, dto);
        return departement;
    }

    public static void updateEntity(Departement departement, DepartementRequestDto dto) {
        departement.setNom(dto.getNom());
        departement.setDescription(dto.getDescription());
    }

    public static DepartementResponseDto toResponse(Departement departement) {
        DepartementResponseDto dto = new DepartementResponseDto();
        dto.setId(departement.getId());
        dto.setNom(departement.getNom());
        dto.setDescription(departement.getDescription());
        return dto;
    }
}
