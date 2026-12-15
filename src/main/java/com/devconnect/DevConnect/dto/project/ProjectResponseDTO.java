package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.developer.DeveloperSummaryDTO;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.model.Skill;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What the API returns for a project.
 * owner and members are bounded summaries (id + name), skills are names,
 * so the JSON never loops back into Developer -> Project -> Developer ...
 */
public class ProjectResponseDTO {

    private Long id;

    private String title;

    private String description;

    private ProjectStatus status;

    private DeveloperSummaryDTO owner;

    private List<String> skills;

    private List<ProjectMemberSummaryDTO> members;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public ProjectResponseDTO() {
        // Default constructor required by Jackson
    }

    /** Must be called inside a transaction: owner, techStack and members are LAZY. */
    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.id = project.getProjectId();
        response.title = project.getTitle();
        response.description = project.getDescription();
        response.status = project.getStatus();
        response.owner = DeveloperSummaryDTO.from(project.getOwner());

        List<String> skillNames = new ArrayList<>();
        if (project.getTechStack() != null) {
            for (Skill skill : project.getTechStack()) {
                skillNames.add(skill.getName());
            }
        }
        Collections.sort(skillNames);
        response.skills = skillNames;

        List<ProjectMemberSummaryDTO> memberList = new ArrayList<>();
        if (project.getMembers() != null) {
            for (ProjectMember member : project.getMembers()) {
                memberList.add(ProjectMemberSummaryDTO.from(member));
            }
        }
        response.members = memberList;

        response.createdAt = project.getCreatedAt();
        response.updatedAt = project.getUpdatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public DeveloperSummaryDTO getOwner() {
        return owner;
    }

    public List<String> getSkills() {
        return skills;
    }

    public List<ProjectMemberSummaryDTO> getMembers() {
        return members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

}
