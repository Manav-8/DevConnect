package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.*;
import java.util.List;

public interface DeveloperService {
    List<DeveloperResponseDTO> getAllDevelopers();
    DeveloperResponseDTO getDeveloperById(Long developerId);
    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);
    DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request);
    DeveloperResponseDTO replaceDeveloper(Long id, UpdateDeveloperRequestDTO request);
    DeveloperResponseDTO updateDeveloper(Long id, PatchDeveloperRequestDTO request);
}
