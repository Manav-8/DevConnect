package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.service.DeveloperService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {
    private final DeveloperService service;
    public DeveloperController(DeveloperService service) { this.service = service; }

    @GetMapping public ResponseEntity<List<DeveloperResponseDTO>> getAll() { return ResponseEntity.ok(service.getAllDevelopers()); }
    @GetMapping("/{id}") public ResponseEntity<DeveloperResponseDTO> getById(@PathVariable Long id) { return ResponseEntity.ok(service.getDeveloperById(id)); }
    @GetMapping("/search") public ResponseEntity<List<DeveloperResponseDTO>> search(@RequestParam String skill) { return ResponseEntity.ok(service.getDevelopersBySkill(skill)); }
    @PostMapping public ResponseEntity<DeveloperResponseDTO> create(@Valid @RequestBody CreateDeveloperRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createDeveloper(request));
    }
    @PutMapping("/{id}") public ResponseEntity<DeveloperResponseDTO> replace(@PathVariable Long id, @Valid @RequestBody UpdateDeveloperRequestDTO request) {
        return ResponseEntity.ok(service.replaceDeveloper(id, request));
    }
    @PatchMapping("/{id}") public ResponseEntity<DeveloperResponseDTO> update(@PathVariable Long id, @RequestBody PatchDeveloperRequestDTO request) {
        return ResponseEntity.ok(service.updateDeveloper(id, request));
    }
}
