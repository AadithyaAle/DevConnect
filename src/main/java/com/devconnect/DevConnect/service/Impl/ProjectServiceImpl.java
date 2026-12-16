package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.Project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.Project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.Project.ProjectResponseDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(findEntity(id));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findBySkillName(skill).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return projectRepository.findByMemberDeveloperId(developerId).stream()
                .map(ProjectResponseDTO::from)
                .toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        if (projectRepository.existsByProjectTitleAndOwner_DeveloperId(
                request.getProjectTitle(), request.getOwnerId())) {
            return null;
        }
        Project project = new Project();
        applyFullUpdate(project, request);
        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO replaceProject(Long id, CreateProjectRequestDTO request) {
        Project project = findEntity(id);
        if (projectRepository.existsByProjectTitleAndOwner_DeveloperIdAndProjectIdNot(
                request.getProjectTitle(), request.getOwnerId(), id)) {
            return null;
        }
        applyFullUpdate(project, request);
        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findEntity(id);

        if (request.getProjectTitle() != null || request.getOwnerId() != null) {
            String title = request.getProjectTitle() != null
                    ? request.getProjectTitle()
                    : project.getProjectTitle();
            Long ownerId = request.getOwnerId() != null
                    ? request.getOwnerId()
                    : project.getOwner().getDeveloperId();
            if (projectRepository.existsByProjectTitleAndOwner_DeveloperIdAndProjectIdNot(title, ownerId, id)) {
                return null;
            }
        }

        // Null means "not provided": the field keeps its current value.
        if (request.getProjectTitle() != null) project.setProjectTitle(request.getProjectTitle());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getGithubUrl() != null) project.setGithubUrl(request.getGithubUrl());
        if (request.getOwnerId() != null) project.setOwner(findDeveloper(request.getOwnerId()));
        if (request.getSkillIds() != null) project.setTechStack(resolveSkills(request.getSkillIds()));

        return ProjectResponseDTO.from(projectRepository.save(project));
    }

    private Project findEntity(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void applyFullUpdate(Project project, CreateProjectRequestDTO request) {
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setGithubUrl(request.getGithubUrl());
        project.setOwner(findDeveloper(request.getOwnerId()));

        // PUT replaces the whole skill list. A missing list means no skills.
        List<Long> skillIds = request.getSkillIds();
        if (skillIds == null) {
            skillIds = List.of();
        }
        project.setTechStack(resolveSkills(skillIds));
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        List<Skill> skills = new ArrayList<>();
        for (Long skillId : skillIds) {
            Skill skill = skillRepository.findById(skillId)
                    .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", skillId));
            skills.add(skill);
        }
        return skills;
    }
}