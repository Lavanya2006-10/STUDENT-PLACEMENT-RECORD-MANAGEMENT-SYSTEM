package com.placement.repository;

import com.placement.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    @Query("""
            SELECT a FROM AuditLog a
            WHERE (:action IS NULL OR :action = '' OR a.action = :action)
              AND (:entityType IS NULL OR :entityType = '' OR a.entityType = :entityType)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(a.actorUsername) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(a.action) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(a.entityType) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(COALESCE(a.details, '')) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<AuditLog> searchLogs(
            @Param("action") String action,
            @Param("entityType") String entityType,
            @Param("search") String search,
            Pageable pageable
    );
}
