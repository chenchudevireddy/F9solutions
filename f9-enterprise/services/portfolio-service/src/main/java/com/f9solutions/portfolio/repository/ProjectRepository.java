package com.f9solutions.portfolio.repository;

import com.f9solutions.portfolio.model.Project;
import com.f9solutions.portfolio.model.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByStatusOrderBySortOrderAsc(ProjectStatus status);

    List<Project> findByFeaturedTrueAndStatus(ProjectStatus status);

    Optional<Project> findBySlug(String slug);

    Page<Project> findByCategoryAndStatus(String category, ProjectStatus status, Pageable pageable);

    boolean existsBySlug(String slug);
}
