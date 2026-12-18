package com.placement.controller;

import com.placement.dto.AnalyticsDtos;
import com.placement.dto.StudentDtos;
import com.placement.entity.enums.PlacementStatus;
import com.placement.entity.enums.Role;
import com.placement.security.UserPrincipal;
import com.placement.service.AuditLogService;
import com.placement.service.ReportExportService;
import com.placement.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;
    private final ReportExportService reportExportService;
    private final AuditLogService auditLogService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<AnalyticsDtos.PageResponse<StudentDtos.StudentResponse>> listStudents(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Integer graduationYear,
            @RequestParam(required = false) PlacementStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = Sort.by("asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(studentService.searchStudents(departmentId, graduationYear, status, search, pageable));
    }

    @GetMapping("/batches")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<List<Integer>> getBatches() {
        return ResponseEntity.ok(studentService.getGraduationYears());
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentDtos.StudentResponse> getMyProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(studentService.getStudentByUserId(principal.getId()));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentDtos.StudentResponse> updateMyProfile(
            @AuthenticationPrincipal UserPrincipal principal,
            @Valid @RequestBody StudentDtos.StudentSelfUpdateRequest req
    ) {
        return ResponseEntity.ok(studentService.updateSelfProfile(principal.getId(), req));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<StudentDtos.StudentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<StudentDtos.StudentResponse> create(@Valid @RequestBody StudentDtos.StudentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<StudentDtos.StudentResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody StudentDtos.StudentRequest req
    ) {
        return ResponseEntity.ok(studentService.updateStudent(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StudentDtos.StudentResponse> uploadPhoto(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        verifyStudentAccess(id, principal);
        return ResponseEntity.ok(studentService.uploadPhoto(id, file));
    }

    @PostMapping(value = "/{id}/resumes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StudentDtos.ResumeResponse> uploadResume(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "true") boolean makePrimary,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        verifyStudentAccess(id, principal);
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.uploadResume(id, file, makePrimary));
    }

    @PatchMapping("/{id}/resumes/{resumeId}/primary")
    public ResponseEntity<Void> setPrimaryResume(
            @PathVariable Long id,
            @PathVariable Long resumeId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        verifyStudentAccess(id, principal);
        studentService.setPrimaryResume(id, resumeId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/resumes/{resumeId}")
    public ResponseEntity<Void> deleteResume(
            @PathVariable Long id,
            @PathVariable Long resumeId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        verifyStudentAccess(id, principal);
        studentService.deleteResume(id, resumeId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/export/excel")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Integer graduationYear,
            @RequestParam(required = false) PlacementStatus status,
            @RequestParam(required = false) String search
    ) {
        byte[] bytes = reportExportService.exportStudentsExcel(departmentId, graduationYear, status, search);
        auditLogService.log("EXPORT_STUDENTS_EXCEL", "STUDENT", null, "Exported student records to Excel");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=student_records.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(bytes);
    }

    @GetMapping("/export/pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Integer graduationYear,
            @RequestParam(required = false) PlacementStatus status,
            @RequestParam(required = false) String search
    ) {
        byte[] bytes = reportExportService.exportStudentsPdf(departmentId, graduationYear, status, search);
        auditLogService.log("EXPORT_STUDENTS_PDF", "STUDENT", null, "Exported student records to PDF");
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=student_records.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }

    private void verifyStudentAccess(Long studentId, UserPrincipal principal) {
        if (principal.getRole() == Role.ADMIN || principal.getRole() == Role.PLACEMENT_OFFICER) {
            return;
        }
        StudentDtos.StudentResponse own = studentService.getStudentByUserId(principal.getId());
        if (!own.getId().equals(studentId)) {
            throw new AccessDeniedException("You can only modify your own student profile.");
        }
    }
}
