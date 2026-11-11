package com.atlasrh.controller;

import com.atlasrh.dto.LeaveTypeRequestDto;
import com.atlasrh.dto.LeaveTypeResponseDto;
import com.atlasrh.service.LeaveTypeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/types-conges")
public class LeaveTypeController {

    private final LeaveTypeService service;

    public LeaveTypeController(LeaveTypeService service) {
        this.service = service;
    }

    @GetMapping
    public List<LeaveTypeResponseDto> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public LeaveTypeResponseDto getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    public LeaveTypeResponseDto create(
            @Valid @RequestBody LeaveTypeRequestDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public LeaveTypeResponseDto update(
            @PathVariable Long id,
            @Valid @RequestBody LeaveTypeRequestDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
