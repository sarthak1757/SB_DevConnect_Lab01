package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.Size;
import com.devconnect.DevConnect.model.ProjectStatus;
import java.util.List;

/**
 * Request body for PATCH /api/v1/projects/{id} (partial update).
 * Every field is optional. Omitted OR null = unchanged.
 * skillIds, if present, replaces the whole tech stack ([] removes all).
 */
public class PatchProjectRequestDTO {

    @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
    private String title;

    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    private ProjectStatus status;

    private List<Long> skillIds;

    public PatchProjectRequestDTO() {
        // Default constructor required by Jackson
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public List<Long> getSkillIds() {
        return skillIds;
    }

    public void setSkillIds(List<Long> skillIds) {
        this.skillIds = skillIds;
    }

}
