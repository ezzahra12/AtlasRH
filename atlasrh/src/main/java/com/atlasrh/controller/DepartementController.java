package com.atlasrh.controller;

import com.atlasrh.dto.DepartementRequestDto;
import com.atlasrh.dto.DepartementResponseDto;
import com.atlasrh.service.DepartementService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departements")
public class DepartementController {

    private final DepartementService departementService;

    public DepartementController(DepartementService departementService) {
        this.departementService = departementService;
    }

    @GetMapping
    public List<DepartementResponseDto> getAllDepartements() {
        return departementService.getAllDepartements();
    }

    @PostMapping
    public DepartementResponseDto createDepartement(
            @Valid @RequestBody DepartementRequestDto dto) {
        return departementService.createDepartement(dto);
    }

    @PutMapping("/{id}")
    public DepartementResponseDto updateDepartement(
            @PathVariable Long id,
            @Valid @RequestBody DepartementRequestDto dto) {
        return departementService.updateDepartement(id, dto);
    }

    @DeleteMapping("/{id}")
    public void deleteDepartement(@PathVariable Long id) {
        departementService.deleteDepartement(id);
    }
}
