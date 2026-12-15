package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Duplicate rule: one owner cannot have two projects with the same title.
    // "owner.developerId" -> Spring walks Project.owner then Developer.developerId
    boolean existsByOwnerDeveloperIdAndTitleIgnoreCase(Long ownerId, String title);

    boolean existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(Long ownerId, String title, Long projectId);

    // Projects whose tech stack contains the skill (DISTINCT avoids duplicates).
    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);

    // Projects a developer owns OR is a member of.
    // LEFT JOIN so projects with no members are not lost.
    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m " +
            "WHERE p.owner.developerId = :developerId " +
            "OR m.developer.developerId = :developerId")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
