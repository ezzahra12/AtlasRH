package com.atlasrh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RefusRequestDto {

    @NotNull(message = "L'identifiant du manager est obligatoire.")
    private Long managerId;

    @NotBlank(message = "Un commentaire est obligatoire pour refuser une demande.")
    @Size(max = 500, message = "Le commentaire ne doit pas dépasser 500 caractères.")
    private String comment;

    public Long getManagerId() {
        return managerId;
    }

    public void setManagerId(Long managerId) {
        this.managerId = managerId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}
