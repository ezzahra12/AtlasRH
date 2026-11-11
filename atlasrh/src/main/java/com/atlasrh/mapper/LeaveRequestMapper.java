package com.atlasrh.mapper;

import com.atlasrh.dto.LeaveRequestCreateDto;
import com.atlasrh.dto.LeaveRequestResponseDto;
import com.atlasrh.model.LeaveRequest;
import com.atlasrh.util.JoursOuvresUtil;

public class LeaveRequestMapper {

    private LeaveRequestMapper() {
    }

    public static LeaveRequest toEntity(LeaveRequestCreateDto dto) {
        LeaveRequest demande = new LeaveRequest();
        demande.setDateDebut(dto.getDateDebut());
        demande.setDateFin(dto.getDateFin());
        demande.setReason(dto.getReason());
        return demande;
    }

    public static LeaveRequestResponseDto toResponse(LeaveRequest demande) {
        LeaveRequestResponseDto dto = new LeaveRequestResponseDto();
        dto.setId(demande.getId());
        dto.setDateDebut(demande.getDateDebut());
        dto.setDateFin(demande.getDateFin());
        dto.setNbJoursOuvres(
                JoursOuvresUtil.calculer(demande.getDateDebut(), demande.getDateFin()));
        dto.setStatus(demande.getStatus());
        dto.setReason(demande.getReason());
        dto.setComment(demande.getComment());

        if (demande.getEmploye() != null) {
            dto.setEmployeId(demande.getEmploye().getId());
            dto.setEmployeNomComplet(EmployeMapper.nomComplet(demande.getEmploye()));
        }

        if (demande.getTypeConge() != null) {
            dto.setTypeCongeId(demande.getTypeConge().getId());
            dto.setTypeCongeNom(demande.getTypeConge().getNom());
        }

        return dto;
    }
}
