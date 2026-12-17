package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DeveloperMapper {

    public DeveloperResponseDTO toResponse(Developer developer) {
        DeveloperResponseDTO response = new DeveloperResponseDTO();
        response.setId(developer.getDeveloperId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setGithubUrl(developer.getGitHubURL());
        response.setLinkedinUrl(developer.getLinkedInURL());
        response.setSkills(developer.getSkills() == null
                ? List.of()
                : developer.getSkills().stream()
                        .map(Skill::getName)
                        .sorted()
                        .toList());
        response.setActiveProjectCount(developer.getActiveProjectCount());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());
        return response;
    }

    public Developer toEntity(CreateDeveloperRequestDTO request, List<Skill> skills) {
        Developer developer = new Developer();
        apply(developer, request, skills);
        return developer;
    }

    public void apply(Developer developer, CreateDeveloperRequestDTO request, List<Skill> skills) {
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skills);
    }

    public void apply(Developer developer, UpdateDeveloperRequestDTO request, List<Skill> skills) {
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skills);
    }
}
