package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.devconnect.DevConnect.model.ProjectStatus;
import java.util.List;

/**
 * Request body for POST /api/v1/projects.
 * ownerId must be an existing developer; the owner is also added as a member with role OWNER.
 * status is optional and defaults to OPEN. id and timestamps are server-controlled.
 */
public class CreateProjectRequestDTO {

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 150, message = "Title must be between 3 and 150 characters")
    private String title;

    @NotBlank(message = "Description is required")
    @Size(max = 5000, message = "Description must not exceed 5000 characters")
    private String description;

    @NotNull(message = "ownerId is required")
    private Long ownerId;

    // Optional. Defaults to OPEN.
    private ProjectStatus status;

    // IDs of existing skills. Optional.
    private List<Long> skillIds;

    public CreateProjectRequestDTO() {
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

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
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
