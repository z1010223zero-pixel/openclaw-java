package com.openclaw.skill.service;

import com.openclaw.common.model.dto.SkillDTO;

import java.util.List;

/**
 * Skill service interface
 */
public interface SkillService {

    /**
     * Create a new skill
     */
    SkillDTO createSkill(SkillDTO skillDTO);

    /**
     * Update an existing skill
     */
    SkillDTO updateSkill(String skillId, SkillDTO skillDTO);

    /**
     * Get skill by ID
     */
    SkillDTO getSkill(String skillId);

    /**
     * Get skill by name
     */
    SkillDTO getSkillByName(String name);

    /**
     * List all skills
     */
    List<SkillDTO> listSkills();

    /**
     * List skills by category
     */
    List<SkillDTO> listSkillsByCategory(String category);

    /**
     * List skills by status
     */
    List<SkillDTO> listSkillsByStatus(String status);

    /**
     * Delete skill
     */
    void deleteSkill(String skillId);

    /**
     * Enable skill
     */
    void enableSkill(String skillId);

    /**
     * Disable skill
     */
    void disableSkill(String skillId);

    /**
     * Match skills by query
     */
    List<SkillDTO> matchSkills(String query);
}
