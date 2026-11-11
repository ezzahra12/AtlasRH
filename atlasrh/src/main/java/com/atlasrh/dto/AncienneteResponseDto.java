package com.atlasrh.dto;

import java.time.LocalDate;

public class AncienneteResponseDto {

    private Integer annees;
    private Integer mois;
    private LocalDate dateEmbauche;

    public Integer getAnnees() {
        return annees;
    }

    public void setAnnees(Integer annees) {
        this.annees = annees;
    }

    public Integer getMois() {
        return mois;
    }

    public void setMois(Integer mois) {
        this.mois = mois;
    }

    public LocalDate getDateEmbauche() {
        return dateEmbauche;
    }

    public void setDateEmbauche(LocalDate dateEmbauche) {
        this.dateEmbauche = dateEmbauche;
    }
}
