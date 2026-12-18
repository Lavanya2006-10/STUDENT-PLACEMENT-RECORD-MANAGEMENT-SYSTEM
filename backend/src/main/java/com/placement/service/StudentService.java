package com.placement.service;

import com.placement.dto.AnalyticsDtos;
import com.placement.dto.StudentDtos;
import com.placement.entity.Department;
import com.placement.entity.Resume;
import com.placement.entity.Student;
import com.placement.entity.User;
import com.placement.entity.enums.PlacementStatus;
import com.placement.entity.enums.Role;
import com.placement.exception.BadRequestException;
import com.placement.exception.DuplicateResourceException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.repository.DepartmentRepository;
import com.placement.repository.ResumeRepository;
import com.placement.repository.StudentRepository;
import com.placement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;
    private final AuditLogService auditLogService;

    @Transactional(readOnly = true)
    public AnalyticsDtos.PageResponse<StudentDtos.StudentResponse> searchStudents(
            Long departmentId, Integer graduationYear, PlacementStatus status, String search, Pageable pageable) {
        Page<StudentDtos.StudentResponse> page = studentRepository
                .searchStudents(departmentId, graduationYear, status, search, pageable)
                .map(this::toResponse);
        return AnalyticsDtos.PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public StudentDtos.StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        return toResponse(student);
    }

    @Transactional(readOnly = true)
    public StudentDtos.StudentResponse getStudentByUserId(Long userId) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for current user"));
        return toResponse(student);
    }

    @Transactional(readOnly = true)
    public List<Integer> getGraduationYears() {
        return studentRepository.findDistinctGraduationYears();
    }

    @Transactional
    public StudentDtos.StudentResponse createStudent(StudentDtos.StudentRequest req) {
        String regNo = req.getRegisterNumber().trim().toUpperCase();
        String email = req.getEmail().trim().toLowerCase();

        if (studentRepository.existsByRegisterNumberIgnoreCase(regNo)) {
            throw new DuplicateResourceException("Duplicate register number: '" + regNo + "' is already registered.");
        }
        if (studentRepository.existsByEmailIgnoreCase(email) || userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Duplicate email: '" + email + "' is already registered.");
        }

        Department department = departmentRepository.findById(req.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        String rawPassword = (req.getPassword() != null && !req.getPassword().isBlank())
                ? req.getPassword()
                : "Student@123";

        User user = User.builder()
                .username(regNo)
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .role(Role.STUDENT)
                .fullName(req.getName().trim())
                .active(true)
                .build();
        user = userRepository.save(user);

        Student student = Student.builder()
                .user(user)
                .registerNumber(regNo)
                .name(req.getName().trim())
                .email(email)
                .phone(req.getPhone().trim())
                .department(department)
                .yearOfStudy(req.getYearOfStudy())
                .cgpa(req.getCgpa())
                .tenthPercentage(req.getTenthPercentage())
                .twelfthPercentage(req.getTwelfthPercentage())
                .backlogCount(req.getBacklogCount())
                .graduationYear(req.getGraduationYear())
                .skills(req.getSkills())
                .placementStatus(req.getPlacementStatus() != null ? req.getPlacementStatus() : PlacementStatus.UNPLACED)
                .build();
        student = studentRepository.save(student);

        auditLogService.log("CREATE_STUDENT", "STUDENT", student.getId(),
                "Added student " + regNo + " (" + student.getName() + ")");
        return toResponse(student);
    }

    @Transactional
    public StudentDtos.StudentResponse updateStudent(Long id, StudentDtos.StudentRequest req) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));

        String regNo = req.getRegisterNumber().trim().toUpperCase();
        String email = req.getEmail().trim().toLowerCase();

        if (!student.getRegisterNumber().equalsIgnoreCase(regNo)
                && studentRepository.existsByRegisterNumberIgnoreCase(regNo)) {
            throw new DuplicateResourceException("Duplicate register number: '" + regNo + "' already exists.");
        }
        if (!student.getEmail().equalsIgnoreCase(email)
                && (studentRepository.existsByEmailIgnoreCase(email) || userRepository.existsByEmailIgnoreCase(email))) {
            throw new DuplicateResourceException("Duplicate email: '" + email + "' already exists.");
        }

        Department department = departmentRepository.findById(req.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        student.setRegisterNumber(regNo);
        student.setName(req.getName().trim());
        student.setEmail(email);
        student.setPhone(req.getPhone().trim());
        student.setDepartment(department);
        student.setYearOfStudy(req.getYearOfStudy());
        student.setCgpa(req.getCgpa());
        student.setTenthPercentage(req.getTenthPercentage());
        student.setTwelfthPercentage(req.getTwelfthPercentage());
        student.setBacklogCount(req.getBacklogCount());
        student.setGraduationYear(req.getGraduationYear());
        student.setSkills(req.getSkills());
        if (req.getPlacementStatus() != null) {
            student.setPlacementStatus(req.getPlacementStatus());
        }

        if (student.getUser() != null) {
            User user = student.getUser();
            user.setFullName(student.getName());
            user.setEmail(email);
            user.setUsername(regNo);
            userRepository.save(user);
        }

        student = studentRepository.save(student);
        auditLogService.log("UPDATE_STUDENT", "STUDENT", student.getId(),
                "Updated student " + student.getRegisterNumber());
        return toResponse(student);
    }

    @Transactional
    public StudentDtos.StudentResponse updateSelfProfile(Long userId, StudentDtos.StudentSelfUpdateRequest req) {
        Student student = studentRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        student.setPhone(req.getPhone().trim());
        student.setSkills(req.getSkills());
        student = studentRepository.save(student);
        auditLogService.log("UPDATE_OWN_PROFILE", "STUDENT", student.getId(),
                "Student updated contact/skills: " + student.getRegisterNumber());
        return toResponse(student);
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        String regNo = student.getRegisterNumber();
        User linkedUser = student.getUser();

        List<Resume> resumes = resumeRepository.findByStudentIdOrderByIsPrimaryDescUploadedAtDesc(id);
        for (Resume r : resumes) {
            fileStorageService.deleteQuietly("resumes", r.getFileName());
        }
        fileStorageService.deleteQuietly("photos", student.getPhotoPath());

        studentRepository.delete(student);
        if (linkedUser != null) {
            userRepository.delete(linkedUser);
        }
        auditLogService.log("DELETE_STUDENT", "STUDENT", id, "Deleted student record: " + regNo);
    }

    @Transactional
    public StudentDtos.StudentResponse uploadPhoto(Long studentId, MultipartFile file) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        String oldPhoto = student.getPhotoPath();
        String storedName = fileStorageService.storePhoto(file);
        student.setPhotoPath(storedName);
        student = studentRepository.save(student);
        fileStorageService.deleteQuietly("photos", oldPhoto);
        auditLogService.log("UPLOAD_PHOTO", "STUDENT", studentId, "Uploaded photo for " + student.getRegisterNumber());
        return toResponse(student);
    }

    @Transactional
    public StudentDtos.ResumeResponse uploadResume(Long studentId, MultipartFile file, boolean makePrimary) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        String storedName = fileStorageService.storeResume(file);
        List<Resume> existing = resumeRepository.findByStudentIdOrderByIsPrimaryDescUploadedAtDesc(studentId);
        if (makePrimary || existing.isEmpty()) {
            existing.forEach(r -> r.setIsPrimary(false));
            resumeRepository.saveAll(existing);
            makePrimary = true;
        }

        Resume resume = Resume.builder()
                .student(student)
                .fileName(storedName)
                .originalFileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : storedName)
                .filePath("resumes/" + storedName)
                .fileSize(file.getSize())
                .contentType(file.getContentType() != null ? file.getContentType() : "application/pdf")
                .isPrimary(makePrimary)
                .build();
        resume = resumeRepository.save(resume);

        auditLogService.log("UPLOAD_RESUME", "RESUME", resume.getId(),
                "Uploaded resume '" + resume.getOriginalFileName() + "' for " + student.getRegisterNumber());
        return toResumeResponse(resume);
    }

    @Transactional
    public void setPrimaryResume(Long studentId, Long resumeId) {
        Resume target = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
        if (!target.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("Resume does not belong to this student");
        }
        List<Resume> all = resumeRepository.findByStudentIdOrderByIsPrimaryDescUploadedAtDesc(studentId);
        all.forEach(r -> r.setIsPrimary(r.getId().equals(resumeId)));
        resumeRepository.saveAll(all);
    }

    @Transactional
    public void deleteResume(Long studentId, Long resumeId) {
        Resume target = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
        if (!target.getStudent().getId().equals(studentId)) {
            throw new BadRequestException("Resume does not belong to this student");
        }
        fileStorageService.deleteQuietly("resumes", target.getFileName());
        resumeRepository.delete(target);
    }

    public StudentDtos.StudentResponse toResponse(Student s) {
        List<StudentDtos.ResumeResponse> resumes = resumeRepository
                .findByStudentIdOrderByIsPrimaryDescUploadedAtDesc(s.getId())
                .stream()
                .map(this::toResumeResponse)
                .toList();
        StudentDtos.ResumeResponse primary = resumes.stream()
                .filter(r -> Boolean.TRUE.equals(r.getIsPrimary()))
                .findFirst()
                .orElse(resumes.isEmpty() ? null : resumes.get(0));

        return StudentDtos.StudentResponse.builder()
                .id(s.getId())
                .userId(s.getUser() != null ? s.getUser().getId() : null)
                .registerNumber(s.getRegisterNumber())
                .name(s.getName())
                .email(s.getEmail())
                .phone(s.getPhone())
                .departmentId(s.getDepartment().getId())
                .departmentCode(s.getDepartment().getCode())
                .departmentName(s.getDepartment().getName())
                .yearOfStudy(s.getYearOfStudy())
                .cgpa(s.getCgpa())
                .tenthPercentage(s.getTenthPercentage())
                .twelfthPercentage(s.getTwelfthPercentage())
                .backlogCount(s.getBacklogCount())
                .graduationYear(s.getGraduationYear())
                .skills(s.getSkills())
                .photoUrl(s.getPhotoPath() != null ? "/api/files/photos/" + s.getPhotoPath() : null)
                .placementStatus(s.getPlacementStatus())
                .primaryResume(primary)
                .resumes(resumes)
                .createdAt(s.getCreatedAt())
                .updatedAt(s.getUpdatedAt())
                .build();
    }

    public StudentDtos.ResumeResponse toResumeResponse(Resume r) {
        return StudentDtos.ResumeResponse.builder()
                .id(r.getId())
                .originalFileName(r.getOriginalFileName())
                .fileSize(r.getFileSize())
                .contentType(r.getContentType())
                .isPrimary(r.getIsPrimary())
                .uploadedAt(r.getUploadedAt())
                .downloadUrl("/api/files/resumes/" + r.getId())
                .build();
    }
}
