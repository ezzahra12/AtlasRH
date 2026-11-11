package com.atlasrh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public class LeaveTypeRequestDto {

    @NotBlank(message = "Le nom du type de congé est obligatoire.")
    @Size(max = 100, message = "Le nom ne doit pas dépasser 100 caractères.")
    private String nom;

    @NotNull(message = "Le nombre de jours par an est obligatoire.")
    @PositiveOrZero(message = "Le nombre de jours par an doit être positif ou nul.")
    private Integer joursParAn;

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
