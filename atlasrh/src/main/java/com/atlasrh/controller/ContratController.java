
package com.atlasrh.controller;

import com.atlasrh.model.Contrat;
import com.atlasrh.service.ContratService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contrats")
public class ContratController {

    private final ContratService contratService;

    public ContratController(ContratService contratService) {
        this.contratService = contratService;
    }

    @GetMapping
    public List<Contrat> getAllContrats() {
        return contratService.getAllContrats();
    }

    @GetMapping("/{id}")
    public Contrat getContratById(@PathVariable Long id) {
        return contratService.getContratById(id);
    }

    @PostMapping
    public Contrat createContrat(@RequestBody Contrat contrat) {
        return contratService.createContrat(contrat);
    }

    @GetMapping("/employe/{employeId}")
    public List<Contrat> getHistoriqueEmploye(
            @PathVariable Long employeId) {
        return contratService.getHistoriqueEmploye(employeId);
    }

    @PatchMapping("/{id}/terminer")
    public Contrat terminerContrat(@PathVariable Long id) {
        return contratService.terminerContrat(id);
    }
}
