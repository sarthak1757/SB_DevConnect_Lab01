package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Inherited from JpaRepository (no code needed):
 * save, findById, findAll, existsById, deleteById, count ...
 */
@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    // ─── Derived queries: Spring builds the SQL from the method name ───

    // Used on create: is this email / phone already taken by anyone?
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByGithubInURL(String githubInURL);

    boolean existsByLinkedInURL(String linkedInURL);

    // Used on update: is it taken by SOMEONE ELSE (not the developer being updated)?
    boolean existsByEmailIgnoreCaseAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    boolean existsByGithubInURLAndDeveloperIdNot(String githubInURL, Long developerId);

    boolean existsByLinkedInURLAndDeveloperIdNot(String linkedInURL, Long developerId);

    // ─── JPQL: uses entity/field names (Developer, skills, name), not table names ───
    // JOIN walks the developer_skills join table. DISTINCT stops the same
    // developer appearing twice.
    @Query("SELECT DISTINCT d FROM Developer d JOIN d.skills s " +
            "WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Developer> findDevelopersBySkill(@Param("skillName") String skillName);
}
