package com.placement.service;

import com.placement.dto.AnalyticsDtos;
import com.placement.entity.AuditLog;
import com.placement.entity.User;
import com.placement.repository.AuditLogRepository;
import com.placement.repository.UserRepository;
import com.placement.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @Transactional
    public void log(String action, String entityType, Object entityId, String details) {
        User actorUser = null;
        String username = "SYSTEM";
        String role = "SYSTEM";

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            actorUser = userRepository.findById(principal.getId()).orElse(null);
            username = principal.getUsername();
            role = principal.getRole().name();
        }

        String ip = "127.0.0.1";
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            HttpServletRequest req = attrs.getRequest();
            String forwarded = req.getHeader("X-Forwarded-For");
            ip = (forwarded != null && !forwarded.isBlank()) ? forwarded.split(",")[0].trim() : req.getRemoteAddr();
        }

        AuditLog entry = AuditLog.builder()
                .actorUser(actorUser)
                .actorUsername(username)
                .actorRole(role)
                .action(action)
                .entityType(entityType)
                .entityId(entityId != null ? String.valueOf(entityId) : null)
                .details(details)
                .ipAddress(ip)
                .build();
        auditLogRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public AnalyticsDtos.PageResponse<AnalyticsDtos.AuditLogDto> getAuditLogs(
            String action, String entityType, String search, Pageable pageable) {
        Page<AnalyticsDtos.AuditLogDto> page = auditLogRepository
                .searchLogs(action, entityType, search, pageable)
                .map(a -> AnalyticsDtos.AuditLogDto.builder()
                        .id(a.getId())
                        .actorUsername(a.getActorUsername())
                        .actorRole(a.getActorRole())
                        .action(a.getAction())
                        .entityType(a.getEntityType())
                        .entityId(a.getEntityId())
                        .details(a.getDetails())
                        .ipAddress(a.getIpAddress())
                        .createdAt(a.getCreatedAt())
                        .build());
        return AnalyticsDtos.PageResponse.from(page);
    }
}
