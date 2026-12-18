package com.f9solutions.portfolio.controller;

import com.f9solutions.portfolio.dto.ApiResponse;
import com.f9solutions.portfolio.dto.ProjectDto;
import com.f9solutions.portfolio.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/portfolio/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    // ----------------------------------------------------------------
    // Public endpoints
    // ----------------------------------------------------------------

    /**
     * Returns published projects, optionally filtered by category.
     * Supports pagination via ?page=&size= query params.
     */
    @GetMapping
    public ResponseEntity<ApiResponse<?>> getProjects(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {

        if (StringUtils.hasText(category)) {
            Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "sortOrder"));
            Page<ProjectDto> projectPage = projectService.getByCategory(category, pageable);
            return ResponseEntity.ok(ApiResponse.success(
                    "Projects in category: " + category, projectPage));
        }

        List<ProjectDto> projects = projectService.getAllPublished();
        return ResponseEntity.ok(ApiResponse.success("Published projects", projects));
    }

    /**
     * Returns the featured/highlighted published projects.
     */
    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<ProjectDto>>> getFeatured() {
        List<ProjectDto> featured = projectService.getFeatured();
        return ResponseEntity.ok(ApiResponse.success("Featured projects", featured));
    }

    /**
     * Returns a single project by its URL slug.
     */
    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<ProjectDto>> getBySlug(@PathVariable String slug) {
        ProjectDto project = projectService.getBySlug(slug);
        return ResponseEntity.ok(ApiResponse.success(project));
    }

    // ----------------------------------------------------------------
    // Admin endpoints
    // ----------------------------------------------------------------

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectDto>> createProject(
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @Valid @RequestBody ProjectDto dto) {

        requireAdminRole(roles);
        ProjectDto created = projectService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Project created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProjectDto>> updateProject(
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @PathVariable Long id,
            @RequestBody ProjectDto dto) {

        requireAdminRole(roles);
        ProjectDto updated = projectService.update(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Project updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProject(
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @PathVariable Long id) {

        requireAdminRole(roles);
        projectService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Project deleted successfully", null));
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    private void requireAdminRole(String roles) {
        if (!StringUtils.hasText(roles) || !roles.contains("ADMIN")) {
            throw new AccessDeniedException("Admin role required");
        }
    }

    public static class AccessDeniedException extends RuntimeException {
        public AccessDeniedException(String message) {
            super(message);
        }
    }
}
