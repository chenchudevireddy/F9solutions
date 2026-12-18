package com.f9solutions.portfolio.dto;

import com.f9solutions.portfolio.model.ProjectStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProjectDto {

    private Long id;

    @NotBlank(message = "Project title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    /** Slug is auto-generated from the title on create; can be supplied explicitly on update. */
    private String slug;

    @Size(max = 500, message = "Short description must not exceed 500 characters")
    private String shortDescription;

    private String fullDescription;

    @NotBlank(message = "Category is required")
    @Size(max = 100, message = "Category must not exceed 100 characters")
    private String category;

    /** Comma-separated tag string, e.g. "React,Node.js,PostgreSQL" */
    private String tags;

    private String clientName;
    private String clientUrl;
    private String projectUrl;
    private String githubUrl;
    private String coverImageUrl;

    @Builder.Default
    private List<String> imageUrls = new ArrayList<>();

    @Builder.Default
    private List<String> techStack = new ArrayList<>();

    private ProjectStatus status;

    @Builder.Default
    private boolean featured = false;

    @Builder.Default
    private int sortOrder = 0;

    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
