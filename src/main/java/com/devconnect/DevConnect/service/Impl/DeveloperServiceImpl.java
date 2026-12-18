package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.*;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.InvalidRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository developers;
    private final SkillRepository skills;

    public DeveloperServiceImpl(DeveloperRepository developers, SkillRepository skills) {
        this.developers = developers;
        this.skills = skills;
    }

    @Override @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developers.findAll().stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long id) {
        return DeveloperResponseDTO.from(findDeveloper(id));
    }

    @Override @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developers.findDistinctBySkillName(skill.trim()).stream().map(DeveloperResponseDTO::from).toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (developers.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber()))
            throw new ConflictException("Email or phone number is already in use.");
        Developer developer = new Developer();
        apply(developer, request.getName(), request.getEmail(), request.getPhoneNumber(), request.getBio(),
                request.getGithubUrl(), request.getLinkedInUrl(), request.getYearsOfExperience(), request.getSkillIds());
        return DeveloperResponseDTO.from(developers.save(developer));
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(Long id, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(id);
        checkUnique(id, request.email(), request.phoneNumber());
        apply(developer, request.name(), request.email(), request.phoneNumber(), request.bio(), request.githubUrl(),
                request.linkedInUrl(), request.yearsOfExperience(), request.skillIds());
        return DeveloperResponseDTO.from(developers.save(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(id);
        Map<String, Object> fields = request.getFields();
        Set<String> allowed = Set.of("name", "email", "phoneNumber", "bio", "githubUrl", "linkedInUrl", "yearsOfExperience", "skillIds");
        for (String key : fields.keySet()) if (!allowed.contains(key)) throw new InvalidRequestException("Unsupported developer field: " + key);
        String email = value(fields, "email", developer.getEmail());
        String phone = value(fields, "phoneNumber", developer.getPhoneNumber());
        checkUnique(id, email, phone);
        if (fields.containsKey("name")) developer.setName(requiredText(fields, "name"));
        if (fields.containsKey("email")) developer.setEmail(requiredText(fields, "email"));
        if (fields.containsKey("phoneNumber")) developer.setPhoneNumber(requiredText(fields, "phoneNumber"));
        if (fields.containsKey("bio")) developer.setBio(requiredText(fields, "bio"));
        if (fields.containsKey("githubUrl")) developer.setGitHubURL(nullableText(fields, "githubUrl"));
        if (fields.containsKey("linkedInUrl")) developer.setLinkedInURL(nullableText(fields, "linkedInUrl"));
        if (fields.containsKey("yearsOfExperience")) {
            Object v = fields.get("yearsOfExperience");
            if (!(v instanceof Number n) || n.doubleValue() < 0 || n.doubleValue() > 60) throw new InvalidRequestException("yearsOfExperience must be between 0 and 60.");
            developer.setYearsOfExperience(n.doubleValue());
        }
        if (fields.containsKey("skillIds")) developer.setSkills(loadSkills(skillIds(fields.get("skillIds"))));
        return DeveloperResponseDTO.from(developers.save(developer));
    }

    private void apply(Developer d, String name, String email, String phone, String bio, String github,
                       String linkedin, Double experience, List<Long> skillIds) {
        d.setName(name); d.setEmail(email); d.setPhoneNumber(phone); d.setBio(bio);
        d.setGitHubURL(github); d.setLinkedInURL(linkedin); d.setYearsOfExperience(experience);
        d.setSkills(loadSkills(skillIds));
    }

    private List<Skill> loadSkills(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        List<Skill> found = skills.findAllById(ids);
        if (found.size() != ids.stream().distinct().count()) throw new ResourceNotFoundException("Skill", "id", ids);
        return found;
    }

    private Developer findDeveloper(Long id) {
        return developers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }
    private void checkUnique(Long id, String email, String phone) {
        if (developers.existsByEmailAndDeveloperIdNot(email, id) || developers.existsByPhoneNumberAndDeveloperIdNot(phone, id))
            throw new ConflictException("Email or phone number is already in use.");
    }
    private String value(Map<String,Object> map, String key, String fallback) {
        return map.containsKey(key) ? requiredText(map, key) : fallback;
    }
    private String requiredText(Map<String,Object> map, String key) {
        Object v = map.get(key);
        if (!(v instanceof String s) || s.isBlank()) throw new InvalidRequestException(key + " must be a nonblank string.");
        return s;
    }
    private String nullableText(Map<String,Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return null;
        if (!(v instanceof String s)) throw new InvalidRequestException(key + " must be a string or null.");
        return s;
    }
    private List<Long> skillIds(Object value) {
        if (value == null) throw new InvalidRequestException("skillIds cannot be null; use an empty array to clear skills.");
        if (!(value instanceof List<?> list)) throw new InvalidRequestException("skillIds must be an array of IDs.");
        try { return list.stream().map(v -> ((Number) v).longValue()).toList(); }
        catch (RuntimeException ex) { throw new InvalidRequestException("skillIds must contain numeric IDs."); }
    }
}
