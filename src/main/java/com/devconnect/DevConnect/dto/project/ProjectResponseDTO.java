package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.Project;
import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponseDTO(Long id, String projectTitle, String description,
                                Long ownerId, String ownerName, String githubUrl,
                                List<String> techStack, LocalDateTime createdAt) {
    public static ProjectResponseDTO from(Project project) {
        return new ProjectResponseDTO(project.getProjectId(), project.getProjectTitle(),
                project.getDescription(), project.getOwner().getDeveloperId(), project.getOwner().getName(),
                project.getGithubUrl(), project.getTechStack() == null ? List.of() :
                project.getTechStack().stream().map(skill -> skill.getName()).sorted().toList(),
                project.getCreatedAt());
    }
}
