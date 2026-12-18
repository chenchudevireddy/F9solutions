package com.f9solutions.portfolio.controller;

import com.f9solutions.portfolio.dto.ApiResponse;
import com.f9solutions.portfolio.dto.TestimonialDto;
import com.f9solutions.portfolio.service.TestimonialService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/portfolio/testimonials")
@RequiredArgsConstructor
public class TestimonialController {

    private final TestimonialService testimonialService;

    // ----------------------------------------------------------------
    // Public endpoints
    // ----------------------------------------------------------------

    @GetMapping
    public ResponseEntity<ApiResponse<List<TestimonialDto>>> getAll() {
        List<TestimonialDto> testimonials = testimonialService.getAll();
        return ResponseEntity.ok(ApiResponse.success("Active testimonials", testimonials));
    }

    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<TestimonialDto>>> getFeatured() {
        List<TestimonialDto> featured = testimonialService.getFeatured();
        return ResponseEntity.ok(ApiResponse.success("Featured testimonials", featured));
    }

    // ----------------------------------------------------------------
    // Admin endpoints
    // ----------------------------------------------------------------

    @PostMapping
    public ResponseEntity<ApiResponse<TestimonialDto>> createTestimonial(
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @Valid @RequestBody TestimonialDto dto) {

        requireAdminRole(roles);
        TestimonialDto created = testimonialService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Testimonial created successfully", created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TestimonialDto>> updateTestimonial(
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @PathVariable Long id,
            @RequestBody TestimonialDto dto) {

        requireAdminRole(roles);
        TestimonialDto updated = testimonialService.update(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Testimonial updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTestimonial(
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @PathVariable Long id) {

        requireAdminRole(roles);
        testimonialService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Testimonial deleted successfully", null));
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    private void requireAdminRole(String roles) {
        if (!StringUtils.hasText(roles) || !roles.contains("ADMIN")) {
            throw new ProjectController.AccessDeniedException("Admin role required");
        }
    }
}
