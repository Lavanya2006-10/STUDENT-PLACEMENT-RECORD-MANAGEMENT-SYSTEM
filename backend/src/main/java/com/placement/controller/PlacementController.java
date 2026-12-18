package com.placement.controller;

import com.placement.dto.AnalyticsDtos;
import com.placement.dto.PlacementDtos;
import com.placement.entity.enums.ApplicationStatus;
import com.placement.entity.enums.DriveStatus;
import com.placement.entity.enums.Role;
import com.placement.security.UserPrincipal;
import com.placement.service.PlacementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PlacementController {

    private final PlacementService placementService;

    // =================== DRIVES ===================

    @GetMapping("/drives")
    public ResponseEntity<AnalyticsDtos.PageResponse<PlacementDtos.DriveResponse>> listDrives(
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) DriveStatus status,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "driveDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Long studentUserId = (principal != null && principal.getRole() == Role.STUDENT) ? principal.getId() : null;
        Sort sort = Sort.by("asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy);
        return ResponseEntity.ok(placementService.searchDrives(
                academicYear, status, companyId, search, studentUserId, PageRequest.of(page, size, sort)));
    }

    @GetMapping("/drives/academic-years")
    public ResponseEntity<List<String>> academicYears() {
        return ResponseEntity.ok(placementService.getAcademicYears());
    }

    @PostMapping("/drives")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<PlacementDtos.DriveResponse> createDrive(
            @Valid @RequestBody PlacementDtos.DriveRequest req,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(placementService.createDrive(req, principal.getId()));
    }

    @PutMapping("/drives/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<PlacementDtos.DriveResponse> updateDrive(
            @PathVariable Long id,
            @Valid @RequestBody PlacementDtos.DriveRequest req
    ) {
        return ResponseEntity.ok(placementService.updateDrive(id, req));
    }

    @DeleteMapping("/drives/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<Void> deleteDrive(@PathVariable Long id) {
        placementService.deleteDrive(id);
        return ResponseEntity.noContent().build();
    }

    // =================== APPLICATIONS ===================

    @PostMapping("/applications")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<PlacementDtos.ApplicationResponse> apply(
            @Valid @RequestBody PlacementDtos.ApplyRequest req,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(placementService.applyToDrive(principal.getId(), req));
    }

    @GetMapping("/applications/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<PlacementDtos.ApplicationResponse>> myApplications(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(placementService.getMyApplications(principal.getId()));
    }

    @GetMapping("/applications")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<AnalyticsDtos.PageResponse<PlacementDtos.ApplicationResponse>> listApplications(
            @RequestParam(required = false) Long driveId,
            @RequestParam(required = false) Long companyId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "updatedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {
        Sort sort = Sort.by("asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy);
        return ResponseEntity.ok(placementService.searchApplications(
                driveId, companyId, studentId, status, search, PageRequest.of(page, size, sort)));
    }

    @PatchMapping("/applications/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<PlacementDtos.ApplicationResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody PlacementDtos.UpdateApplicationStatusRequest req
    ) {
        return ResponseEntity.ok(placementService.updateApplicationStatus(id, req));
    }

    @PutMapping("/applications/{id}/rounds")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<PlacementDtos.InterviewRoundResponse> upsertRound(
            @PathVariable Long id,
            @Valid @RequestBody PlacementDtos.InterviewRoundRequest req,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(placementService.upsertInterviewRound(id, req, principal.getId()));
    }

    @GetMapping("/interviews/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<PlacementDtos.InterviewRoundResponse>> myInterviews(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(placementService.getMyInterviewSchedules(principal.getId()));
    }

    // =================== PLACEMENT RESULTS & OFFER LETTERS ===================

    @GetMapping("/results")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<AnalyticsDtos.PageResponse<PlacementDtos.PlacementResultResponse>> listResults(
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(placementService.searchPlacementResults(
                academicYear, departmentId, search, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "selectedAt"))));
    }

    @GetMapping("/results/my")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<PlacementDtos.PlacementResultResponse>> myResults(
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(placementService.getMyPlacementResults(principal.getId()));
    }

    @PostMapping(value = "/results/{id}/offer-letter", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<PlacementDtos.PlacementResultResponse> uploadOfferLetter(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file
    ) {
        return ResponseEntity.ok(placementService.uploadOfferLetter(id, file));
    }

    @PatchMapping("/results/{id}/offer-status")
    public ResponseEntity<PlacementDtos.PlacementResultResponse> updateOfferStatus(
            @PathVariable Long id,
            @Valid @RequestBody PlacementDtos.OfferStatusUpdateRequest req,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        boolean isStudent = principal.getRole() == Role.STUDENT;
        return ResponseEntity.ok(placementService.updateOfferStatus(id, req.getOfferStatus(), principal.getId(), isStudent));
    }
}
