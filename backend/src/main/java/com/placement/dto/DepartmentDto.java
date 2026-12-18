package com.placement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class DepartmentDto {
    private Long id;

    @NotBlank(message = "Department code is required")
    @Size(max = 20)
    private String code;

    @NotBlank(message = "Department name is required")
    @Size(max = 120)
    private String name;

    private String hodName;
}
