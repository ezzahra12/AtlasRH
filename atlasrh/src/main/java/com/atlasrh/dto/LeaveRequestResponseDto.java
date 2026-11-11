package com.atlasrh.dto;

import java.time.LocalDate;

public class LeaveRequestResponseDto {

    private Long id;
    private Long employeId;
    private String employeNomComplet;
    private Long typeCongeId;
    private String typeCongeNom;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Long nbJoursOuvres;
    private String status;
    private String reason;
    private String comment;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEmployeId() {
        return employeId;
    }

    public void setEmployeId(Long employeId) {
        this.employeId = employeId;
    }

    public String getEmployeNomComplet() {
        return employeNomComplet;
    }

    public void setEmployeNomComplet(String employeNomComplet) {
        this.employeNomComplet = employeNomComplet;
    }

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

    public Long getNbJoursOuvres() {
        return nbJoursOuvres;
    }

    public void setNbJoursOuvres(Long nbJoursOuvres) {
        this.nbJoursOuvres = nbJoursOuvres;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
