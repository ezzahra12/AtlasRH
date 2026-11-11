package com.atlasrh.dto;

public class SoldeResponseDto {

    private Long typeCongeId;
    private String typeCongeNom;
    private Integer joursParAn;
    private Long joursUtilises;
    private Long joursRestants;
    private Integer annee;

    public Long getTypeCongeId() {
        return typeCongeId;
    }

    public void setTypeCongeId(Long typeCongeId) {
        this.typeCongeId = typeCongeId;
    }

    public String getTypeCongeNom() {
        return typeCongeNom;
    }

    public void setTypeCongeNom(String typeCongeNom) {
        this.typeCongeNom = typeCongeNom;
    }

    public Integer getJoursParAn() {
        return joursParAn;
    }

    public void setJoursParAn(Integer joursParAn) {
        this.joursParAn = joursParAn;
    }

    public Long getJoursUtilises() {
        return joursUtilises;
    }

    public void setJoursUtilises(Long joursUtilises) {
        this.joursUtilises = joursUtilises;
    }

    public Long getJoursRestants() {
        return joursRestants;
    }

    public void setJoursRestants(Long joursRestants) {
        this.joursRestants = joursRestants;
    }

    public Integer getAnnee() {
        return annee;
    }

    public void setAnnee(Integer annee) {
        this.annee = annee;
    }
}
