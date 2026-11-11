package com.atlasrh.controller;

import com.atlasrh.dto.AncienneteResponseDto;
import com.atlasrh.dto.EmployeRequestDto;
import com.atlasrh.dto.EmployeResponseDto;
import com.atlasrh.dto.SoldeResponseDto;
import com.atlasrh.service.EmployeService;
import com.atlasrh.service.LeaveRequestService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employes")
public class EmployeController {

    private final EmployeService employeService;
    private final LeaveRequestService leaveRequestService;

    public EmployeController(
            EmployeService employeService,
            LeaveRequestService leaveRequestService) {
        this.employeService = employeService;
        this.leaveRequestService = leaveRequestService;
    }

    @GetMapping
    public List<EmployeResponseDto> getAllEmployes() {
        return employeService.getAllEmployes();
    }

    @GetMapping("/{id}")
    public EmployeResponseDto getEmployeById(@PathVariable Long id) {
        return employeService.getEmployeById(id);
    }

    @PostMapping
    public EmployeResponseDto createEmploye(
            @Valid @RequestBody EmployeRequestDto dto) {
        return employeService.createEmploye(dto);
    }

    @PutMapping("/{id}")
    public EmployeResponseDto updateEmploye(
            @PathVariable Long id,
            @Valid @RequestBody EmployeRequestDto dto) {
        return employeService.updateEmploye(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteEmploye(@PathVariable Long id) {
        employeService.deleteEmploye(id);
    }

    @GetMapping("/departement/{departementId}")
    public List<EmployeResponseDto> getEmployesByDepartement(
            @PathVariable Long departementId) {
        return employeService.getEmployesByDepartement(departementId);
    }

    @GetMapping("/manager/{managerId}")
    public List<EmployeResponseDto> getEmployesByManager(
            @PathVariable Long managerId) {
        return employeService.getEmployesByManager(managerId);
    }

    @GetMapping("/{id}/soldes-conges")
    public List<SoldeResponseDto> getSoldesConges(@PathVariable Long id) {
        return leaveRequestService.getSoldesConges(id);
    }

    @GetMapping("/{id}/anciennete")
    public AncienneteResponseDto getAnciennete(@PathVariable Long id) {
        return employeService.getAnciennete(id);
    }
}
