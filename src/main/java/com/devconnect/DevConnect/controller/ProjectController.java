package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.service.ProjectService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService service;
    public ProjectController(ProjectService service) { this.service = service; }

    @GetMapping public ResponseEntity<List<ProjectResponseDTO>> getAll() { return ResponseEntity.ok(service.getAllProjects()); }
    @GetMapping("/{id}") public ResponseEntity<ProjectResponseDTO> getById(@PathVariable Long id) { return ResponseEntity.ok(service.getProjectById(id)); }
    @GetMapping("/search") public ResponseEntity<List<ProjectResponseDTO>> search(@RequestParam String skill) { return ResponseEntity.ok(service.getProjectsBySkill(skill)); }
    @GetMapping("/developers/{id}") public ResponseEntity<List<ProjectResponseDTO>> byDeveloper(@PathVariable Long id) { return ResponseEntity.ok(service.getProjectsByDeveloperId(id)); }
    @PostMapping public ResponseEntity<ProjectResponseDTO> create(@Valid @RequestBody CreateProjectRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createProject(request));
    }
    @PutMapping("/{id}") public ResponseEntity<ProjectResponseDTO> replace(@PathVariable Long id, @Valid @RequestBody UpdateProjectRequestDTO request) {
        return ResponseEntity.ok(service.replaceProject(id, request));
    }
    @PatchMapping("/{id}") public ResponseEntity<ProjectResponseDTO> update(@PathVariable Long id, @RequestBody PatchProjectRequestDTO request) {
        return ResponseEntity.ok(service.updateProject(id, request));
    }
}
