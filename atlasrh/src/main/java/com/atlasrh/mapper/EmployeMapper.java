package com.atlasrh.mapper;

import com.atlasrh.dto.EmployeRequestDto;
import com.atlasrh.dto.EmployeResponseDto;
import com.atlasrh.model.Employe;

public class EmployeMapper {

    private EmployeMapper() {
    }

    public static String nomComplet(Employe employe) {
        if (employe == null) {
            return null;
        }
        return employe.getPrenom() + " " + employe.getNom();
    }

    public static Employe toEntity(EmployeRequestDto dto) {
        Employe employe = new Employe();
        updateEntity(employe, dto);
        return employe;
    }

    public static void updateEntity(Employe employe, EmployeRequestDto dto) {
        employe.setMatricule(dto.getMatricule());
        employe.setPrenom(dto.getPrenom());
        employe.setNom(dto.getNom());
        employe.setEmail(dto.getEmail());
        employe.setPoste(dto.getPoste());
        employe.setDateEmbauche(dto.getDateEmbauche());
    }

    public static EmployeResponseDto toResponse(Employe employe) {
        EmployeResponseDto dto = new EmployeResponseDto();
        dto.setId(employe.getId());
        dto.setMatricule(employe.getMatricule());
        dto.setPrenom(employe.getPrenom());
        dto.setNom(employe.getNom());
        dto.setEmail(employe.getEmail());
        dto.setPoste(employe.getPoste());
        dto.setDateEmbauche(employe.getDateEmbauche());

        if (employe.getDepartement() != null) {
            dto.setDepartementId(employe.getDepartement().getId());
            dto.setDepartementNom(employe.getDepartement().getNom());
        }

        if (employe.getManager() != null) {
            dto.setManagerId(employe.getManager().getId());
            dto.setManagerNomComplet(nomComplet(employe.getManager()));
        }

        return dto;
    }
}
