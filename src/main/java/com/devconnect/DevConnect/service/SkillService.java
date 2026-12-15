package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.skill.CreateSkillRequestDTO;
import com.devconnect.DevConnect.dto.skill.SkillResponseDTO;
import com.devconnect.DevConnect.model.Skill;

import java.util.List;

public interface SkillService {

    List<SkillResponseDTO> getAllSkills();

    SkillResponseDTO addSkill(CreateSkillRequestDTO requestDTO);

    /*
    Turns a list of skill IDs from a request into Skill entities loaded from the DB.
    Used by the Developer and Project services before assigning relationships.
     */
    List<Skill> resolveSkills(List<Long> skillIds);
}
