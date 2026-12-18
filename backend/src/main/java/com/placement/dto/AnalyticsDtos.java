package com.placement.dto;

import com.placement.entity.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class AnalyticsDtos {

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DashboardSummary {
        private long totalStudents;
        private long eligibleStudents;
        private long placedStudents;
        private long unplacedStudents;
        private long totalCompanies;
        private long activeDrives;
        private long totalOffers;
        private double placementPercentage;
        private BigDecimal averagePackageLpa;
        private BigDecimal highestPackageLpa;
        private List<DepartmentStat> departmentStats;
        private List<YearlyStat> yearlyStats;
        private Map<String, Long> applicationPipeline;
        private List<ActivityItem> recentActivities;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DepartmentStat {
        private Long departmentId;
        private String departmentCode;
        private String departmentName;
        private long totalStudents;
        private long eligibleStudents;
        private long placedStudents;
        private long unplacedStudents;
        private double placementPercentage;
        private long totalOffers;
        private BigDecimal highestPackageLpa;
        private BigDecimal averagePackageLpa;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class YearlyStat {
        private String academicYear;
        private long drivesCount;
        private long applicationsCount;
        private long offersCount;
        private long placedStudentsCount;
        private BigDecimal averagePackageLpa;
        private BigDecimal highestPackageLpa;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ActivityItem {
        private String title;
        private String subtitle;
        private String status;
        private LocalDateTime timestamp;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class NotificationDto {
        private Long id;
        private String title;
        private String message;
        private NotificationType type;
        private Boolean isRead;
        private Boolean emailSent;
        private LocalDateTime createdAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class AuditLogDto {
        private Long id;
        private String actorUsername;
        private String actorRole;
        private String action;
        private String entityType;
        private String entityId;
        private String details;
        private String ipAddress;
        private LocalDateTime createdAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PageResponse<T> {
        private List<T> content;
        private int page;
        private int size;
        private long totalElements;
        private int totalPages;
        private boolean last;

        public static <T> PageResponse<T> from(Page<T> p) {
            return PageResponse.<T>builder()
                    .content(p.getContent())
                    .page(p.getNumber())
                    .size(p.getSize())
                    .totalElements(p.getTotalElements())
                    .totalPages(p.getTotalPages())
                    .last(p.isLast())
                    .build();
        }
    }
}
