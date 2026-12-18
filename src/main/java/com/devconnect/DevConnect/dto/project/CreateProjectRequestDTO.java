package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CreateProjectRequestDTO(
        @NotBlank @Size(max = 150) String projectTitle,
        @NotBlank @Size(max = 5000) String description,
        @NotNull Long ownerId,
        String githubUrl,
        List<Long> techStackSkillIds) { }
