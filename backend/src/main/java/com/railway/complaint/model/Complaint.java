package com.railway.complaint.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "complaints")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tracking_number", nullable = false, unique = true, length = 50)
    private String trackingNumber;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "train_number", length = 20)
    private String trainNumber;

    @Column(name = "train_name", length = 100)
    private String trainName;

    @Column(name = "pnr_number", length = 20)
    private String pnrNumber;

    @Column(name = "journey_date", length = 30)
    private String journeyDate;

    @Column(name = "coach_number", length = 20)
    private String coachNumber;

    @Column(name = "seat_number", length = 20)
    private String seatNumber;

    // AI Generated Attributes
    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false, length = 20)
    private String priority; // HIGH, MEDIUM, LOW

    @Column(nullable = false, length = 100)
    private String department;

    @Column(name = "confidence_score")
    private Double confidenceScore;

    // Operational Status (SUBMITTED, UNDER_REVIEW, IN_PROGRESS, RESOLVED, REJECTED)
    @Column(nullable = false, length = 20)
    private String status;

    @Column(name = "assigned_department", length = 100)
    private String assignedDepartment;

    @Column(name = "admin_remark", columnDefinition = "TEXT")
    private String adminRemark;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "passenger_id", nullable = false)
    private User passenger;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
