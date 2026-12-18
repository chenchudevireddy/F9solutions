package com.f9solutions.contact.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "contact_inquiries", indexes = {
        @Index(name = "idx_contact_status", columnList = "status"),
        @Index(name = "idx_contact_email", columnList = "email"),
        @Index(name = "idx_contact_created_at", columnList = "created_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactInquiry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(length = 20)
    private String phone;

    @Column(length = 100)
    private String company;

    @Column(nullable = false, length = 150)
    private String service;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private BudgetRange budget;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private InquiryStatus status = InquiryStatus.NEW;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    @Builder.Default
    private InquiryPriority priority = InquiryPriority.NORMAL;

    @Column(length = 150)
    private String assignedTo;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(length = 50)
    private String ipAddress;

    @Column(length = 100)
    private String source;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
