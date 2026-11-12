package com.atlasrh.model;

import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "department")
public class Departement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String nom;

    @Column(length = 500)
    private String description;
@OneToMany(mappedBy = "departement")
    private List<Employe> employes;


    public Departement() {
    }

    public Departement(String nom, String description) {
        this.nom = nom;
        this.description = description;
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

    public List<Employe> getEmployes() {
        return employes;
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
