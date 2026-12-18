package com.placement.service;

import com.placement.dto.AuthResponse;
import com.placement.dto.LoginRequest;
import com.placement.dto.RegisterStudentRequest;
import com.placement.entity.Department;
import com.placement.entity.Student;
import com.placement.entity.User;
import com.placement.entity.enums.NotificationType;
import com.placement.entity.enums.PlacementStatus;
import com.placement.entity.enums.Role;
import com.placement.exception.DuplicateResourceException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.repository.DepartmentRepository;
import com.placement.repository.StudentRepository;
import com.placement.repository.UserRepository;
import com.placement.security.JwtService;
import com.placement.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;
    private final NotificationService notificationService;

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getIdentifier().trim(), request.getPassword()));
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        String token = jwtService.generateToken(principal);
        Long studentId = studentRepository.findByUserId(principal.getId()).map(Student::getId).orElse(null);

        auditLogService.log("LOGIN", "USER", principal.getId(), "User logged in: " + principal.getEmail());

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(principal.getId())
                .username(principal.getUsername())
                .email(principal.getEmail())
                .fullName(principal.getFullName())
                .role(principal.getRole())
                .studentId(studentId)
                .build();
    }

    @Transactional
    public AuthResponse registerStudent(RegisterStudentRequest req) {
        String regNo = req.getRegisterNumber().trim().toUpperCase();
        String email = req.getEmail().trim().toLowerCase();

        if (studentRepository.existsByRegisterNumberIgnoreCase(regNo)) {
            throw new DuplicateResourceException("A student with Register Number '" + regNo + "' is already registered.");
        }
        if (studentRepository.existsByEmailIgnoreCase(email) || userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An account with email '" + email + "' already exists.");
        }
        if (userRepository.existsByUsernameIgnoreCase(regNo)) {
            throw new DuplicateResourceException("Username '" + regNo + "' is already taken.");
        }

        Department department = departmentRepository.findById(req.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        User user = User.builder()
                .username(regNo)
                .email(email)
                .passwordHash(passwordEncoder.encode(req.getPassword()))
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
                .placementStatus(PlacementStatus.UNPLACED)
                .build();
        student = studentRepository.save(student);

        notificationService.notifyUser(
                user,
                "Welcome to Placement Portal",
                "Your student account (" + regNo + ") is active. Upload your resume and explore eligible drives!",
                NotificationType.SYSTEM,
                true
        );

        auditLogService.log("STUDENT_REGISTER", "STUDENT", student.getId(),
                "Self-registered student: " + regNo + " (" + email + ")");

        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtService.generateToken(principal);

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .studentId(student.getId())
                .build();
    }

    @Transactional(readOnly = true)
    public AuthResponse getCurrentUser(UserPrincipal principal) {
        Long studentId = studentRepository.findByUserId(principal.getId()).map(Student::getId).orElse(null);
        return AuthResponse.builder()
                .userId(principal.getId())
                .username(principal.getUsername())
                .email(principal.getEmail())
                .fullName(principal.getFullName())
                .role(principal.getRole())
                .studentId(studentId)
                .build();
    }
}
