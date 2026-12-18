package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.*;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository projects;
    private final DeveloperRepository developers;
    private final SkillRepository skills;

    public ProjectServiceImpl(ProjectRepository projects, DeveloperRepository developers, SkillRepository skills) {
        this.projects = projects; this.developers = developers; this.skills = skills;
    }

    @Override @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() { return projects.findAll().stream().map(ProjectResponseDTO::from).toList(); }
    @Override @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long id) { return ProjectResponseDTO.from(findProject(id)); }
    @Override @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projects.findDistinctByTechStackSkillName(skill.trim()).stream().map(ProjectResponseDTO::from).toList();
    }
    @Override @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developers.existsById(id)) throw new ResourceNotFoundException("Developer", "id", id);
        return projects.findDistinctByDeveloperId(id).stream().map(ProjectResponseDTO::from).toList();
    }
    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Project project = new Project();
        apply(project, request.projectTitle(), request.description(), request.ownerId(), request.githubUrl(), request.techStackSkillIds());
        return ProjectResponseDTO.from(projects.save(project));
    }
    @Override
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = findProject(id);
        apply(project, request.projectTitle(), request.description(), request.ownerId(), request.githubUrl(), request.techStackSkillIds());
        return ProjectResponseDTO.from(projects.save(project));
    }
    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);
        Map<String,Object> fields = request.getFields();
        Set<String> allowed = Set.of("projectTitle", "description", "ownerId", "githubUrl", "techStackSkillIds");
        for (String key : fields.keySet()) if (!allowed.contains(key)) throw new InvalidRequestException("Unsupported project field: " + key);
        if (fields.containsKey("projectTitle")) project.setProjectTitle(requiredText(fields, "projectTitle"));
        if (fields.containsKey("description")) project.setDescription(requiredText(fields, "description"));
        if (fields.containsKey("ownerId")) project.setOwner(findDeveloper(number(fields.get("ownerId"), "ownerId")));
        if (fields.containsKey("githubUrl")) project.setGithubUrl(nullableText(fields, "githubUrl"));
        if (fields.containsKey("techStackSkillIds")) project.setTechStack(loadSkills(skillIds(fields.get("techStackSkillIds"))));
        return ProjectResponseDTO.from(projects.save(project));
    }

    private void apply(Project p, String title, String description, Long ownerId, String github, List<Long> skillIds) {
        p.setProjectTitle(title); p.setDescription(description); p.setOwner(findDeveloper(ownerId));
        p.setGithubUrl(github); p.setTechStack(loadSkills(skillIds));
    }
    private Project findProject(Long id) {
        return projects.findById(id).orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }
    private Developer findDeveloper(Long id) {
        return developers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }
    private List<Skill> loadSkills(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        List<Skill> found = skills.findAllById(ids);
        if (found.size() != ids.stream().distinct().count()) throw new ResourceNotFoundException("Skill", "id", ids);
        return found;
    }
    private String requiredText(Map<String,Object> m, String key) {
        Object v=m.get(key); if (!(v instanceof String s) || s.isBlank()) throw new InvalidRequestException(key+" must be a nonblank string."); return s;
    }
    private String nullableText(Map<String,Object> m, String key) {
        Object v=m.get(key); if(v==null) return null; if(!(v instanceof String s)) throw new InvalidRequestException(key+" must be a string or null."); return s;
    }
    private Long number(Object v, String key) {
        if (!(v instanceof Number n) || n.longValue() < 1) throw new InvalidRequestException(key+" must be a positive ID."); return n.longValue();
    }
    private List<Long> skillIds(Object value) {
        if (value == null) throw new InvalidRequestException("techStackSkillIds cannot be null; use an empty array to clear skills.");
        if (!(value instanceof List<?> list)) throw new InvalidRequestException("techStackSkillIds must be an array of IDs.");
        try { return list.stream().map(v -> ((Number)v).longValue()).toList(); }
        catch (RuntimeException ex) { throw new InvalidRequestException("techStackSkillIds must contain numeric IDs."); }
    }
}
