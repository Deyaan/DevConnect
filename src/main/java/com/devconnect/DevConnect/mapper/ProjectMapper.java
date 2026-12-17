package com.devconnect.DevConnect.mapper;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProjectMapper {

    public ProjectResponseDTO toResponse(Project project) {
        ProjectResponseDTO response = new ProjectResponseDTO();
        response.setId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setDescription(project.getDescription());
        response.setOwnerId(project.getOwner().getDeveloperId());
        response.setOwnerName(project.getOwner().getName());
        response.setTechStack(project.getTechStack() == null
                ? List.of()
                : project.getTechStack().stream()
                        .map(Skill::getName)
                        .sorted()
                        .toList());
        response.setGithubUrl(project.getGithubUrl());
        response.setCreatedAt(project.getCreatedAt());
        return response;
    }

    public Project toEntity(
            CreateProjectRequestDTO request,
            Developer owner,
            List<Skill> skills) {
        Project project = new Project();
        apply(project, request, owner, skills);
        return project;
    }

    public void apply(
            Project project,
            CreateProjectRequestDTO request,
            Developer owner,
            List<Skill> skills) {
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(skills);
    }

    public void apply(
            Project project,
            UpdateProjectRequestDTO request,
            Developer owner,
            List<Skill> skills) {
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(skills);
    }
}
