
package com.atlasrh.model;

import jakarta.persistence.*;

@Entity
@Table(name = "leave_type")
public class LeaveType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String nom;

    @Column(name = "days_per_year", nullable = false)
    private Integer joursParAn;

    public LeaveType() {
    }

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
