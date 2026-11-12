package com.atlasrh.controller;

import com.atlasrh.dto.ContratRequestDto;
import com.atlasrh.dto.ContratResponseDto;
import com.atlasrh.service.ContratService;
import jakarta.validation.Valid;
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
    public List<ContratResponseDto> getAllContrats() {
        return contratService.getAllContrats();
    }

    @GetMapping("/{id}")
    public ContratResponseDto getContratById(@PathVariable Long id) {
        return contratService.getContratById(id);
    }

    @PostMapping
    public ContratResponseDto createContrat(
            @Valid @RequestBody ContratRequestDto dto) {
        return contratService.createContrat(dto);
    }

    @GetMapping("/employe/{employeId}")
    public List<ContratResponseDto> getHistoriqueEmploye(
            @PathVariable Long employeId) {
        return contratService.getHistoriqueEmploye(employeId);
    }

    @PatchMapping("/{id}/terminer")
    public ContratResponseDto terminerContrat(@PathVariable Long id) {
        return contratService.terminerContrat(id);
    }
}
