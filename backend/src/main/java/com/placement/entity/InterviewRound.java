package com.placement.entity;

import com.placement.entity.enums.RoundResult;
import com.placement.entity.enums.RoundType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "interview_rounds", uniqueConstraints = {
        @UniqueConstraint(name = "uk_interview_app_round", columnNames = {"application_id", "round_type"})
}, indexes = {
        @Index(name = "idx_interview_scheduled", columnList = "scheduled_at"),
        @Index(name = "idx_interview_result", columnList = "result")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class InterviewRound {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "application_id", nullable = false, foreignKey = @ForeignKey(name = "fk_interview_application"))
    private Application application;

    @Enumerated(EnumType.STRING)
    @Column(name = "round_type", nullable = false, length = 30)
    private RoundType roundType;

    @Column(name = "round_name", nullable = false, length = 120)
    private String roundName;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(name = "venue_or_link", length = 255)
    private String venueOrLink;

    @Column(precision = 5, scale = 2)
    private BigDecimal score;

    @Column(name = "max_score", precision = 5, scale = 2)
    private BigDecimal maxScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    @Builder.Default
    private RoundResult result = RoundResult.PENDING;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by", foreignKey = @ForeignKey(name = "fk_interview_updated_by"))
    private User updatedBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = LocalDateTime.now();
        if (this.result == null) this.result = RoundResult.PENDING;
    }
}
