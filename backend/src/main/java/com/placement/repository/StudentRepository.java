package com.placement.repository;

import com.placement.entity.Student;
import com.placement.entity.enums.PlacementStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUserId(Long userId);
    Optional<Student> findByRegisterNumberIgnoreCase(String registerNumber);
    Optional<Student> findByEmailIgnoreCase(String email);
    boolean existsByRegisterNumberIgnoreCase(String registerNumber);
    boolean existsByEmailIgnoreCase(String email);

    long countByPlacementStatus(PlacementStatus status);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.cgpa >= :minCgpa AND s.backlogCount <= :maxBacklogs")
    long countEligibleStudents(@Param("minCgpa") BigDecimal minCgpa, @Param("maxBacklogs") int maxBacklogs);

    @Query("""
            SELECT s FROM Student s
            WHERE (:departmentId IS NULL OR s.department.id = :departmentId)
              AND (:graduationYear IS NULL OR s.graduationYear = :graduationYear)
              AND (:placementStatus IS NULL OR s.placementStatus = :placementStatus)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(s.registerNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(s.email) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(s.skills, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Student> searchStudents(
            @Param("departmentId") Long departmentId,
            @Param("graduationYear") Integer graduationYear,
            @Param("placementStatus") PlacementStatus placementStatus,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("""
            SELECT s FROM Student s
            WHERE (:departmentId IS NULL OR s.department.id = :departmentId)
              AND (:graduationYear IS NULL OR s.graduationYear = :graduationYear)
              AND (:placementStatus IS NULL OR s.placementStatus = :placementStatus)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(s.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(s.registerNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(s.email) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(s.skills, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY s.registerNumber ASC
            """)
    List<Student> searchStudentsForExport(
            @Param("departmentId") Long departmentId,
            @Param("graduationYear") Integer graduationYear,
            @Param("placementStatus") PlacementStatus placementStatus,
            @Param("search") String search
    );

    @Query("SELECT DISTINCT s.graduationYear FROM Student s ORDER BY s.graduationYear DESC")
    List<Integer> findDistinctGraduationYears();
}
