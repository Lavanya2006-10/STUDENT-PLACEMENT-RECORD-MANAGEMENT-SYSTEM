package com.placement.repository;

import com.placement.entity.Company;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    boolean existsByNameIgnoreCaseAndJobRoleIgnoreCase(String name, String jobRole);

    @Query("""
            SELECT c FROM Company c
            WHERE (:activeOnly = false OR c.active = true)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.jobRole) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.jobLocation) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(c.requiredSkills, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Company> searchCompanies(
            @Param("activeOnly") boolean activeOnly,
            @Param("search") String search,
            Pageable pageable
    );

    List<Company> findByActiveTrueOrderByNameAsc();
}
