package com.atlasrh.controller;

import com.atlasrh.dto.DecisionRequestDto;
import com.atlasrh.dto.LeaveRequestCreateDto;
import com.atlasrh.dto.LeaveRequestResponseDto;
import com.atlasrh.dto.RefusRequestDto;
import com.atlasrh.service.LeaveRequestService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demandes-conges")
public class LeaveRequestController {

    private final LeaveRequestService service;

    public LeaveRequestController(LeaveRequestService service) {
        this.service = service;
    }

    @GetMapping
    public List<LeaveRequestResponseDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public LeaveRequestResponseDto getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public LeaveRequestResponseDto create(
            @Valid @RequestBody LeaveRequestCreateDto dto) {
        return service.create(dto);
    }

    @GetMapping("/employe/{employeId}")
    public List<LeaveRequestResponseDto> getByEmploye(
            @PathVariable Long employeId) {
        return service.getByEmploye(employeId);
    }

    @GetMapping("/statut/{status}")
    public List<LeaveRequestResponseDto> getByStatus(
            @PathVariable String status) {
        return service.getByStatus(status);
    }

    @GetMapping("/manager/{managerId}/en-attente")
    public List<LeaveRequestResponseDto> getDemandesEnAttenteParManager(
            @PathVariable Long managerId) {
        return service.getDemandesEnAttenteParManager(managerId);
    }

    @PatchMapping("/{id}/annuler")
    public LeaveRequestResponseDto annuler(@PathVariable Long id) {
        return service.annuler(id);
    }

    @PatchMapping("/{id}/accepter")
    public LeaveRequestResponseDto accepter(
            @PathVariable Long id,
            @Valid @RequestBody DecisionRequestDto decision) {
        return service.accepter(id, decision);
    }

    @PatchMapping("/{id}/refuser")
    public LeaveRequestResponseDto refuser(
            @PathVariable Long id,
            @Valid @RequestBody RefusRequestDto refus) {
        return service.refuser(id, refus);
    }

}
