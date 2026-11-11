package com.atlasrh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class DepartementRequestDto {

    @NotBlank(message = "Le nom du département est obligatoire.")
    @Size(max = 100, message = "Le nom du département ne doit pas dépasser 100 caractères.")
    private String nom;

    @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères.")
    private String description;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
