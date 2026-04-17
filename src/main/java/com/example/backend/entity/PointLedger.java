package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "point_ledger")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PointLedger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false)
    private PointSourceType sourceType;

    @Column(name = "source_id")
    private String sourceId; 

    @Column(nullable = false)
    private Double points;

    private String reason;

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy; 

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

