package com.placement.repository;

import com.placement.entity.PlacementDrive;
import com.placement.entity.enums.DriveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlacementDriveRepository extends JpaRepository<PlacementDrive, Long> {
    @Query("""
            SELECT d FROM PlacementDrive d
            WHERE (:academicYear IS NULL OR :academicYear = '' OR d.academicYear = :academicYear)
              AND (:status IS NULL OR d.status = :status)
              AND (:companyId IS NULL OR d.company.id = :companyId)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(d.driveName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(d.company.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(d.company.jobRole) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(d.venue) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<PlacementDrive> searchDrives(
            @Param("academicYear") String academicYear,
            @Param("status") DriveStatus status,
            @Param("companyId") Long companyId,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("SELECT DISTINCT d.academicYear FROM PlacementDrive d ORDER BY d.academicYear DESC")
    List<String> findDistinctAcademicYears();
}
