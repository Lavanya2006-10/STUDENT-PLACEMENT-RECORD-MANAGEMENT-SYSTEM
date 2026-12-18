package com.placement.entity;

import com.placement.entity.enums.OfferStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "placement_results", uniqueConstraints = {
        @UniqueConstraint(name = "uk_placement_results_app", columnNames = "application_id")
}, indexes = {
        @Index(name = "idx_results_student", columnList = "student_id"),
        @Index(name = "idx_results_company", columnList = "company_id"),
        @Index(name = "idx_results_selected_at", columnList = "selected_at")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PlacementResult {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "application_id", nullable = false, foreignKey = @ForeignKey(name = "fk_results_application"))
    private Application application;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "student_id", nullable = false, foreignKey = @ForeignKey(name = "fk_results_student"))
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "company_id", nullable = false, foreignKey = @ForeignKey(name = "fk_results_company"))
    private Company company;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "drive_id", nullable = false, foreignKey = @ForeignKey(name = "fk_results_drive"))
    private PlacementDrive drive;

    @Column(name = "package_lpa", nullable = false, precision = 6, scale = 2)
    private BigDecimal packageLpa;

    @Column(name = "job_role", nullable = false, length = 150)
    private String jobRole;

    @Column(name = "offer_letter_path", length = 500)
    private String offerLetterPath;

    @Enumerated(EnumType.STRING)
    @Column(name = "offer_status", nullable = false, length = 25)
    @Builder.Default
    private OfferStatus offerStatus = OfferStatus.ISSUED;

    @Column(name = "selected_at", nullable = false)
    private LocalDate selectedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.selectedAt == null) this.selectedAt = LocalDate.now();
        if (this.offerStatus == null) this.offerStatus = OfferStatus.ISSUED;
    }
}
