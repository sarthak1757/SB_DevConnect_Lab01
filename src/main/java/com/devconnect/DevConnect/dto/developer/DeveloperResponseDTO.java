package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the API returns for a developer (single object or each item of a list).
 * Skills are flattened to names; projects are not included (use
 * GET /api/v1/projects/developer/{id}) so there is no recursive JSON.
 */
public class DeveloperResponseDTO {

    private Long id;

    private String name;

    private String email;

    private String phoneNumber;

    private String bio;

    private String city;

    private Double yearsOfExperience;

    private String githubUrl;

    private String linkedinUrl;

    // Flattened from List<Skill>: client gets names only
    private List<String> skills;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public DeveloperResponseDTO() {
        // Default constructor required by Jackson
    }

    /**
     * Converts a Developer entity into the response DTO.
     * Must be called inside a transaction (the service does this) because
     * skills are LAZY-loaded.
     */
    public static DeveloperResponseDTO from(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.id = developer.getDeveloperId();
        response.name = developer.getName();
        response.email = developer.getEmail();
        response.phoneNumber = developer.getPhoneNumber();
        response.bio = developer.getBio();
        response.city = developer.getCity();
        response.yearsOfExperience = developer.getYearsOfExperience();
        response.githubUrl = developer.getGithubInURL();
        response.linkedinUrl = developer.getLinkedInURL();

        List<String> skillNames = new ArrayList<>();
        if (developer.getSkills() != null) {
            for (Skill skill : developer.getSkills()) {
                skillNames.add(skill.getName());
            }
        }
        Collections.sort(skillNames);
        response.skills = skillNames;

        response.createdAt = developer.getCreatedAt();
        response.updatedAt = developer.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getBio() {
        return bio;
    }

    public String getCity() {
        return city;
    }

    public Double getYearsOfExperience() {
        return yearsOfExperience;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public String getLinkedinUrl() {
        return linkedinUrl;
    }

    public List<String> getSkills() {
        return skills;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

}
