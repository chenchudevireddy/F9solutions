package com.f9solutions.contact.service;

import com.f9solutions.contact.dto.ContactRequestDto;
import com.f9solutions.contact.dto.ContactResponseDto;
import com.f9solutions.contact.dto.PagedResponse;
import com.f9solutions.contact.dto.UpdateInquiryDto;
import com.f9solutions.contact.model.ContactInquiry;
import com.f9solutions.contact.model.InquiryPriority;
import com.f9solutions.contact.model.InquiryStatus;
import com.f9solutions.contact.repository.ContactInquiryRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactInquiryRepository repository;
    private final Optional<JavaMailSender> mailSender;

    @Value("${admin.email:admin@f9solutions.dev}")
    private String adminEmail;

    @Transactional
    public ContactResponseDto createInquiry(ContactRequestDto dto, String ipAddress) {
        ContactInquiry inquiry = ContactInquiry.builder()
                .name(dto.getName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .company(dto.getCompany())
                .service(dto.getService())
                .budget(dto.getBudget())
                .message(dto.getMessage())
                .status(InquiryStatus.NEW)
                .priority(InquiryPriority.NORMAL)
                .ipAddress(ipAddress)
                .source(dto.getSource())
                .build();

        ContactInquiry saved = repository.save(inquiry);
        log.info("New contact inquiry created with id={} from email={}", saved.getId(), saved.getEmail());

        sendNotificationEmail(saved);

        return mapToDto(saved);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ContactResponseDto> getAllInquiries(int page, int size, String status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<ContactInquiry> inquiryPage;

        if (StringUtils.hasText(status)) {
            try {
                InquiryStatus inquiryStatus = InquiryStatus.valueOf(status.toUpperCase());
                inquiryPage = repository.findByStatus(inquiryStatus, pageable);
            } catch (IllegalArgumentException e) {
                log.warn("Unknown status filter '{}', returning all inquiries", status);
                inquiryPage = repository.findAll(pageable);
            }
        } else {
            inquiryPage = repository.findAll(pageable);
        }

        List<ContactResponseDto> content = inquiryPage.getContent()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return PagedResponse.of(
                content,
                inquiryPage.getNumber(),
                inquiryPage.getSize(),
                inquiryPage.getTotalElements(),
                inquiryPage.getTotalPages(),
                inquiryPage.isLast()
        );
    }

    @Transactional(readOnly = true)
    public ContactResponseDto getInquiryById(Long id) {
        ContactInquiry inquiry = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inquiry not found with id: " + id));
        return mapToDto(inquiry);
    }

    @Transactional
    public ContactResponseDto updateInquiry(Long id, UpdateInquiryDto dto) {
        ContactInquiry inquiry = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inquiry not found with id: " + id));

        if (dto.getStatus() != null) {
            inquiry.setStatus(dto.getStatus());
        }
        if (dto.getPriority() != null) {
            inquiry.setPriority(dto.getPriority());
        }
        if (dto.getAssignedTo() != null) {
            inquiry.setAssignedTo(dto.getAssignedTo());
        }
        if (dto.getNotes() != null) {
            inquiry.setNotes(dto.getNotes());
        }

        ContactInquiry updated = repository.save(inquiry);
        log.info("Inquiry id={} updated: status={}, priority={}", updated.getId(), updated.getStatus(), updated.getPriority());
        return mapToDto(updated);
    }

    @Transactional
    public void deleteInquiry(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Inquiry not found with id: " + id);
        }
        repository.deleteById(id);
        log.info("Inquiry id={} deleted", id);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("total", repository.count());
        stats.put("new", repository.countByStatus(InquiryStatus.NEW));
        stats.put("inReview", repository.countByStatus(InquiryStatus.IN_REVIEW));
        stats.put("responded", repository.countByStatus(InquiryStatus.RESPONDED));
        stats.put("closed", repository.countByStatus(InquiryStatus.CLOSED));
        stats.put("newLast24Hours", repository.countNewInquiriesLast24Hours());
        return stats;
    }

    private void sendNotificationEmail(ContactInquiry inquiry) {
        if (mailSender.isEmpty()) {
            log.warn("JavaMailSender not configured — skipping email notification for inquiry id={}", inquiry.getId());
            return;
        }

        String mailUsername = System.getenv("MAIL_USERNAME");
        if (!StringUtils.hasText(mailUsername)) {
            log.warn("MAIL_USERNAME not set — skipping email notification for inquiry id={}", inquiry.getId());
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(adminEmail);
            message.setFrom(mailUsername);
            message.setReplyTo(inquiry.getEmail());
            message.setSubject(String.format("[F9 Solutions] New Inquiry #%d from %s", inquiry.getId(), inquiry.getName()));
            message.setText(buildEmailBody(inquiry));

            mailSender.get().send(message);
            log.info("Notification email sent to {} for inquiry id={}", adminEmail, inquiry.getId());
        } catch (MailException e) {
            log.warn("Failed to send notification email for inquiry id={}: {}", inquiry.getId(), e.getMessage());
        } catch (Exception e) {
            log.error("Unexpected error sending email for inquiry id={}: {}", inquiry.getId(), e.getMessage());
        }
    }

    private String buildEmailBody(ContactInquiry inquiry) {
        StringBuilder sb = new StringBuilder();
        sb.append("New contact inquiry received on F9 Solutions website.\n\n");
        sb.append("=== INQUIRY DETAILS ===\n\n");
        sb.append("ID:       ").append(inquiry.getId()).append("\n");
        sb.append("Name:     ").append(inquiry.getName()).append("\n");
        sb.append("Email:    ").append(inquiry.getEmail()).append("\n");
        if (StringUtils.hasText(inquiry.getPhone())) {
            sb.append("Phone:    ").append(inquiry.getPhone()).append("\n");
        }
        if (StringUtils.hasText(inquiry.getCompany())) {
            sb.append("Company:  ").append(inquiry.getCompany()).append("\n");
        }
        sb.append("Service:  ").append(inquiry.getService()).append("\n");
        if (inquiry.getBudget() != null) {
            sb.append("Budget:   ").append(inquiry.getBudget()).append("\n");
        }
        if (StringUtils.hasText(inquiry.getSource())) {
            sb.append("Source:   ").append(inquiry.getSource()).append("\n");
        }
        sb.append("IP:       ").append(inquiry.getIpAddress()).append("\n");
        sb.append("Received: ").append(inquiry.getCreatedAt()).append("\n\n");
        sb.append("=== MESSAGE ===\n\n");
        sb.append(inquiry.getMessage()).append("\n\n");
        sb.append("=================================================\n");
        sb.append("Manage inquiries at: https://admin.f9solutions.dev\n");
        return sb.toString();
    }

    private ContactResponseDto mapToDto(ContactInquiry inquiry) {
        return ContactResponseDto.builder()
                .id(inquiry.getId())
                .name(inquiry.getName())
                .email(inquiry.getEmail())
                .phone(inquiry.getPhone())
                .company(inquiry.getCompany())
                .service(inquiry.getService())
                .budget(inquiry.getBudget())
                .message(inquiry.getMessage())
                .status(inquiry.getStatus())
                .priority(inquiry.getPriority())
                .assignedTo(inquiry.getAssignedTo())
                .notes(inquiry.getNotes())
                .ipAddress(inquiry.getIpAddress())
                .source(inquiry.getSource())
                .createdAt(inquiry.getCreatedAt())
                .updatedAt(inquiry.getUpdatedAt())
                .build();
    }
}
