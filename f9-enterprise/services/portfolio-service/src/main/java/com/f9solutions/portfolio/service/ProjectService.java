package com.f9solutions.portfolio.service;

import com.f9solutions.portfolio.dto.ProjectDto;
import com.f9solutions.portfolio.model.Project;
import com.f9solutions.portfolio.model.ProjectStatus;
import com.f9solutions.portfolio.repository.ProjectRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.text.Normalizer;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;

    @Transactional(readOnly = true)
    public List<ProjectDto> getAllPublished() {
        return projectRepository
                .findByStatusOrderBySortOrderAsc(ProjectStatus.PUBLISHED)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProjectDto> getFeatured() {
        return projectRepository
                .findByFeaturedTrueAndStatus(ProjectStatus.PUBLISHED)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ProjectDto getBySlug(String slug) {
        Project project = projectRepository.findBySlug(slug)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with slug: " + slug));
        return mapToDto(project);
    }

    @Transactional(readOnly = true)
    public Page<ProjectDto> getByCategory(String category, Pageable pageable) {
        return projectRepository
                .findByCategoryAndStatus(category, ProjectStatus.PUBLISHED, pageable)
                .map(this::mapToDto);
    }

    @Transactional
    public ProjectDto create(ProjectDto dto) {
        String slug = generateUniqueSlug(dto.getSlug(), dto.getTitle());
        Project project = mapToEntity(dto);
        project.setSlug(slug);
        if (project.getStatus() == null) {
            project.setStatus(ProjectStatus.DRAFT);
        }
        Project saved = projectRepository.save(project);
        log.info("Project created: id={}, slug={}", saved.getId(), saved.getSlug());
        return mapToDto(saved);
    }

    @Transactional
    public ProjectDto update(Long id, ProjectDto dto) {
        Project existing = projectRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + id));

        // Regenerate slug if title changed and no explicit slug provided
        if (StringUtils.hasText(dto.getSlug()) && !dto.getSlug().equals(existing.getSlug())) {
            String candidateSlug = generateSlug(dto.getSlug());
            if (!candidateSlug.equals(existing.getSlug()) && projectRepository.existsBySlug(candidateSlug)) {
                throw new IllegalArgumentException("A project with slug '" + candidateSlug + "' already exists");
            }
            existing.setSlug(candidateSlug);
        } else if (StringUtils.hasText(dto.getTitle()) && !dto.getTitle().equals(existing.getTitle())) {
            existing.setSlug(generateUniqueSlug(null, dto.getTitle()));
        }

        if (StringUtils.hasText(dto.getTitle()))           existing.setTitle(dto.getTitle());
        if (StringUtils.hasText(dto.getShortDescription())) existing.setShortDescription(dto.getShortDescription());
        if (dto.getFullDescription() != null)              existing.setFullDescription(dto.getFullDescription());
        if (StringUtils.hasText(dto.getCategory()))        existing.setCategory(dto.getCategory());
        if (dto.getTags() != null)                         existing.setTags(dto.getTags());
        if (dto.getClientName() != null)                   existing.setClientName(dto.getClientName());
        if (dto.getClientUrl() != null)                    existing.setClientUrl(dto.getClientUrl());
        if (dto.getProjectUrl() != null)                   existing.setProjectUrl(dto.getProjectUrl());
        if (dto.getGithubUrl() != null)                    existing.setGithubUrl(dto.getGithubUrl());
        if (dto.getCoverImageUrl() != null)                existing.setCoverImageUrl(dto.getCoverImageUrl());
        if (dto.getImageUrls() != null)                    existing.setImageUrls(dto.getImageUrls());
        if (dto.getTechStack() != null)                    existing.setTechStack(dto.getTechStack());
        if (dto.getStatus() != null)                       existing.setStatus(dto.getStatus());
        existing.setFeatured(dto.isFeatured());
        existing.setSortOrder(dto.getSortOrder());
        if (dto.getStartDate() != null)                    existing.setStartDate(dto.getStartDate());
        if (dto.getEndDate() != null)                      existing.setEndDate(dto.getEndDate());

        Project saved = projectRepository.save(existing);
        log.info("Project updated: id={}", saved.getId());
        return mapToDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!projectRepository.existsById(id)) {
            throw new EntityNotFoundException("Project not found with id: " + id);
        }
        projectRepository.deleteById(id);
        log.info("Project deleted: id={}", id);
    }

    // ----------------------------------------------------------------
    // Mapping helpers
    // ----------------------------------------------------------------

    public ProjectDto mapToDto(Project project) {
        return ProjectDto.builder()
                .id(project.getId())
                .title(project.getTitle())
                .slug(project.getSlug())
                .shortDescription(project.getShortDescription())
                .fullDescription(project.getFullDescription())
                .category(project.getCategory())
                .tags(project.getTags())
                .clientName(project.getClientName())
                .clientUrl(project.getClientUrl())
                .projectUrl(project.getProjectUrl())
                .githubUrl(project.getGithubUrl())
                .coverImageUrl(project.getCoverImageUrl())
                .imageUrls(project.getImageUrls())
                .techStack(project.getTechStack())
                .status(project.getStatus())
                .featured(project.isFeatured())
                .sortOrder(project.getSortOrder())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }

    private Project mapToEntity(ProjectDto dto) {
        return Project.builder()
                .title(dto.getTitle())
                .shortDescription(dto.getShortDescription())
                .fullDescription(dto.getFullDescription())
                .category(dto.getCategory())
                .tags(dto.getTags())
                .clientName(dto.getClientName())
                .clientUrl(dto.getClientUrl())
                .projectUrl(dto.getProjectUrl())
                .githubUrl(dto.getGithubUrl())
                .coverImageUrl(dto.getCoverImageUrl())
                .imageUrls(dto.getImageUrls() != null ? dto.getImageUrls() : List.of())
                .techStack(dto.getTechStack() != null ? dto.getTechStack() : List.of())
                .status(dto.getStatus() != null ? dto.getStatus() : ProjectStatus.DRAFT)
                .featured(dto.isFeatured())
                .sortOrder(dto.getSortOrder())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .build();
    }

    // ----------------------------------------------------------------
    // Slug utilities
    // ----------------------------------------------------------------

    private String generateUniqueSlug(String explicitSlug, String title) {
        String base = StringUtils.hasText(explicitSlug)
                ? generateSlug(explicitSlug)
                : generateSlug(title);

        if (!projectRepository.existsBySlug(base)) {
            return base;
        }
        int counter = 1;
        String candidate;
        do {
            candidate = base + "-" + counter++;
        } while (projectRepository.existsBySlug(candidate));
        return candidate;
    }

    private String generateSlug(String input) {
        // Normalise unicode, lowercase, replace non-alphanumeric with hyphens, trim edges
        String normalised = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return normalised.toLowerCase()
                .trim()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("[\\s-]+", "-")
                .replaceAll("^-+|-+$", "");
    }
}
