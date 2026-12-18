package com.placement.repository;

import com.placement.entity.PlacementResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlacementResultRepository extends JpaRepository<PlacementResult, Long> {
    Optional<PlacementResult> findByApplicationId(Long applicationId);
    List<PlacementResult> findByStudentIdOrderBySelectedAtDesc(Long studentId);
    List<PlacementResult> findTop10ByOrderByCreatedAtDesc();

    @Query("""
            SELECT r FROM PlacementResult r
            WHERE (:academicYear IS NULL OR :academicYear = '' OR r.drive.academicYear = :academicYear)
              AND (:departmentId IS NULL OR r.student.department.id = :departmentId)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(r.student.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(r.student.registerNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(r.company.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(r.jobRole) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<PlacementResult> searchResults(
            @Param("academicYear") String academicYear,
            @Param("departmentId") Long departmentId,
            @Param("search") String search,
            Pageable pageable
    );
}
