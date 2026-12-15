package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillService skillService;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillService skillService) {
        this.developerRepository = developerRepository;
        this.skillService = skillService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return toResponseList(developerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloperOrThrow(developerId);
        return DeveloperResponseDTO.from(developer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skillName) {
        return toResponseList(developerRepository.findDevelopersBySkill(skillName.trim()));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO addDeveloper(CreateDeveloperRequestDTO requestDTO) {
        // Duplicate checks (all four columns are unique in the developers table)
        if (developerRepository.existsByEmailIgnoreCase(requestDTO.getEmail())) {
            throw new ConflictException("A developer with this email already exists");
        }
        if (developerRepository.existsByPhoneNumber(requestDTO.getPhoneNumber())) {
            throw new ConflictException("A developer with this phone number already exists");
        }
        if (requestDTO.getGitHubUrl() != null && developerRepository.existsByGithubInURL(requestDTO.getGitHubUrl())) {
            throw new ConflictException("A developer with this GitHub username already exists");
        }
        if (requestDTO.getLinkedInUrl() != null && developerRepository.existsByLinkedInURL(requestDTO.getLinkedInUrl())) {
            throw new ConflictException("A developer with this LinkedIn URL already exists");
        }

        // Request DTO -> new entity (id and timestamps are set by the DB / @PrePersist)
        Developer newDeveloper = new Developer();
        newDeveloper.setName(requestDTO.getName());
        newDeveloper.setEmail(requestDTO.getEmail());
        newDeveloper.setPhoneNumber(requestDTO.getPhoneNumber());
        newDeveloper.setBio(requestDTO.getBio());
        newDeveloper.setCity(requestDTO.getCity());
        newDeveloper.setYearsOfExperience(requestDTO.getYearsOfExperience());
        newDeveloper.setGithubInURL(requestDTO.getGitHubUrl());
        newDeveloper.setLinkedInURL(requestDTO.getLinkedInUrl());
        newDeveloper.setSkills(skillService.resolveSkills(requestDTO.getSkillIds()));

        Developer savedDeveloper = developerRepository.save(newDeveloper);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, ReplaceDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloperOrThrow(developerId);

        checkDuplicatesForUpdate(developerId, requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getGitHubUrl(), requestDTO.getLinkedInUrl());

        // PUT = replace every client-editable field. id and createdAt are kept.
        developer.setName(requestDTO.getName());
        developer.setEmail(requestDTO.getEmail());
        developer.setPhoneNumber(requestDTO.getPhoneNumber());
        developer.setBio(requestDTO.getBio());
        developer.setCity(requestDTO.getCity());
        developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        developer.setGithubInURL(requestDTO.getGitHubUrl());
        developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        developer.setSkills(skillService.resolveSkills(requestDTO.getSkillIds()));

        // saveAndFlush runs the UPDATE now, so @PreUpdate sets updatedAt before we build the response
        Developer savedDeveloper = developerRepository.saveAndFlush(developer);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO requestDTO) {
        Developer developer = findDeveloperOrThrow(developerId);

        checkDuplicatesForUpdate(developerId, requestDTO.getEmail(), requestDTO.getPhoneNumber(),
                requestDTO.getGitHubUrl(), requestDTO.getLinkedInUrl());

        // PATCH = change only the fields that were sent. null means "not sent" -> unchanged.
        if (requestDTO.getName() != null) {
            developer.setName(requestDTO.getName());
        }
        if (requestDTO.getEmail() != null) {
            developer.setEmail(requestDTO.getEmail());
        }
        if (requestDTO.getPhoneNumber() != null) {
            developer.setPhoneNumber(requestDTO.getPhoneNumber());
        }
        if (requestDTO.getBio() != null) {
            developer.setBio(requestDTO.getBio());
        }
        if (requestDTO.getCity() != null) {
            developer.setCity(requestDTO.getCity());
        }
        if (requestDTO.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(requestDTO.getYearsOfExperience());
        }
        if (requestDTO.getGitHubUrl() != null) {
            developer.setGithubInURL(requestDTO.getGitHubUrl());
        }
        if (requestDTO.getLinkedInUrl() != null) {
            developer.setLinkedInURL(requestDTO.getLinkedInUrl());
        }
        if (requestDTO.getSkillIds() != null) {
            developer.setSkills(skillService.resolveSkills(requestDTO.getSkillIds()));
        }

        Developer savedDeveloper = developerRepository.saveAndFlush(developer);
        return DeveloperResponseDTO.from(savedDeveloper);
    }

    // ─── Helpers ─────────────────────────────────────────────────

    private Developer findDeveloperOrThrow(Long developerId) {
        Optional<Developer> developer = developerRepository.findById(developerId);
        if (developer.isEmpty()) {
            throw new ResourceNotFoundException("Developer with id " + developerId + " not found");
        }
        return developer.get();
    }

    // A value is a duplicate only if ANOTHER developer already uses it.
    private void checkDuplicatesForUpdate(Long developerId, String email, String phoneNumber,
                                          String gitHubUrl, String linkedInUrl) {
        if (email != null && developerRepository.existsByEmailIgnoreCaseAndDeveloperIdNot(email, developerId)) {
            throw new ConflictException("Another developer already uses this email");
        }
        if (phoneNumber != null && developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new ConflictException("Another developer already uses this phone number");
        }
        if (gitHubUrl != null && developerRepository.existsByGithubInURLAndDeveloperIdNot(gitHubUrl, developerId)) {
            throw new ConflictException("Another developer already uses this GitHub username");
        }
        if (linkedInUrl != null && developerRepository.existsByLinkedInURLAndDeveloperIdNot(linkedInUrl, developerId)) {
            throw new ConflictException("Another developer already uses this LinkedIn URL");
        }
    }

    private List<DeveloperResponseDTO> toResponseList(List<Developer> developers) {
        List<DeveloperResponseDTO> result = new ArrayList<>();
        for (Developer developer : developers) {
            result.add(DeveloperResponseDTO.from(developer));
        }
        return result;
    }
}
