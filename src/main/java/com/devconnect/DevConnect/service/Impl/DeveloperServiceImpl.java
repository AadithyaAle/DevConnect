package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return DeveloperResponseDTO.from(findEntity(developerId));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(DeveloperResponseDTO::from)
                .toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        if (developerRepository.existsByEmailOrPhoneNumber(request.getEmail(), request.getPhoneNumber())) {
            return null;
        }
        Developer developer = new Developer();
        applyFullUpdate(developer, request);
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(Long developerId, CreateDeveloperRequestDTO request) {
        Developer developer = findEntity(developerId);
        if (developerRepository.existsByEmailAndDeveloperIdNot(request.getEmail(), developerId)
                || developerRepository.existsByPhoneNumberAndDeveloperIdNot(request.getPhoneNumber(), developerId)) {
            return null;
        }
        applyFullUpdate(developer, request);
        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findEntity(developerId);

        if (request.getEmail() != null
                && developerRepository.existsByEmailAndDeveloperIdNot(request.getEmail(), developerId)) {
            return null;
        }
        if (request.getPhoneNumber() != null
                && developerRepository.existsByPhoneNumberAndDeveloperIdNot(request.getPhoneNumber(), developerId)) {
            return null;
        }

        // Null means "not provided": the field keeps its current value.
        if (request.getName() != null) developer.setName(request.getName());
        if (request.getEmail() != null) developer.setEmail(request.getEmail());
        if (request.getPhoneNumber() != null) developer.setPhoneNumber(request.getPhoneNumber());
        if (request.getBio() != null) developer.setBio(request.getBio());
        if (request.getGithubUrl() != null) developer.setGitHubURL(request.getGithubUrl());
        if (request.getLinkedInUrl() != null) developer.setLinkedInURL(request.getLinkedInUrl());
        if (request.getYearsOfExperience() != null) developer.setYearsOfExperience(request.getYearsOfExperience());
        if (request.getSkillIds() != null) developer.setSkills(resolveSkills(request.getSkillIds()));

        return DeveloperResponseDTO.from(developerRepository.save(developer));
    }

    private Developer findEntity(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void applyFullUpdate(Developer developer, CreateDeveloperRequestDTO request) {
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());

        // PUT replaces the whole skill list. A missing list means no skills.
        List<Long> skillIds = request.getSkillIds();
        if (skillIds == null) {
            skillIds = List.of();
        }
        developer.setSkills(resolveSkills(skillIds));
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