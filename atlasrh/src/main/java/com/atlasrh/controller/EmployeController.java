
package com.atlasrh.controller;

import com.atlasrh.model.Employe;
import com.atlasrh.service.EmployeService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employes")
public class EmployeController {

    private final EmployeService employeService;

    public EmployeController(EmployeService employeService) {
        this.employeService = employeService;
    }

    @GetMapping
    public List<Employe> getAllEmployes() {
        return employeService.getAllEmployes();
    }

    @GetMapping("/{id}")
    public Employe getEmployeById(@PathVariable Long id) {
        return employeService.getEmployeById(id);
    }

    @PostMapping
    public Employe createEmploye(@RequestBody Employe employe) {
        return employeService.createEmploye(employe);
    }

    @PutMapping("/{id}")
    public Employe updateEmploye(
            @PathVariable Long id,
            @RequestBody Employe employe) {
        return employeService.updateEmploye(id, employe);
    }

    @DeleteMapping("/{id}")
    public void deleteEmploye(@PathVariable Long id) {
        employeService.deleteEmploye(id);
    }

    @GetMapping("/departement/{departementId}")
    public List<Employe> getEmployesByDepartement(
            @PathVariable Long departementId) {
        return employeService.getEmployesByDepartement(departementId);
    }

    @GetMapping("/manager/{managerId}")
    public List<Employe> getEmployesByManager(
            @PathVariable Long managerId) {
        return employeService.getEmployesByManager(managerId);
    }
}
