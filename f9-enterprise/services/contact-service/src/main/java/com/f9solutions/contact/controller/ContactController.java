package com.f9solutions.contact.controller;

import com.f9solutions.contact.dto.ApiResponse;
import com.f9solutions.contact.dto.ContactRequestDto;
import com.f9solutions.contact.dto.ContactResponseDto;
import com.f9solutions.contact.dto.PagedResponse;
import com.f9solutions.contact.dto.UpdateInquiryDto;
import com.f9solutions.contact.service.ContactService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/contact")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    private static final List<String> AVAILABLE_SERVICES = List.of(
            "Web Application Development",
            "Mobile App Development",
            "Enterprise Software",
            "Cloud Solutions & DevOps",
            "UI/UX Design",
            "API Integration",
            "Database Design & Optimization",
            "Consulting & Code Review",
            "Maintenance & Support",
            "Other"
    );

    // ----------------------------------------------------------------
    // Public endpoints
    // ----------------------------------------------------------------

    /**
     * Submit a new contact inquiry. Open to the public.
     */
    @PostMapping("/inquiries")
    public ResponseEntity<ApiResponse<ContactResponseDto>> createInquiry(
            @Valid @RequestBody ContactRequestDto dto,
            HttpServletRequest request) {

        String ipAddress = extractClientIp(request);
        ContactResponseDto created = contactService.createInquiry(dto, ipAddress);
        log.info("Contact inquiry submitted by {} from IP {}", dto.getEmail(), ipAddress);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Your inquiry has been received. We will get back to you shortly.", created));
    }

    /**
     * Returns the list of service offerings shown on the contact form.
     */
    @GetMapping("/services")
    public ResponseEntity<ApiResponse<List<String>>> getServices() {
        return ResponseEntity.ok(ApiResponse.success("Available services", AVAILABLE_SERVICES));
    }

    // ----------------------------------------------------------------
    // Admin endpoints – require ADMIN role in X-User-Roles header
    // ----------------------------------------------------------------

    /**
     * Paginated list of all inquiries, optionally filtered by status.
     */
    @GetMapping("/inquiries")
    public ResponseEntity<ApiResponse<PagedResponse<ContactResponseDto>>> getAllInquiries(
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String status) {

        requireAdminRole(roles);
        PagedResponse<ContactResponseDto> response = contactService.getAllInquiries(page, size, status);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get a single inquiry by ID.
     */
    @GetMapping("/inquiries/{id}")
    public ResponseEntity<ApiResponse<ContactResponseDto>> getInquiryById(
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @PathVariable Long id) {

        requireAdminRole(roles);
        ContactResponseDto dto = contactService.getInquiryById(id);
        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    /**
     * Update an inquiry's status, priority, assignee or notes.
     */
    @PutMapping("/inquiries/{id}")
    public ResponseEntity<ApiResponse<ContactResponseDto>> updateInquiry(
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @PathVariable Long id,
            @RequestBody UpdateInquiryDto dto) {

        requireAdminRole(roles);
        ContactResponseDto updated = contactService.updateInquiry(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Inquiry updated successfully", updated));
    }

    /**
     * Delete an inquiry permanently.
     */
    @DeleteMapping("/inquiries/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteInquiry(
            @RequestHeader(value = "X-User-Roles", required = false) String roles,
            @PathVariable Long id) {

        requireAdminRole(roles);
        contactService.deleteInquiry(id);
        return ResponseEntity.ok(ApiResponse.success("Inquiry deleted successfully", null));
    }

    /**
     * Dashboard stats: counts by status.
     */
    @GetMapping("/inquiries/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats(
            @RequestHeader(value = "X-User-Roles", required = false) String roles) {

        requireAdminRole(roles);
        Map<String, Object> stats = contactService.getStats();
        return ResponseEntity.ok(ApiResponse.success("Inquiry statistics", stats));
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    private void requireAdminRole(String roles) {
        if (!StringUtils.hasText(roles) || !roles.contains("ADMIN")) {
            throw new AccessDeniedException("Admin role required");
        }
    }

    private String extractClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(xForwardedFor)) {
            // X-Forwarded-For may contain multiple IPs; the first is the original client
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(xRealIp)) {
            return xRealIp.trim();
        }
        return request.getRemoteAddr();
    }

    // ----------------------------------------------------------------
    // Inner exception class for role checking
    // ----------------------------------------------------------------

    public static class AccessDeniedException extends RuntimeException {
        public AccessDeniedException(String message) {
            super(message);
        }
    }
}
