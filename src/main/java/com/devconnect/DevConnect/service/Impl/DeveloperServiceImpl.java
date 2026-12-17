package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.BadRequestException;
import com.devconnect.DevConnect.exception.ConflictException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.mapper.DeveloperMapper;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import tools.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final DeveloperMapper developerMapper;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository,
            DeveloperMapper developerMapper) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.developerMapper = developerMapper;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return developerRepository.findAll().stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        Developer developer = findDeveloper(developerId);
        return developerMapper.toResponse(developer);
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return developerRepository.getDeveloperBySkill(skill).stream()
                .map(developerMapper::toResponse)
                .toList();
    }

    @Override
    public DeveloperResponseDTO createDeveloper(
            CreateDeveloperRequestDTO createDeveloperRequestDTO
    ) {

        if (developerRepository.existsByEmailOrPhoneNumber(
                createDeveloperRequestDTO.getEmail(),
                createDeveloperRequestDTO.getPhoneNumber())) {
            throw new ConflictException("A developer with that email or phone already exists");
        }

        List<Skill> skills = resolveSkills(createDeveloperRequestDTO.getSkillIds());
        Developer saved = developerRepository.save(
                developerMapper.toEntity(createDeveloperRequestDTO, skills));
        return developerMapper.toResponse(saved);
    }

    @Override
    public DeveloperResponseDTO replaceDeveloper(
            Long developerId,
            UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        ensureUniqueForUpdate(request.getEmail(), request.getPhoneNumber(), developerId);
        List<Skill> skills = resolveSkills(request.getSkillIds());
        developerMapper.apply(developer, request, skills);
        return developerMapper.toResponse(developerRepository.save(developer));
    }

    @Override
    public DeveloperResponseDTO updateDeveloper(
            Long developerId,
            PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);

        if (request.getName() != null) {
            requireText(request.getName(), "name", false);
            developer.setName(request.getName().textValue());
        }
        if (request.getEmail() != null) {
            requireText(request.getEmail(), "email", false);
            String email = request.getEmail().textValue();
            if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                throw new BadRequestException("email must be a valid email address");
            }
            developer.setEmail(email);
        }
        if (request.getPhoneNumber() != null) {
            requireText(request.getPhoneNumber(), "phoneNumber", false);
            String phoneNumber = request.getPhoneNumber().textValue();
            if (!phoneNumber.matches("^\\+[1-9]\\d{6,14}$")) {
                throw new BadRequestException("phoneNumber must use E.164 format");
            }
            developer.setPhoneNumber(phoneNumber);
        }
        if (request.getBio() != null) {
            requireText(request.getBio(), "bio", false);
            developer.setBio(request.getBio().textValue());
        }
        if (request.getGithubUrl() != null) {
            developer.setGitHubURL(readOptionalUrl(request.getGithubUrl(), "githubUrl"));
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(readOptionalUrl(request.getLinkedInUrl(), "linkedInUrl"));
        }
        if (request.getYearsOfExperience() != null) {
            if (!request.getYearsOfExperience().isNumber()) {
                throw new BadRequestException("yearsOfExperience must be a number");
            }
            double years = request.getYearsOfExperience().doubleValue();
            if (years < 0 || years > 60) {
                throw new BadRequestException("yearsOfExperience must be between 0 and 60");
            }
            developer.setYearsOfExperience(years);
        }
        if (request.getSkillIds() != null) {
            developer.setSkills(resolveSkills(readSkillIds(request.getSkillIds())));
        }

        ensureUniqueForUpdate(developer.getEmail(), developer.getPhoneNumber(), developerId);
        return developerMapper.toResponse(developerRepository.save(developer));
    }

    private Developer findDeveloper(Long id) {
        return developerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", id));
    }

    private void ensureUniqueForUpdate(String email, String phoneNumber, Long id) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, id)
                || developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, id)) {
            throw new ConflictException("A developer with that email or phone already exists");
        }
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

    private void requireText(JsonNode node, String fieldName, boolean allowNull) {
        if (node.isNull()) {
            if (allowNull) {
                return;
            }
            throw new BadRequestException(fieldName + " cannot be null");
        }
        if (!node.isTextual() || node.textValue().isBlank()) {
            throw new BadRequestException(fieldName + " must be a nonblank string");
        }
    }

    private String readOptionalUrl(JsonNode node, String fieldName) {
        if (node.isNull()) {
            return null;
        }
        requireText(node, fieldName, true);
        String value = node.textValue();
        if (!value.startsWith("http://") && !value.startsWith("https://")) {
            throw new BadRequestException(fieldName + " must be a valid URL");
        }
        return value;
    }
}
