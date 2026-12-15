package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.SkillService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SkillServiceImpl implements SkillService {

    private final SkillRepository skillRepository;

    public SkillServiceImpl(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SkillResponseDTO> getAllSkills() {
        List<SkillResponseDTO> result = new ArrayList<>();
        for (Skill skill : skillRepository.findAll()) {
            result.add(SkillResponseDTO.from(skill));
        }
        return result;
    }

    @Override
    @Transactional
    public SkillResponseDTO addSkill(CreateSkillRequestDTO requestDTO) {
        String name = requestDTO.getName().trim();
        if (skillRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Skill '" + name + "' already exists");
        }
        Skill skill = new Skill(name, requestDTO.getCategory().trim());
        Skill saved = skillRepository.save(skill);
        return SkillResponseDTO.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Skill> resolveSkills(List<Long> skillIds) {
        List<Skill> skills = new ArrayList<>();
        if (skillIds == null) {
            return skills;
        }
        List<Long> seenIds = new ArrayList<>();
        for (Long skillId : skillIds) {
            if (skillId == null || seenIds.contains(skillId)) {
                continue; // ignore nulls and repeated IDs
            }
            Optional<Skill> skill = skillRepository.findById(skillId);
            if (skill.isEmpty()) {
                throw new BadRequestException("Skill with id " + skillId + " does not exist");
            }
            skills.add(skill.get());
            seenIds.add(skillId);
        }
        return skills;
    }
}
