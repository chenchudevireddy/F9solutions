package com.f9solutions.contact.repository;

import com.f9solutions.contact.model.ContactInquiry;
import com.f9solutions.contact.model.InquiryPriority;
import com.f9solutions.contact.model.InquiryStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactInquiryRepository extends JpaRepository<ContactInquiry, Long> {

    Page<ContactInquiry> findByStatus(InquiryStatus status, Pageable pageable);

    Page<ContactInquiry> findByPriority(InquiryPriority priority, Pageable pageable);

    List<ContactInquiry> findByEmailOrderByCreatedAtDesc(String email);

    long countByStatus(InquiryStatus status);

    @Query("SELECT COUNT(c) FROM ContactInquiry c " +
           "WHERE c.status = com.f9solutions.contact.model.InquiryStatus.NEW " +
           "AND c.createdAt >= (CURRENT_TIMESTAMP - 1 DAY)")
    long countNewInquiriesLast24Hours();
}
