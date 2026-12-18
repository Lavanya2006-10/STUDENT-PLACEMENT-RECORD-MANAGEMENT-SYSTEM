package com.placement.dto;

import com.placement.entity.enums.PlacementStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class StudentDtos {

    @Data
    public static class StudentRequest {
        @NotBlank(message = "Register number is required")
        @Size(max = 40)
        private String registerNumber;

        @NotBlank(message = "Student name is required")
        @Size(max = 150)
        private String name;

        @NotBlank(message = "Email is required")
        @Email
        private String email;

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$", message = "Invalid phone number")
        private String phone;

        @NotNull(message = "Department is required")
        private Long departmentId;

        @NotNull @Min(1) @Max(5)
        private Integer yearOfStudy;

        @NotNull @DecimalMin("0.00") @DecimalMax("10.00")
        private BigDecimal cgpa;

        @NotNull @DecimalMin("0.00") @DecimalMax("100.00")
        private BigDecimal tenthPercentage;

        @NotNull @DecimalMin("0.00") @DecimalMax("100.00")
        private BigDecimal twelfthPercentage;

        @NotNull @Min(0) @Max(30)
        private Integer backlogCount;

        @NotNull @Min(2020) @Max(2035)
        private Integer graduationYear;

        private String skills;

        private PlacementStatus placementStatus;

        // Optional password when admin creates a student login account
        private String password;
    }

    @Data
    public static class StudentSelfUpdateRequest {
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$", message = "Invalid phone number")
        private String phone;

        private String skills;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class ResumeResponse {
        private Long id;
        private String originalFileName;
        private Long fileSize;
        private String contentType;
        private Boolean isPrimary;
        private LocalDateTime uploadedAt;
        private String downloadUrl;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class StudentResponse {
        private Long id;
        private Long userId;
        private String registerNumber;
        private String name;
        private String email;
        private String phone;
        private Long departmentId;
        private String departmentCode;
        private String departmentName;
        private Integer yearOfStudy;
        private BigDecimal cgpa;
        private BigDecimal tenthPercentage;
        private BigDecimal twelfthPercentage;
        private Integer backlogCount;
        private Integer graduationYear;
        private String skills;
        private String photoUrl;
        private PlacementStatus placementStatus;
        private ResumeResponse primaryResume;
        private List<ResumeResponse> resumes;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }
}
