package com.placement.service;

import com.placement.dto.AnalyticsDtos;
import com.placement.entity.Notification;
import com.placement.entity.User;
import com.placement.entity.enums.NotificationType;
import com.placement.exception.ResourceNotFoundException;
import com.placement.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.from:placement@college.edu}")
    private String mailFrom;

    @Transactional
    public void notifyUser(User user, String title, String message, NotificationType type, boolean tryEmail) {
        if (user == null) return;
        boolean emailSent = false;
        if (tryEmail && mailEnabled && user.getEmail() != null) {
            emailSent = sendEmailSafely(user.getEmail(), title, message);
        }
        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type != null ? type : NotificationType.SYSTEM)
                .isRead(false)
                .emailSent(emailSent)
                .build();
        notificationRepository.save(notification);
    }

    private boolean sendEmailSafely(String to, String subject, String body) {
        JavaMailSender sender = mailSenderProvider.getIfAvailable();
        if (sender == null) return false;
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(mailFrom);
            msg.setTo(to);
            msg.setSubject("[Placement Portal] " + subject);
            msg.setText(body);
            sender.send(msg);
            return true;
        } catch (Exception ex) {
            log.warn("Failed to send email to {}: {}", to, ex.getMessage());
            return false;
        }
    }

    @Transactional(readOnly = true)
    public AnalyticsDtos.PageResponse<AnalyticsDtos.NotificationDto> getMyNotifications(Long userId, Pageable pageable) {
        Page<AnalyticsDtos.NotificationDto> page = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(n -> AnalyticsDtos.NotificationDto.builder()
                        .id(n.getId())
                        .title(n.getTitle())
                        .message(n.getMessage())
                        .type(n.getType())
                        .isRead(n.getIsRead())
                        .emailSent(n.getEmailSent())
                        .createdAt(n.getCreatedAt())
                        .build());
        return AnalyticsDtos.PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Notification not found");
        }
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        List<Notification> unread = notificationRepository.findByUserIdAndIsReadFalse(userId);
        unread.forEach(n -> n.setIsRead(true));
        notificationRepository.saveAll(unread);
    }
}
