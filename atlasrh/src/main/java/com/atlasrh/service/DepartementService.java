
package com.atlasrh.service;

import com.atlasrh.model.Departement;
import com.atlasrh.repository.DepartementRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartementService {

    private final DepartementRepository repository;

    public DepartementService(DepartementRepository repository) {
        this.repository = repository;
    }

    public List<Departement> getAllDepartements() {
        return repository.findAll();
    }

    public Departement createDepartement(Departement departement) {
        return repository.save(departement);
    }

    public Departement updateDepartement(Long id, Departement departement) {
        Departement existing = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Département introuvable : " + id));

        existing.setNom(departement.getNom());
        existing.setDescription(departement.getDescription());

        return repository.save(existing);
    }

    public void deleteDepartement(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Département introuvable : " + id);
        }

        repository.deleteById(id);
    }
}
