package com.atlasrh.service;

import com.atlasrh.model.Departement;
import com.atlasrh.model.Employe;
import com.atlasrh.repository.DepartementRepository;
import com.atlasrh.repository.EmployeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeService {

    private final EmployeRepository employeRepository;
    private final DepartementRepository departementRepository;

    public EmployeService(
            EmployeRepository employeRepository,
            DepartementRepository departementRepository) {
        this.employeRepository = employeRepository;
        this.departementRepository = departementRepository;
    }

    public List<Employe> getAllEmployes() {
        return employeRepository.findAll();
    }

    public Employe getEmployeById(Long id) {
        return employeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Employé introuvable : " + id));
    }

    public Employe createEmploye(Employe employe) {
        if (employeRepository.findByMatricule(employe.getMatricule()).isPresent()) {
            throw new RuntimeException("Ce matricule existe déjà.");
        }

        if (employeRepository.findByEmail(employe.getEmail()).isPresent()) {
            throw new RuntimeException("Cet email existe déjà.");
        }

        Long departementId = employe.getDepartement().getId();

        Departement departement = departementRepository.findById(departementId)
                .orElseThrow(() ->
                        new RuntimeException("Département introuvable : " + departementId));

        employe.setDepartement(departement);

        if (employe.getManager() != null && employe.getManager().getId() != null) {
            Employe manager = getEmployeById(employe.getManager().getId());
            employe.setManager(manager);
        } else {
            employe.setManager(null);
        }

        return employeRepository.save(employe);
    }

    public Employe updateEmploye(Long id, Employe employe) {
        Employe existing = getEmployeById(id);

        employeRepository.findByMatricule(employe.getMatricule())
                .filter(e -> !e.getId().equals(id))
                .ifPresent(e -> {
                    throw new RuntimeException("Ce matricule existe déjà.");
                });

        employeRepository.findByEmail(employe.getEmail())
                .filter(e -> !e.getId().equals(id))
                .ifPresent(e -> {
                    throw new RuntimeException("Cet email existe déjà.");
                });

        existing.setMatricule(employe.getMatricule());
        existing.setNom(employe.getNom());
        existing.setPrenom(employe.getPrenom());
        existing.setEmail(employe.getEmail());
        existing.setPoste(employe.getPoste());
        existing.setDateEmbauche(employe.getDateEmbauche());

        Long departementId = employe.getDepartement().getId();

        Departement departement = departementRepository.findById(departementId)
                .orElseThrow(() ->
                        new RuntimeException("Département introuvable : " + departementId));

        existing.setDepartement(departement);

        if (employe.getManager() != null && employe.getManager().getId() != null) {
            if (employe.getManager().getId().equals(id)) {
                throw new RuntimeException("Un employé ne peut pas être son propre manager.");
            }

            existing.setManager(getEmployeById(employe.getManager().getId()));
        } else {
            existing.setManager(null);
        }

        return employeRepository.save(existing);
    }

    public void deleteEmploye(Long id) {
        Employe employe = getEmployeById(id);
        employeRepository.delete(employe);
    }

    public List<Employe> getEmployesByDepartement(Long departementId) {
        return employeRepository.findByDepartementId(departementId);
    }

    public List<Employe> getEmployesByManager(Long managerId) {
        return employeRepository.findByManagerId(managerId);
    }
}
