
package com.atlasrh.service;

import com.atlasrh.model.Contrat;
import com.atlasrh.model.Employe;
import com.atlasrh.repository.ContratRepository;
import com.atlasrh.repository.EmployeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ContratService {

    private final ContratRepository contratRepository;
    private final EmployeRepository employeRepository;

    public ContratService(
            ContratRepository contratRepository,
            EmployeRepository employeRepository) {
        this.contratRepository = contratRepository;
        this.employeRepository = employeRepository;
    }

    public List<Contrat> getAllContrats() {
        return contratRepository.findAll();
    }

    public Contrat getContratById(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Contrat introuvable : " + id));
    }

    public Contrat createContrat(Contrat contrat) {
        if (contrat.getType() == null ||
                !List.of("CDI", "CDD", "STAGE")
                        .contains(contrat.getType().toUpperCase())) {
            throw new RuntimeException(
                    "Le type doit être CDI, CDD ou STAGE.");
        }

        if (contrat.getDateDebut() == null) {
            throw new RuntimeException(
                    "La date de début est obligatoire.");
        }

        if (contrat.getSalaireBrut() == null ||
                contrat.getSalaireBrut().signum() < 0) {
            throw new RuntimeException(
                    "Le salaire brut doit être positif ou nul.");
        }

        if (contrat.getDateFin() != null &&
                contrat.getDateFin().isBefore(contrat.getDateDebut())) {
            throw new RuntimeException(
                    "La date de fin doit être après la date de début.");
        }

        if (contrat.getEmploye() == null ||
                contrat.getEmploye().getId() == null) {
            throw new RuntimeException(
                    "L'identifiant de l'employé est obligatoire.");
        }

        Employe employe = employeRepository
                .findById(contrat.getEmploye().getId())
                .orElseThrow(() ->
                        new RuntimeException("Employé introuvable."));

        contrat.setEmploye(employe);
        contrat.setType(contrat.getType().toUpperCase());

        return contratRepository.save(contrat);
    }

    public List<Contrat> getHistoriqueEmploye(Long employeId) {
        if (!employeRepository.existsById(employeId)) {
            throw new RuntimeException("Employé introuvable.");
        }

        return contratRepository
                .findByEmployeIdOrderByDateDebutDesc(employeId);
    }

    public Contrat terminerContrat(Long id) {
        Contrat contrat = getContratById(id);

        if (contrat.getDateFin() != null) {
            throw new RuntimeException(
                    "Ce contrat est déjà terminé.");
        }

        contrat.setDateFin(LocalDate.now());

        return contratRepository.save(contrat);
    }
}
