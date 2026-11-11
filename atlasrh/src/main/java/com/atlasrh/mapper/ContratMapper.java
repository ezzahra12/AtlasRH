package com.atlasrh.mapper;

import com.atlasrh.dto.ContratRequestDto;
import com.atlasrh.dto.ContratResponseDto;
import com.atlasrh.model.Contrat;

public class ContratMapper {

    private ContratMapper() {
    }

    public static Contrat toEntity(ContratRequestDto dto) {
        Contrat contrat = new Contrat();
        contrat.setType(dto.getType());
        contrat.setDateDebut(dto.getDateDebut());
        contrat.setDateFin(dto.getDateFin());
        contrat.setSalaireBrut(dto.getSalaireBrut());
        return contrat;
    }

    public static ContratResponseDto toResponse(Contrat contrat) {
        ContratResponseDto dto = new ContratResponseDto();
        dto.setId(contrat.getId());
        dto.setType(contrat.getType());
        dto.setDateDebut(contrat.getDateDebut());
        dto.setDateFin(contrat.getDateFin());
        dto.setSalaireBrut(contrat.getSalaireBrut());

        if (contrat.getEmploye() != null) {
            dto.setEmployeId(contrat.getEmploye().getId());
            dto.setEmployeNomComplet(EmployeMapper.nomComplet(contrat.getEmploye()));
        }

        return dto;
    }
}
