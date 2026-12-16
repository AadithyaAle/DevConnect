package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project,Long>{
    boolean existsByProjectTitleAndOwner_DeveloperId(String projectTitle, Long developerId);

    boolean existsByProjectTitleAndOwner_DeveloperIdAndProjectIdNot(String projectTitle, Long developerId, Long projectId);

    @Query("SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)")
    List<Project> findBySkillName(@Param("skillName") String skillName);

    @Query("SELECT DISTINCT pm.project FROM ProjectMember pm WHERE pm.developer.developerId = :developerId")
    List<Project> findByMemberDeveloperId(@Param("developerId") Long developerId);
}

