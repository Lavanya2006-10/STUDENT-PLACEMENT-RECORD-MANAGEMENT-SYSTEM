package com.placement.controller;

import com.placement.dto.AnalyticsDtos;
import com.placement.dto.UserDto;
import com.placement.entity.User;
import com.placement.entity.enums.Role;
import com.placement.exception.DuplicateResourceException;
import com.placement.exception.ResourceNotFoundException;
import com.placement.repository.UserRepository;
import com.placement.service.AuditLogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    @GetMapping
    public ResponseEntity<AnalyticsDtos.PageResponse<UserDto>> listStaffUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Page<UserDto> result = userRepository.findByRoleIn(
                        List.of(Role.ADMIN, Role.PLACEMENT_OFFICER),
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(this::toDto);
        return ResponseEntity.ok(AnalyticsDtos.PageResponse.from(result));
    }

    @PostMapping
    public ResponseEntity<UserDto> createStaffUser(@Valid @RequestBody UserDto.CreateUserRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        String username = req.getUsername().trim();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email '" + email + "' already exists.");
        }
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateResourceException("Username '" + username + "' already exists.");
        }
        User user = User.builder()
                .username(username)
                .email(email)
                .fullName(req.getFullName().trim())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .role(req.getRole())
                .active(true)
                .build();
        user = userRepository.save(user);
        auditLogService.log("CREATE_USER", "USER", user.getId(),
                "Created " + user.getRole() + " account: " + user.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(toDto(user));
    }

    @PatchMapping("/{id}/toggle-active")
    public ResponseEntity<UserDto> toggleActive(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(!Boolean.TRUE.equals(user.getActive()));
        user = userRepository.save(user);
        auditLogService.log("TOGGLE_USER_STATUS", "USER", id,
                "Set user " + user.getEmail() + " active=" + user.getActive());
        return ResponseEntity.ok(toDto(user));
    }

    private UserDto toDto(User u) {
        return UserDto.builder()
                .id(u.getId())
                .username(u.getUsername())
                .email(u.getEmail())
                .fullName(u.getFullName())
                .role(u.getRole())
                .active(u.getActive())
                .createdAt(u.getCreatedAt())
                .build();
    }
}
