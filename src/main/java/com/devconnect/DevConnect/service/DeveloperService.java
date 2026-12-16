package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponseDTO> getAllDevelopers();

    DeveloperResponseDTO getDeveloperById(Long developerId);

    List<DeveloperResponseDTO> getDevelopersBySkill(String skill);

    DeveloperResponseDTO createDeveloper(CreateRequestDTO createDeveloperRequestDTO);

    DeveloperResponseDTO updateDeveloper(Long developerId, CreateRequestDTO request);

    DeveloperResponseDTO patchDeveloper(Long developerId, PatchDeveloperRequestDTO request);
}