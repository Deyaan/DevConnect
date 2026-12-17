package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.ProjectMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import tools.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final ProjectMapper projectMapper;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository,
            ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.projectMapper = projectMapper;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return projectRepository.findAll().stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return projectMapper.toResponse(findProject(id));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return projectRepository.findBySkill(skill).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long id) {
        if (!developerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Developer", "id", id);
        }
        return projectRepository.findByDeveloperId(id).stream()
                .map(projectMapper::toResponse)
                .toList();
    }

    @Override
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = findDeveloper(request.getOwnerId());
        List<Skill> skills = resolveSkills(request.getSkillIds());
        Project saved = projectRepository.save(
                projectMapper.toEntity(request, owner, skills));
        return projectMapper.toResponse(saved);
    }

    @Override
    public ProjectResponseDTO replaceProject(
            Long id,
            UpdateProjectRequestDTO request) {
        Project project = findProject(id);
        Developer owner = findDeveloper(request.getOwnerId());
        List<Skill> skills = resolveSkills(request.getSkillIds());
        projectMapper.apply(project, request, owner, skills);
        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Override
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);

        if (request.getProjectTitle() != null) {
            requireText(request.getProjectTitle(), "projectTitle");
            project.setProjectTitle(request.getProjectTitle().textValue());
        }
        if (request.getDescription() != null) {
            requireText(request.getDescription(), "description");
            project.setDescription(request.getDescription().textValue());
        }
        if (request.getOwnerId() != null) {
            if (!request.getOwnerId().canConvertToLong()) {
                throw new BadRequestException("ownerId must be an integer");
            }
            project.setOwner(findDeveloper(request.getOwnerId().longValue()));
        }
        if (request.getGithubUrl() != null) {
            project.setGithubUrl(readOptionalUrl(request.getGithubUrl(), "githubUrl"));
        }
        if (request.getSkillIds() != null) {
            project.setTechStack(resolveSkills(readSkillIds(request.getSkillIds())));
        }

        return projectMapper.toResponse(projectRepository.save(project));
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }

    private List<Skill> resolveSkills(List<Long> skillIds) {
        if (skillIds == null || skillIds.isEmpty()) {
            return List.of();
        }

        LinkedHashSet<Long> ids = new LinkedHashSet<>(skillIds);
        if (ids.contains(null)) {
            throw new BadRequestException("skillIds cannot contain null");
        }

        Map<Long, Skill> skillsById = skillRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Skill::getId, Function.identity()));

        List<Skill> resolved = new ArrayList<>();
        for (Long id : ids) {
            Skill skill = skillsById.get(id);
            if (skill == null) {
                throw new ResourceNotFoundException("Skill", "id", id);
            }
            resolved.add(skill);
        }
        return resolved;
    }

    private List<Long> readSkillIds(JsonNode node) {
        if (node.isNull()) {
            return List.of();
        }
        if (!node.isArray()) {
            throw new BadRequestException("skillIds must be an array or null");
        }

        List<Long> ids = new ArrayList<>();
        for (JsonNode value : node) {
            if (!value.canConvertToLong()) {
                throw new BadRequestException("skillIds must contain integer IDs");
            }
            ids.add(value.longValue());
        }
        return ids;
    }

    private void requireText(JsonNode node, String fieldName) {
        if (node.isNull() || !node.isTextual() || node.textValue().isBlank()) {
            throw new BadRequestException(fieldName + " cannot be null or blank");
        }
    }

    private String readOptionalUrl(JsonNode node, String fieldName) {
        if (node.isNull()) {
            return null;
        }
        if (!node.isTextual()) {
            throw new BadRequestException(fieldName + " must be a URL or null");
        }
        String value = node.textValue();
        if (!value.startsWith("http://") && !value.startsWith("https://")) {
            throw new BadRequestException(fieldName + " must be a valid URL");
        }
        return value;
    }
}
