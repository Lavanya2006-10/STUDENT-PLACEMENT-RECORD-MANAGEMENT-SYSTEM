package com.placement.entity;

import com.placement.entity.enums.PlacementStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "students", uniqueConstraints = {
        @UniqueConstraint(name = "uk_students_register_number", columnNames = "register_number"),
        @UniqueConstraint(name = "uk_students_email", columnNames = "email"),
        @UniqueConstraint(name = "uk_students_user_id", columnNames = "user_id")
}, indexes = {
        @Index(name = "idx_students_dept_batch", columnList = "department_id, graduation_year"),
        @Index(name = "idx_students_cgpa_backlogs", columnList = "cgpa, backlog_count"),
        @Index(name = "idx_students_status", columnList = "placement_status")
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_students_user"))
    private User user;

    @Column(name = "register_number", nullable = false, length = 40)
    private String registerNumber;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 20)
    private String phone;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "department_id", nullable = false, foreignKey = @ForeignKey(name = "fk_students_department"))
    private Department department;

    @Column(name = "year_of_study", nullable = false)
    private Integer yearOfStudy;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal cgpa;

    @Column(name = "tenth_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal tenthPercentage;

    @Column(name = "twelfth_percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal twelfthPercentage;

    @Column(name = "backlog_count", nullable = false)
    @Builder.Default
    private Integer backlogCount = 0;

    @Column(name = "graduation_year", nullable = false)
    private Integer graduationYear;

    @Column(columnDefinition = "TEXT")
    private String skills;

    @Column(name = "photo_path", length = 500)
    private String photoPath;

    @Enumerated(EnumType.STRING)
    @Column(name = "placement_status", nullable = false, length = 25)
    @Builder.Default
    private PlacementStatus placementStatus = PlacementStatus.UNPLACED;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.backlogCount == null) this.backlogCount = 0;
        if (this.placementStatus == null) this.placementStatus = PlacementStatus.UNPLACED;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
