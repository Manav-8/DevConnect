package com.devconnect.DevConnect.dto.developer;

import jakarta.validation.constraints.*;
import java.util.List;

public record UpdateDeveloperRequestDTO(
        @NotBlank @Size(min = 2, max = 100) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Pattern(regexp = "^\\+[1-9]\\d{6,14}$") String phoneNumber,
        @NotBlank @Size(max = 2000) String bio,
        String githubUrl,
        String linkedInUrl,
        @NotNull @Min(0) @Max(60) Double yearsOfExperience,
        List<Long> skillIds) { }
