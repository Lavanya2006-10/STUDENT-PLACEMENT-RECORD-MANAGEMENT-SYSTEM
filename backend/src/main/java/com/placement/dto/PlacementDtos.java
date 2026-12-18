package com.placement.dto;

import com.placement.entity.enums.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class PlacementDtos {

    @Data
    public static class DriveRequest {
        @NotBlank(message = "Drive name is required")
        private String driveName;

        @NotBlank(message = "Academic year is required")
        private String academicYear;

        @NotNull(message = "Company is required")
        private Long companyId;

        @NotNull(message = "Drive date is required")
        private LocalDate driveDate;

        @NotBlank(message = "Venue is required")
        private String venue;

        private DriveMode mode = DriveMode.ON_CAMPUS;
        private String eligibilityNotes;
        private DriveStatus status = DriveStatus.UPCOMING;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class DriveResponse {
        private Long id;
        private String driveName;
        private String academicYear;
        private CompanyDtos.CompanyResponse company;
        private LocalDate driveDate;
        private String venue;
        private DriveMode mode;
        private String eligibilityNotes;
        private DriveStatus status;
        private Long totalApplications;
        private Long selectedCount;
        private Boolean eligible;
        private List<String> eligibilityReasons;
        private Boolean alreadyApplied;
        private ApplicationStatus myApplicationStatus;
        private LocalDateTime createdAt;
    }

    @Data
    public static class ApplyRequest {
        @NotNull(message = "Placement drive ID is required")
        private Long driveId;
        private Long resumeId;
        private String remarks;
    }

    @Data
    public static class UpdateApplicationStatusRequest {
        @NotNull(message = "Application status is required")
        private ApplicationStatus status;
        private String remarks;
        private BigDecimal offeredPackageLpa;
        private String jobRoleOverride;
    }

    @Data
    public static class InterviewRoundRequest {
        @NotNull(message = "Round type is required")
        private RoundType roundType;

        @NotBlank(message = "Round name is required")
        private String roundName;

        private LocalDateTime scheduledAt;
        private String venueOrLink;
        private BigDecimal score;
        private BigDecimal maxScore;
        private RoundResult result = RoundResult.PENDING;
        private String feedback;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class InterviewRoundResponse {
        private Long id;
        private Long applicationId;
        private RoundType roundType;
        private String roundName;
        private LocalDateTime scheduledAt;
        private String venueOrLink;
        private BigDecimal score;
        private BigDecimal maxScore;
        private RoundResult result;
        private String feedback;
        private LocalDateTime updatedAt;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PlacementResultResponse {
        private Long id;
        private Long applicationId;
        private Long studentId;
        private String studentName;
        private String registerNumber;
        private String departmentCode;
        private Long companyId;
        private String companyName;
        private Long driveId;
        private String driveName;
        private String academicYear;
        private BigDecimal packageLpa;
        private String jobRole;
        private String offerLetterUrl;
        private OfferStatus offerStatus;
        private LocalDate selectedAt;
    }

    @Data
    public static class OfferStatusUpdateRequest {
        @NotNull
        private OfferStatus offerStatus;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ApplicationResponse {
        private Long id;
        private Long studentId;
        private String studentName;
        private String registerNumber;
        private String departmentCode;
        private BigDecimal studentCgpa;
        private Integer studentBacklogs;
        private Long driveId;
        private String driveName;
        private String academicYear;
        private LocalDate driveDate;
        private Long companyId;
        private String companyName;
        private String jobRole;
        private BigDecimal salaryPackageLpa;
        private Long resumeId;
        private String resumeDownloadUrl;
        private ApplicationStatus status;
        private String remarks;
        private LocalDateTime appliedAt;
        private LocalDateTime updatedAt;
        private List<InterviewRoundResponse> interviewRounds;
        private PlacementResultResponse placementResult;
    }
}
