package com.f9solutions.contact.dto;

import com.f9solutions.contact.model.BudgetRange;
import com.f9solutions.contact.model.InquiryPriority;
import com.f9solutions.contact.model.InquiryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactResponseDto {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private String company;
    private String service;
    private BudgetRange budget;
    private String message;
    private InquiryStatus status;
    private InquiryPriority priority;
    private String assignedTo;
    private String notes;
    private String ipAddress;
    private String source;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
