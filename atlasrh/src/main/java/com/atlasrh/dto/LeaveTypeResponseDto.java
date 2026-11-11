package com.atlasrh.dto;

public class LeaveTypeResponseDto {

    private Long id;
    private String nom;
    private Integer joursParAn;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Integer getJoursParAn() {
        return joursParAn;
    }

    public void setJoursParAn(Integer joursParAn) {
        this.joursParAn = joursParAn;
    }
}
