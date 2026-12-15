package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.MemberRole;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectStatus;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillService skillService) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getAllProjects() {
        return toResponseList(projectRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponseDTO getProjectById(Long projectId) {
        return ProjectResponseDTO.from(findProjectOrThrow(projectId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsBySkill(String skillName) {
        return toResponseList(projectRepository.findProjectsBySkill(skillName.trim()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer with id " + developerId + " not found");
        }
        return toResponseList(projectRepository.findProjectsByDeveloperId(developerId));
    }

    @Override
    @Transactional
    public ProjectResponseDTO addProject(CreateProjectRequestDTO requestDTO) {
        // Resolve the owner ID through the repository before assigning the relationship
        Optional<Developer> ownerResult = developerRepository.findById(requestDTO.getOwnerId());
        if (ownerResult.isEmpty()) {
            throw new BadRequestException("Owner developer with id " + requestDTO.getOwnerId() + " does not exist");
        }
        Developer owner = ownerResult.get();

        String title = requestDTO.getTitle().trim();
        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCase(owner.getDeveloperId(), title)) {
            throw new ConflictException("This developer already owns a project titled '" + title + "'");
        }

        Project project = new Project();
        project.setTitle(title);
        project.setDescription(requestDTO.getDescription());
        if (requestDTO.getStatus() != null) {
            project.setStatus(requestDTO.getStatus());
        } else {
            project.setStatus(ProjectStatus.OPEN);
        }
        project.setOwner(owner);
        project.setTechStack(skillService.resolveSkills(requestDTO.getSkillIds()));

        // The owner is also the first member (role OWNER). Saved through cascade on Project.members.
        ProjectMember ownerMembership = new ProjectMember();
        ownerMembership.setProject(project);
        ownerMembership.setDeveloper(owner);
        ownerMembership.setMemberRole(MemberRole.OWNER);
        project.getMembers().add(ownerMembership);

        Project savedProject = projectRepository.save(project);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long projectId, ReplaceProjectRequestDTO requestDTO) {
        Project project = findProjectOrThrow(projectId);

        String title = requestDTO.getTitle().trim();
        checkDuplicateTitle(project, title);

        // PUT replaces every client-editable field. id, owner, members and createdAt are kept.
        project.setTitle(title);
        project.setDescription(requestDTO.getDescription());
        project.setStatus(requestDTO.getStatus());
        project.setTechStack(skillService.resolveSkills(requestDTO.getSkillIds()));

        Project savedProject = projectRepository.saveAndFlush(project);
        return ProjectResponseDTO.from(savedProject);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long projectId, PatchProjectRequestDTO requestDTO) {
        Project project = findProjectOrThrow(projectId);

        // Only fields that were sent (not null) are changed.
        if (requestDTO.getTitle() != null) {
            String title = requestDTO.getTitle().trim();
            checkDuplicateTitle(project, title);
            project.setTitle(title);
        }
        if (requestDTO.getDescription() != null) {
            project.setDescription(requestDTO.getDescription());
        }
        if (requestDTO.getStatus() != null) {
            project.setStatus(requestDTO.getStatus());
        }
        if (requestDTO.getSkillIds() != null) {
            project.setTechStack(skillService.resolveSkills(requestDTO.getSkillIds()));
        }

        Project savedProject = projectRepository.saveAndFlush(project);
        return ProjectResponseDTO.from(savedProject);
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Project findProjectOrThrow(Long projectId) {
        Optional<Project> project = projectRepository.findById(projectId);
        if (project.isEmpty()) {
            throw new ResourceNotFoundException("Project with id " + projectId + " not found");
        }
        return project.get();
    }

    // Same owner cannot have two projects with the same title (ignoring this project itself).
    private void checkDuplicateTitle(Project project, String title) {
        Long ownerId = project.getOwner().getDeveloperId();
        if (projectRepository.existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(ownerId, title, project.getProjectId())) {
            throw new ConflictException("This developer already owns a project titled '" + title + "'");
        }
    }

    private List<ProjectResponseDTO> toResponseList(List<Project> projects) {
        List<ProjectResponseDTO> result = new ArrayList<>();
        for (Project project : projects) {
            result.add(ProjectResponseDTO.from(project));
        }
        return result;
    }
}
