package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.ProjectMember;
import java.time.LocalDateTime;

/**
 * One member of a project: developer id + name + role. No nested entities.
 */
public class ProjectMemberSummaryDTO {

    private Long developerId;

    private String name;

    private MemberRole role;

    private LocalDateTime joinedAt;

    public ProjectMemberSummaryDTO() {
        // Default constructor required by Jackson
    }

    public static ProjectMemberSummaryDTO from(ProjectMember member) {
        ProjectMemberSummaryDTO summary = new ProjectMemberSummaryDTO();
        summary.developerId = member.getDeveloper().getDeveloperId();
        summary.name = member.getDeveloper().getName();
        summary.role = member.getMemberRole();
        summary.joinedAt = member.getJoinedAt();
        return summary;
    }

    public Long getDeveloperId() {
        return developerId;
    }

    public String getName() {
        return name;
    }

    public MemberRole getRole() {
        return role;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

}
