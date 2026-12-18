package com.f9solutions.portfolio.repository;

import com.f9solutions.portfolio.model.Testimonial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestimonialRepository extends JpaRepository<Testimonial, Long> {

    List<Testimonial> findByActiveTrue();

    List<Testimonial> findByFeaturedTrueAndActiveTrue();
}
