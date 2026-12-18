package com.placement.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RegisterStudentRequest {
    @NotBlank(message = "Register number is required")
    @Size(max = 40)
    private String registerNumber;

    @NotBlank(message = "Student name is required")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email address is required")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 64, message = "Password must be 6-64 characters")
    private String password;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$", message = "Invalid phone number")
    private String phone;

    @NotNull(message = "Department is required")
    private Long departmentId;

    @NotNull(message = "Year of study is required")
    @Min(1) @Max(5)
    private Integer yearOfStudy;

    @NotNull(message = "CGPA is required")
    @DecimalMin("0.00") @DecimalMax("10.00")
    private BigDecimal cgpa;

    @NotNull(message = "10th percentage is required")
    @DecimalMin("0.00") @DecimalMax("100.00")
    private BigDecimal tenthPercentage;

    @NotNull(message = "12th percentage is required")
    @DecimalMin("0.00") @DecimalMax("100.00")
    private BigDecimal twelfthPercentage;

    @NotNull(message = "Backlog count is required")
    @Min(0) @Max(30)
    private Integer backlogCount;

    @NotNull(message = "Graduation year is required")
    @Min(2020) @Max(2035)
    private Integer graduationYear;

    private String skills;
}
