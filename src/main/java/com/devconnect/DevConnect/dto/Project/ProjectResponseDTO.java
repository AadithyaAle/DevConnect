package com.devconnect.DevConnect.dto.Project;

import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;

import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponseDTO {
    private Long id;
    private String projectTitle;
    private String description;
    private String githubUrl;
    private Long ownerId;
    private List<String> skills;
    private LocalDateTime createdAt;

    public static ProjectResponseDTO from(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.id = project.getProjectId();
        response.projectTitle = project.getProjectTitle();
        response.description = project.getDescription();
        response.githubUrl = project.getGithubUrl();
        response.ownerId = project.getOwner() == null ? null : project.getOwner().getDeveloperId();
        response.skills = project.getTechStack() == null
                ? List.of()
                : project.getTechStack().stream()
                .map(Skill::getName)
                .sorted()
                .toList();
        response.createdAt = project.getCreatedAt();
        return response;
    }

    public Long getId() { return id; }
    public String getProjectTitle() { return projectTitle; }
    public String getDescription() { return description; }
    public String getGithubUrl() { return githubUrl; }
    public Long getOwnerId() { return ownerId; }
    public List<String> getSkills() { return skills; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
