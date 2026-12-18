package com.placement.controller;

import com.placement.entity.PlacementResult;
import com.placement.entity.Resume;
import com.placement.entity.enums.Role;
import com.placement.exception.ResourceNotFoundException;
import com.placement.repository.PlacementResultRepository;
import com.placement.repository.ResumeRepository;
import com.placement.security.UserPrincipal;
import com.placement.service.FileStorageService;
import com.placement.service.ReportExportService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;
    private final ResumeRepository resumeRepository;
    private final PlacementResultRepository placementResultRepository;
    private final ReportExportService reportExportService;

    @GetMapping("/photos/{fileName}")
    public ResponseEntity<Resource> downloadPhoto(@PathVariable String fileName) {
        Resource resource = fileStorageService.loadFile("photos", fileName);
        String lower = fileName.toLowerCase();
        MediaType type = MediaType.IMAGE_JPEG;
        if (lower.endsWith(".png")) type = MediaType.IMAGE_PNG;
        else if (lower.endsWith(".webp")) type = MediaType.parseMediaType("image/webp");
        return ResponseEntity.ok().contentType(type).body(resource);
    }

    @GetMapping("/resumes/{resumeId}")
    public ResponseEntity<Resource> downloadResume(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        if (principal.getRole() == Role.STUDENT) {
            if (resume.getStudent().getUser() == null
                    || !resume.getStudent().getUser().getId().equals(principal.getId())) {
                throw new AccessDeniedException("You do not have permission to download this resume.");
            }
        }

        Resource resource = fileStorageService.loadFile("resumes", resume.getFileName());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resume.getOriginalFileName() + "\"")
                .contentType(MediaType.parseMediaType(resume.getContentType()))
                .body(resource);
    }

    @GetMapping("/offers/{resultId}")
    public ResponseEntity<byte[]> downloadOfferLetter(
            @PathVariable Long resultId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        PlacementResult result = placementResultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Placement result not found"));

        if (principal.getRole() == Role.STUDENT) {
            if (result.getStudent().getUser() == null
                    || !result.getStudent().getUser().getId().equals(principal.getId())) {
                throw new AccessDeniedException("You do not have permission to download this offer letter.");
            }
        }

        try {
            if (result.getOfferLetterPath() != null && !result.getOfferLetterPath().isBlank()) {
                Resource resource = fileStorageService.loadFile("offers", result.getOfferLetterPath());
                byte[] bytes = resource.getInputStream().readAllBytes();
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=OfferLetter_" + result.getStudent().getRegisterNumber() + ".pdf")
                        .contentType(MediaType.APPLICATION_PDF)
                        .body(bytes);
            }
        } catch (Exception ignored) {
            // Fallback to dynamically generating offer letter PDF if stored file is missing
        }

        byte[] generated = reportExportService.generateOfferLetterPdf(result);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=OfferLetter_" + result.getStudent().getRegisterNumber() + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(generated);
    }
}
