package com.f9solutions.portfolio.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "testimonials", indexes = {
        @Index(name = "idx_testimonial_active", columnList = "active"),
        @Index(name = "idx_testimonial_featured", columnList = "featured")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Testimonial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "client_name", nullable = false, length = 150)
    private String clientName;

    @Column(name = "client_role", length = 100)
    private String clientRole;

    @Column(name = "client_company", length = 150)
    private String clientCompany;

    @Column(name = "client_avatar_url", length = 1000)
    private String clientAvatarUrl;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    /**
     * Star rating 1–5.
     */
    @Column(nullable = false)
    @Builder.Default
    private int rating = 5;

    @Column(nullable = false)
    @Builder.Default
    private boolean featured = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    /**
     * Optional FK reference to the related project (stored as plain Long,
     * no hard FK constraint so the portfolio service stays self-contained).
     */
    @Column(name = "project_id")
    private Long projectId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
