package com.placement.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class CompanyDtos {

    @Data
    public static class CompanyRequest {
        @NotBlank(message = "Company name is required")
        @Size(max = 150)
        private String name;

        private String industry;
        private String website;
        private String description;

        @NotBlank(message = "HR name is required")
        private String hrName;

        @NotBlank(message = "HR email is required")
        @Email
        private String hrEmail;

        @NotBlank(message = "HR phone is required")
        private String hrPhone;

        @NotBlank(message = "Job role is required")
        private String jobRole;

        private String jobDescription;

        @NotNull(message = "Salary package (LPA) is required")
        @DecimalMin("0.50") @DecimalMax("200.00")
        private BigDecimal salaryPackageLpa;

        @NotBlank(message = "Job location is required")
        private String jobLocation;

        private String requiredSkills;

        @NotNull(message = "Minimum CGPA is required")
        @DecimalMin("0.00") @DecimalMax("10.00")
        private BigDecimal minCgpa;

        @NotNull(message = "Maximum allowed backlogs is required")
        @Min(0) @Max(20)
        private Integer maxBacklogs;

        @NotNull(message = "Application deadline is required")
        private LocalDate applicationDeadline;

        private Boolean active = true;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class CompanyResponse {
        private Long id;
        private String name;
        private String industry;
        private String website;
        private String description;
        private String hrName;
        private String hrEmail;
        private String hrPhone;
        private String jobRole;
        private String jobDescription;
        private BigDecimal salaryPackageLpa;
        private String jobLocation;
        private String requiredSkills;
        private BigDecimal minCgpa;
        private Integer maxBacklogs;
        private LocalDate applicationDeadline;
        private Boolean active;
        private LocalDateTime createdAt;

        // Populated for student view
        private Boolean eligible;
        private List<String> eligibilityReasons;
    }
}
