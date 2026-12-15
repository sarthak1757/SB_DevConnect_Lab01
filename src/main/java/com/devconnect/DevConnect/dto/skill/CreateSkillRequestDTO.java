package com.devconnect.DevConnect.dto.skill;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for POST /api/v1/skills.
 */
public class CreateSkillRequestDTO {

    @NotBlank(message = "Skill name is required")
    @Size(max = 50, message = "Skill name must not exceed 50 characters")
    private String name;

    @NotBlank(message = "Category is required")
    @Size(max = 50, message = "Category must not exceed 50 characters")
    private String category;

    public CreateSkillRequestDTO() {
        // Default constructor required by Jackson
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

}
