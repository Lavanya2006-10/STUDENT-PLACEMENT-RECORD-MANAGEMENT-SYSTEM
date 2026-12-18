package com.placement.service;

import com.placement.dto.AnalyticsDtos;
import com.placement.dto.PlacementDtos;
import com.placement.entity.*;
import com.placement.entity.enums.*;
import com.placement.exception.BadRequestException;
import com.placement.exception.DuplicateResourceException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PlacementService {

    private final PlacementDriveRepository driveRepository;
    private final CompanyRepository companyRepository;
    private final StudentRepository studentRepository;
    private final ResumeRepository resumeRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRoundRepository interviewRoundRepository;
    private final PlacementResultRepository placementResultRepository;
    private final UserRepository userRepository;
    private final EligibilityService eligibilityService;
    private final CompanyService companyService;
    private final NotificationService notificationService;
    private final AuditLogService auditLogService;
    private final FileStorageService fileStorageService;
    private final ReportExportService reportExportService;

    // =================== PLACEMENT DRIVES ===================

    @Transactional(readOnly = true)
    public AnalyticsDtos.PageResponse<PlacementDtos.DriveResponse> searchDrives(
            String academicYear, DriveStatus status, Long companyId, String search,
            Long currentStudentUserId, Pageable pageable) {
        Student student = currentStudentUserId != null
                ? studentRepository.findByUserId(currentStudentUserId).orElse(null)
                : null;
        Page<PlacementDtos.DriveResponse> page = driveRepository
                .searchDrives(academicYear, status, companyId, search, pageable)
                .map(d -> toDriveResponse(d, student));
        return AnalyticsDtos.PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public List<String> getAcademicYears() {
        return driveRepository.findDistinctAcademicYears();
    }

    @Transactional
    public PlacementDtos.DriveResponse createDrive(PlacementDtos.DriveRequest req, Long creatorUserId) {
        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));
        User creator = creatorUserId != null ? userRepository.findById(creatorUserId).orElse(null) : null;

        PlacementDrive drive = PlacementDrive.builder()
                .driveName(req.getDriveName().trim())
                .academicYear(req.getAcademicYear().trim())
                .company(company)
                .driveDate(req.getDriveDate())
                .venue(req.getVenue().trim())
                .mode(req.getMode() != null ? req.getMode() : DriveMode.ON_CAMPUS)
                .eligibilityNotes(req.getEligibilityNotes())
                .status(req.getStatus() != null ? req.getStatus() : DriveStatus.UPCOMING)
                .createdBy(creator)
                .build();
        drive = driveRepository.save(drive);

        // Notify all eligible students
        List<Student> allStudents = studentRepository.findAll();
        for (Student s : allStudents) {
            if (s.getUser() != null && eligibilityService.evaluate(s, company).eligible()) {
                notificationService.notifyUser(
                        s.getUser(),
                        "New Eligible Drive: " + company.getName(),
                        drive.getDriveName() + " for " + company.getJobRole() + " (" + company.getSalaryPackageLpa()
                                + " LPA) scheduled on " + drive.getDriveDate() + ". Apply before " + company.getApplicationDeadline(),
                        NotificationType.DRIVE,
                        false
                );
            }
        }

        auditLogService.log("CREATE_DRIVE", "PLACEMENT_DRIVE", drive.getId(),
                "Created drive '" + drive.getDriveName() + "' for " + company.getName());
        return toDriveResponse(drive, null);
    }

    @Transactional
    public PlacementDtos.DriveResponse updateDrive(Long id, PlacementDtos.DriveRequest req) {
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found"));
        Company company = companyRepository.findById(req.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        drive.setDriveName(req.getDriveName().trim());
        drive.setAcademicYear(req.getAcademicYear().trim());
        drive.setCompany(company);
        drive.setDriveDate(req.getDriveDate());
        drive.setVenue(req.getVenue().trim());
        if (req.getMode() != null) drive.setMode(req.getMode());
        drive.setEligibilityNotes(req.getEligibilityNotes());
        if (req.getStatus() != null) drive.setStatus(req.getStatus());

        drive = driveRepository.save(drive);
        auditLogService.log("UPDATE_DRIVE", "PLACEMENT_DRIVE", drive.getId(),
                "Updated drive '" + drive.getDriveName() + "'");
        return toDriveResponse(drive, null);
    }

    @Transactional
    public void deleteDrive(Long id) {
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found"));
        String name = drive.getDriveName();
        driveRepository.delete(drive);
        auditLogService.log("DELETE_DRIVE", "PLACEMENT_DRIVE", id, "Deleted drive: " + name);
    }

    // =================== APPLICATIONS ===================

    @Transactional
    public PlacementDtos.ApplicationResponse applyToDrive(Long studentUserId, PlacementDtos.ApplyRequest req) {
        Student student = studentRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        PlacementDrive drive = driveRepository.findById(req.getDriveId())
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found"));

        if (drive.getStatus() == DriveStatus.CANCELLED || drive.getStatus() == DriveStatus.COMPLETED) {
            throw new BadRequestException("This placement drive is no longer accepting applications.");
        }
        if (applicationRepository.existsByStudentIdAndDriveId(student.getId(), drive.getId())) {
            throw new DuplicateResourceException("You have already applied to this placement drive.");
        }

        EligibilityService.EligibilityResult elig = eligibilityService.evaluate(student, drive.getCompany());
        if (!elig.eligible()) {
            throw new BadRequestException("Not eligible to apply: " + String.join("; ", elig.reasons()));
        }

        Resume resume = null;
        if (req.getResumeId() != null) {
            resume = resumeRepository.findById(req.getResumeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Selected resume not found"));
            if (!resume.getStudent().getId().equals(student.getId())) {
                throw new BadRequestException("Selected resume does not belong to you.");
            }
        } else {
            resume = resumeRepository.findByStudentIdAndIsPrimaryTrue(student.getId()).orElse(null);
        }

        Application app = Application.builder()
                .student(student)
                .drive(drive)
                .company(drive.getCompany())
                .resume(resume)
                .status(ApplicationStatus.APPLIED)
                .remarks(req.getRemarks())
                .build();
        app = applicationRepository.save(app);

        notificationService.notifyUser(
                student.getUser(),
                "Application Submitted: " + drive.getCompany().getName(),
                "You successfully applied for " + drive.getCompany().getJobRole() + " in " + drive.getDriveName() + ".",
                NotificationType.APPLICATION,
                true
        );

        auditLogService.log("APPLY_DRIVE", "APPLICATION", app.getId(),
                student.getRegisterNumber() + " applied to " + drive.getDriveName());
        return toApplicationResponse(app);
    }

    @Transactional(readOnly = true)
    public AnalyticsDtos.PageResponse<PlacementDtos.ApplicationResponse> searchApplications(
            Long driveId, Long companyId, Long studentId, ApplicationStatus status, String search, Pageable pageable) {
        Page<PlacementDtos.ApplicationResponse> page = applicationRepository
                .searchApplications(driveId, companyId, studentId, status, search, pageable)
                .map(this::toApplicationResponse);
        return AnalyticsDtos.PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public List<PlacementDtos.ApplicationResponse> getMyApplications(Long studentUserId) {
        Student student = studentRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return applicationRepository.findByStudentIdOrderByAppliedAtDesc(student.getId()).stream()
                .map(this::toApplicationResponse)
                .toList();
    }

    @Transactional
    public PlacementDtos.ApplicationResponse updateApplicationStatus(
            Long applicationId, PlacementDtos.UpdateApplicationStatusRequest req) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));

        ApplicationStatus oldStatus = app.getStatus();
        app.setStatus(req.getStatus());
        if (req.getRemarks() != null) {
            app.setRemarks(req.getRemarks());
        }
        app = applicationRepository.save(app);

        if (req.getStatus() == ApplicationStatus.SELECTED) {
            finalizeSelection(app, req.getOfferedPackageLpa(), req.getJobRoleOverride());
        }

        if (app.getStudent().getUser() != null) {
            notificationService.notifyUser(
                    app.getStudent().getUser(),
                    "Application Status Updated: " + app.getCompany().getName(),
                    "Your application for " + app.getCompany().getJobRole() + " changed from "
                            + oldStatus.name().replace('_', ' ') + " to " + req.getStatus().name().replace('_', ' ') + ".",
                    req.getStatus() == ApplicationStatus.SELECTED ? NotificationType.OFFER : NotificationType.APPLICATION,
                    true
            );
        }

        auditLogService.log("UPDATE_APPLICATION_STATUS", "APPLICATION", app.getId(),
                app.getStudent().getRegisterNumber() + " -> " + app.getCompany().getName() + " status: " + req.getStatus());
        return toApplicationResponse(app);
    }

    private void finalizeSelection(Application app, BigDecimal packageOverride, String jobRoleOverride) {
        Student student = app.getStudent();
        student.setPlacementStatus(PlacementStatus.PLACED);
        studentRepository.save(student);

        PlacementResult result = placementResultRepository.findByApplicationId(app.getId())
                .orElseGet(() -> PlacementResult.builder()
                        .application(app)
                        .student(student)
                        .company(app.getCompany())
                        .drive(app.getDrive())
                        .selectedAt(LocalDate.now())
                        .offerStatus(OfferStatus.ISSUED)
                        .build());

        result.setPackageLpa(packageOverride != null ? packageOverride : app.getCompany().getSalaryPackageLpa());
        result.setJobRole(jobRoleOverride != null && !jobRoleOverride.isBlank()
                ? jobRoleOverride.trim()
                : app.getCompany().getJobRole());
        result = placementResultRepository.save(result);

        if (result.getOfferLetterPath() == null || result.getOfferLetterPath().isBlank()) {
            byte[] pdfBytes = reportExportService.generateOfferLetterPdf(result);
            String fileName = fileStorageService.saveOfferLetterBytes(pdfBytes, "offer_" + result.getId());
            result.setOfferLetterPath(fileName);
            placementResultRepository.save(result);
        }
    }

    // =================== INTERVIEW ROUNDS ===================

    @Transactional
    public PlacementDtos.InterviewRoundResponse upsertInterviewRound(
            Long applicationId, PlacementDtos.InterviewRoundRequest req, Long actorUserId) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found"));
        User actor = actorUserId != null ? userRepository.findById(actorUserId).orElse(null) : null;

        InterviewRound round = interviewRoundRepository
                .findByApplicationIdAndRoundType(applicationId, req.getRoundType())
                .orElseGet(() -> InterviewRound.builder()
                        .application(app)
                        .roundType(req.getRoundType())
                        .build());

        round.setRoundName(req.getRoundName().trim());
        round.setScheduledAt(req.getScheduledAt());
        round.setVenueOrLink(req.getVenueOrLink());
        round.setScore(req.getScore());
        round.setMaxScore(req.getMaxScore());
        round.setResult(req.getResult() != null ? req.getResult() : RoundResult.PENDING);
        round.setFeedback(req.getFeedback());
        round.setUpdatedBy(actor);
        round = interviewRoundRepository.save(round);

        // Auto-advance application status when round clears or fails
        if (round.getResult() == RoundResult.CLEARED) {
            ApplicationStatus target = switch (round.getRoundType()) {
                case APTITUDE -> ApplicationStatus.APTITUDE_CLEARED;
                case TECHNICAL -> ApplicationStatus.TECHNICAL_CLEARED;
                case HR -> ApplicationStatus.HR_CLEARED;
            };
            if (app.getStatus() != ApplicationStatus.SELECTED && app.getStatus() != ApplicationStatus.REJECTED) {
                app.setStatus(target);
                applicationRepository.save(app);
            }
        } else if (round.getResult() == RoundResult.FAILED) {
            app.setStatus(ApplicationStatus.REJECTED);
            applicationRepository.save(app);
        }

        if (app.getStudent().getUser() != null) {
            notificationService.notifyUser(
                    app.getStudent().getUser(),
                    "Interview Update: " + app.getCompany().getName() + " (" + round.getRoundType() + ")",
                    round.getRoundName() + " status: " + round.getResult()
                            + (round.getScheduledAt() != null ? " | Scheduled: " + round.getScheduledAt() : "")
                            + (round.getVenueOrLink() != null ? " | Venue/Link: " + round.getVenueOrLink() : ""),
                    NotificationType.INTERVIEW,
                    true
            );
        }

        auditLogService.log("UPDATE_INTERVIEW_ROUND", "INTERVIEW_ROUND", round.getId(),
                app.getStudent().getRegisterNumber() + " - " + round.getRoundType() + ": " + round.getResult());

        return toInterviewRoundResponse(round);
    }

    @Transactional(readOnly = true)
    public List<PlacementDtos.InterviewRoundResponse> getMyInterviewSchedules(Long studentUserId) {
        Student student = studentRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return interviewRoundRepository.findByApplicationStudentIdOrderByScheduledAtAsc(student.getId()).stream()
                .map(this::toInterviewRoundResponse)
                .toList();
    }

    // =================== PLACEMENT RESULTS & OFFER LETTERS ===================

    @Transactional(readOnly = true)
    public AnalyticsDtos.PageResponse<PlacementDtos.PlacementResultResponse> searchPlacementResults(
            String academicYear, Long departmentId, String search, Pageable pageable) {
        Page<PlacementDtos.PlacementResultResponse> page = placementResultRepository
                .searchResults(academicYear, departmentId, search, pageable)
                .map(this::toResultResponse);
        return AnalyticsDtos.PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public List<PlacementDtos.PlacementResultResponse> getMyPlacementResults(Long studentUserId) {
        Student student = studentRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return placementResultRepository.findByStudentIdOrderBySelectedAtDesc(student.getId()).stream()
                .map(this::toResultResponse)
                .toList();
    }

    @Transactional
    public PlacementDtos.PlacementResultResponse uploadOfferLetter(Long resultId, MultipartFile file) {
        PlacementResult result = placementResultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Placement result not found"));
        String oldPath = result.getOfferLetterPath();
        String stored = fileStorageService.storeOfferLetter(file);
        result.setOfferLetterPath(stored);
        result.setOfferStatus(OfferStatus.ISSUED);
        result = placementResultRepository.save(result);
        fileStorageService.deleteQuietly("offers", oldPath);

        if (result.getStudent().getUser() != null) {
            notificationService.notifyUser(
                    result.getStudent().getUser(),
                    "Offer Letter Uploaded: " + result.getCompany().getName(),
                    "Your official offer letter for " + result.getJobRole() + " is ready for download.",
                    NotificationType.OFFER,
                    true
            );
        }
        auditLogService.log("UPLOAD_OFFER_LETTER", "PLACEMENT_RESULT", resultId,
                "Uploaded offer letter for " + result.getStudent().getRegisterNumber());
        return toResultResponse(result);
    }

    @Transactional
    public PlacementDtos.PlacementResultResponse updateOfferStatus(Long resultId, OfferStatus newStatus, Long actorUserId, boolean isStudent) {
        PlacementResult result = placementResultRepository.findById(resultId)
                .orElseThrow(() -> new ResourceNotFoundException("Placement result not found"));
        if (isStudent && !result.getStudent().getUser().getId().equals(actorUserId)) {
            throw new BadRequestException("You can only respond to your own offer letter.");
        }
        result.setOfferStatus(newStatus);
        result = placementResultRepository.save(result);
        auditLogService.log("UPDATE_OFFER_STATUS", "PLACEMENT_RESULT", resultId,
                result.getStudent().getRegisterNumber() + " offer status -> " + newStatus);
        return toResultResponse(result);
    }

    // =================== MAPPERS ===================

    public PlacementDtos.DriveResponse toDriveResponse(PlacementDrive d, Student student) {
        Boolean eligible = null;
        List<String> reasons = null;
        Boolean alreadyApplied = null;
        ApplicationStatus myStatus = null;

        if (student != null) {
            EligibilityService.EligibilityResult res = eligibilityService.evaluate(student, d.getCompany());
            eligible = res.eligible();
            reasons = res.reasons();
            Optional<Application> existing = applicationRepository.findByStudentIdAndDriveId(student.getId(), d.getId());
            alreadyApplied = existing.isPresent();
            myStatus = existing.map(Application::getStatus).orElse(null);
        }

        long totalApps = applicationRepository.searchApplications(d.getId(), null, null, null, null, Pageable.unpaged()).getTotalElements();
        long selectedCount = applicationRepository.searchApplications(d.getId(), null, null, ApplicationStatus.SELECTED, null, Pageable.unpaged()).getTotalElements();

        return PlacementDtos.DriveResponse.builder()
                .id(d.getId())
                .driveName(d.getDriveName())
                .academicYear(d.getAcademicYear())
                .company(companyService.toResponse(d.getCompany(), student))
                .driveDate(d.getDriveDate())
                .venue(d.getVenue())
                .mode(d.getMode())
                .eligibilityNotes(d.getEligibilityNotes())
                .status(d.getStatus())
                .totalApplications(totalApps)
                .selectedCount(selectedCount)
                .eligible(eligible)
                .eligibilityReasons(reasons)
                .alreadyApplied(alreadyApplied)
                .myApplicationStatus(myStatus)
                .createdAt(d.getCreatedAt())
                .build();
    }

    public PlacementDtos.ApplicationResponse toApplicationResponse(Application a) {
        List<PlacementDtos.InterviewRoundResponse> rounds = interviewRoundRepository
                .findByApplicationIdOrderByIdAsc(a.getId())
                .stream()
                .map(this::toInterviewRoundResponse)
                .toList();
        PlacementDtos.PlacementResultResponse result = placementResultRepository
                .findByApplicationId(a.getId())
                .map(this::toResultResponse)
                .orElse(null);

        return PlacementDtos.ApplicationResponse.builder()
                .id(a.getId())
                .studentId(a.getStudent().getId())
                .studentName(a.getStudent().getName())
                .registerNumber(a.getStudent().getRegisterNumber())
                .departmentCode(a.getStudent().getDepartment().getCode())
                .studentCgpa(a.getStudent().getCgpa())
                .studentBacklogs(a.getStudent().getBacklogCount())
                .driveId(a.getDrive().getId())
                .driveName(a.getDrive().getDriveName())
                .academicYear(a.getDrive().getAcademicYear())
                .driveDate(a.getDrive().getDriveDate())
                .companyId(a.getCompany().getId())
                .companyName(a.getCompany().getName())
                .jobRole(a.getCompany().getJobRole())
                .salaryPackageLpa(a.getCompany().getSalaryPackageLpa())
                .resumeId(a.getResume() != null ? a.getResume().getId() : null)
                .resumeDownloadUrl(a.getResume() != null ? "/api/files/resumes/" + a.getResume().getId() : null)
                .status(a.getStatus())
                .remarks(a.getRemarks())
                .appliedAt(a.getAppliedAt())
                .updatedAt(a.getUpdatedAt())
                .interviewRounds(rounds)
                .placementResult(result)
                .build();
    }

    public PlacementDtos.InterviewRoundResponse toInterviewRoundResponse(InterviewRound r) {
        return PlacementDtos.InterviewRoundResponse.builder()
                .id(r.getId())
                .applicationId(r.getApplication().getId())
                .roundType(r.getRoundType())
                .roundName(r.getRoundName())
                .scheduledAt(r.getScheduledAt())
                .venueOrLink(r.getVenueOrLink())
                .score(r.getScore())
                .maxScore(r.getMaxScore())
                .result(r.getResult())
                .feedback(r.getFeedback())
                .updatedAt(r.getUpdatedAt())
                .build();
    }

    public PlacementDtos.PlacementResultResponse toResultResponse(PlacementResult r) {
        return PlacementDtos.PlacementResultResponse.builder()
                .id(r.getId())
                .applicationId(r.getApplication().getId())
                .studentId(r.getStudent().getId())
                .studentName(r.getStudent().getName())
                .registerNumber(r.getStudent().getRegisterNumber())
                .departmentCode(r.getStudent().getDepartment().getCode())
                .companyId(r.getCompany().getId())
                .companyName(r.getCompany().getName())
                .driveId(r.getDrive().getId())
                .driveName(r.getDrive().getDriveName())
                .academicYear(r.getDrive().getAcademicYear())
                .packageLpa(r.getPackageLpa())
                .jobRole(r.getJobRole())
                .offerLetterUrl(r.getOfferLetterPath() != null ? "/api/files/offers/" + r.getId() : null)
                .offerStatus(r.getOfferStatus())
                .selectedAt(r.getSelectedAt())
                .build();
    }
}
