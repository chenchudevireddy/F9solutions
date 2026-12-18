package com.f9solutions.contact.dto;

import com.f9solutions.contact.model.InquiryPriority;
import com.f9solutions.contact.model.InquiryStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateInquiryDto {

    private InquiryStatus status;
    private InquiryPriority priority;
    private String assignedTo;
    private String notes;
}
