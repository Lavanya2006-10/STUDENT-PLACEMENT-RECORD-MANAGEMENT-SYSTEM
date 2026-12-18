package com.placement.repository;

import com.placement.entity.Application;
import com.placement.entity.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByStudentIdAndDriveId(Long studentId, Long driveId);
    Optional<Application> findByStudentIdAndDriveId(Long studentId, Long driveId);
    List<Application> findByStudentIdOrderByAppliedAtDesc(Long studentId);
    long countByStatus(ApplicationStatus status);

    @Query("""
            SELECT a FROM Application a
            WHERE (:driveId IS NULL OR a.drive.id = :driveId)
              AND (:companyId IS NULL OR a.company.id = :companyId)
              AND (:studentId IS NULL OR a.student.id = :studentId)
              AND (:status IS NULL OR a.status = :status)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(a.student.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(a.student.registerNumber) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(a.company.name) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(a.drive.driveName) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Application> searchApplications(
            @Param("driveId") Long driveId,
            @Param("companyId") Long companyId,
            @Param("studentId") Long studentId,
            @Param("status") ApplicationStatus status,
            @Param("search") String search,
            Pageable pageable
    );

    List<Application> findTop10ByOrderByUpdatedAtDesc();
}
