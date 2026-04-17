package com.example.backend.entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "join_requests")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder

public class JoinRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User applicant;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ApplicationStatus status;

    @Column(name = "note")
    private String note;

    @ManyToOne
    @JoinColumn(name = "reviewed_by", nullable =  true)
    private User reviewer;

    @Column(name = "created_at")
    private LocalDateTime requestTime; 

    @PrePersist
    protected void onCreate() {
        requestTime = LocalDateTime.now();
    }

    @Column(name = "check_at")
    private LocalDateTime checkTime; 
}
