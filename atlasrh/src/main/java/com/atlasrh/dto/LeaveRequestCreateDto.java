package com.atlasrh.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public class LeaveRequestCreateDto {

    @NotNull(message = "L'employé est obligatoire.")
    private Long employeId;

    @NotNull(message = "Le type de congé est obligatoire.")
    private Long typeCongeId;

    @NotNull(message = "La date de début est obligatoire.")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire.")
    private LocalDate dateFin;

    @Size(max = 500, message = "Le motif ne doit pas dépasser 500 caractères.")
    private String reason;

    public Long getEmployeId() {
        return employeId;
    }

    public void setEmployeId(Long employeId) {
        this.employeId = employeId;
    }

    public Long getTypeCongeId() {
        return typeCongeId;
    }

    public void setTypeCongeId(Long typeCongeId) {
        this.typeCongeId = typeCongeId;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
