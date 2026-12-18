package com.f9solutions.portfolio.service;

import com.f9solutions.portfolio.dto.TestimonialDto;
import com.f9solutions.portfolio.model.Testimonial;
import com.f9solutions.portfolio.repository.TestimonialRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TestimonialService {

    private final TestimonialRepository testimonialRepository;

    @Transactional(readOnly = true)
    public List<TestimonialDto> getAll() {
        return testimonialRepository.findByActiveTrue()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TestimonialDto> getFeatured() {
        return testimonialRepository.findByFeaturedTrueAndActiveTrue()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public TestimonialDto create(TestimonialDto dto) {
        Testimonial testimonial = mapToEntity(dto);
        Testimonial saved = testimonialRepository.save(testimonial);
        log.info("Testimonial created: id={}, client={}", saved.getId(), saved.getClientName());
        return mapToDto(saved);
    }

    @Transactional
    public TestimonialDto update(Long id, TestimonialDto dto) {
        Testimonial existing = testimonialRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Testimonial not found with id: " + id));

        if (dto.getClientName() != null)       existing.setClientName(dto.getClientName());
        if (dto.getClientRole() != null)       existing.setClientRole(dto.getClientRole());
        if (dto.getClientCompany() != null)    existing.setClientCompany(dto.getClientCompany());
        if (dto.getClientAvatarUrl() != null)  existing.setClientAvatarUrl(dto.getClientAvatarUrl());
        if (dto.getText() != null)             existing.setText(dto.getText());
        if (dto.getRating() >= 1 && dto.getRating() <= 5) existing.setRating(dto.getRating());
        existing.setFeatured(dto.isFeatured());
        existing.setActive(dto.isActive());
        if (dto.getProjectId() != null)        existing.setProjectId(dto.getProjectId());

        Testimonial saved = testimonialRepository.save(existing);
        log.info("Testimonial updated: id={}", saved.getId());
        return mapToDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!testimonialRepository.existsById(id)) {
            throw new EntityNotFoundException("Testimonial not found with id: " + id);
        }
        testimonialRepository.deleteById(id);
        log.info("Testimonial deleted: id={}", id);
    }

    // ----------------------------------------------------------------
    // Mapping helpers
    // ----------------------------------------------------------------

    private TestimonialDto mapToDto(Testimonial t) {
        return TestimonialDto.builder()
                .id(t.getId())
                .clientName(t.getClientName())
                .clientRole(t.getClientRole())
                .clientCompany(t.getClientCompany())
                .clientAvatarUrl(t.getClientAvatarUrl())
                .text(t.getText())
                .rating(t.getRating())
                .featured(t.isFeatured())
                .active(t.isActive())
                .projectId(t.getProjectId())
                .createdAt(t.getCreatedAt())
                .build();
    }

    private Testimonial mapToEntity(TestimonialDto dto) {
        return Testimonial.builder()
                .clientName(dto.getClientName())
                .clientRole(dto.getClientRole())
                .clientCompany(dto.getClientCompany())
                .clientAvatarUrl(dto.getClientAvatarUrl())
                .text(dto.getText())
                .rating(dto.getRating())
                .featured(dto.isFeatured())
                .active(dto.isActive())
                .projectId(dto.getProjectId())
                .build();
    }
}
