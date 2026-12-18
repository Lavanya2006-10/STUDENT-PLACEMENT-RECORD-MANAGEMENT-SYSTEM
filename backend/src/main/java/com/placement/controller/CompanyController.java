package com.placement.controller;

import com.placement.dto.AnalyticsDtos;
import com.placement.dto.CompanyDtos;
import com.placement.entity.enums.Role;
import com.placement.security.UserPrincipal;
import com.placement.service.CompanyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    @GetMapping
    public ResponseEntity<AnalyticsDtos.PageResponse<CompanyDtos.CompanyResponse>> listCompanies(
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Long studentUserId = (principal != null && principal.getRole() == Role.STUDENT) ? principal.getId() : null;
        Sort sort = Sort.by("asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC, sortBy);
        return ResponseEntity.ok(companyService.searchCompanies(activeOnly, search, studentUserId, PageRequest.of(page, size, sort)));
    }

    @GetMapping("/active")
    public ResponseEntity<List<CompanyDtos.CompanyResponse>> listAllActive() {
        return ResponseEntity.ok(companyService.getAllActiveCompanies());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompanyDtos.CompanyResponse> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Long studentUserId = (principal != null && principal.getRole() == Role.STUDENT) ? principal.getId() : null;
        return ResponseEntity.ok(companyService.getCompanyById(id, studentUserId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<CompanyDtos.CompanyResponse> create(
            @Valid @RequestBody CompanyDtos.CompanyRequest req,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.createCompany(req, principal.getId()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<CompanyDtos.CompanyResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CompanyDtos.CompanyRequest req
    ) {
        return ResponseEntity.ok(companyService.updateCompany(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLACEMENT_OFFICER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        companyService.deleteCompany(id);
        return ResponseEntity.noContent().build();
    }
}
