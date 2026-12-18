package com.placement.controller;

import com.placement.dto.DepartmentDto;
import com.placement.entity.Department;
import com.placement.exception.DuplicateResourceException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.repository.DepartmentRepository;
import com.placement.service.AuditLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentRepository departmentRepository;
    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<List<DepartmentDto>> listAll() {
        List<DepartmentDto> list = departmentRepository.findAll().stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(list);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DepartmentDto> create(@Valid @RequestBody DepartmentDto dto) {
        String code = dto.getCode().trim().toUpperCase();
        String name = dto.getName().trim();
        if (departmentRepository.existsByCodeIgnoreCase(code) || departmentRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Department code or name already exists.");
        }
        Department dept = departmentRepository.save(Department.builder()
                .code(code)
                .name(name)
                .hodName(dto.getHodName())
                .build());
        auditLogService.log("CREATE_DEPARTMENT", "DEPARTMENT", dept.getId(), "Created department " + code);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(dept));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DepartmentDto> update(@PathVariable Long id, @Valid @RequestBody DepartmentDto dto) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        dept.setCode(dto.getCode().trim().toUpperCase());
        dept.setName(dto.getName().trim());
        dept.setHodName(dto.getHodName());
        dept = departmentRepository.save(dept);
        auditLogService.log("UPDATE_DEPARTMENT", "DEPARTMENT", dept.getId(), "Updated department " + dept.getCode());
        return ResponseEntity.ok(toDto(dept));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        String code = dept.getCode();
        departmentRepository.delete(dept);
        auditLogService.log("DELETE_DEPARTMENT", "DEPARTMENT", id, "Deleted department " + code);
        return ResponseEntity.noContent().build();
    }

    private DepartmentDto toDto(Department d) {
        return DepartmentDto.builder()
                .id(d.getId())
                .code(d.getCode())
                .name(d.getName())
                .hodName(d.getHodName())
                .build();
    }
}
