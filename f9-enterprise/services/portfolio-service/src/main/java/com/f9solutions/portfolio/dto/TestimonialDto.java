package com.f9solutions.portfolio.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TestimonialDto {

    private Long id;

    @NotBlank(message = "Client name is required")
    @Size(max = 150, message = "Client name must not exceed 150 characters")
    private String clientName;

    @Size(max = 100, message = "Client role must not exceed 100 characters")
    private String clientRole;

    @Size(max = 150, message = "Company name must not exceed 150 characters")
    private String clientCompany;

    private String clientAvatarUrl;

    @NotBlank(message = "Testimonial text is required")
    private String text;

    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must not exceed 5")
    @Builder.Default
    private int rating = 5;

    @Builder.Default
    private boolean featured = false;

    @Builder.Default
    private boolean active = true;

    private Long projectId;
    private LocalDateTime createdAt;
}
