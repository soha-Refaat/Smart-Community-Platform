package com.smartcommunity.platform.model;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;

@Entity
@Table(name="assignments",uniqueConstraints = @UniqueConstraint(columnNames = "request_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", unique = true, nullable = false)
    private Request request;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User volunteer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private AssignmentStatus status = AssignmentStatus.ASSIGNED;

    @Column(nullable = false, updatable = false)
    private LocalDateTime assignedAt;

    @Column(length = 500)
    private String proofImage;

    @Column(length = 1000)
    private String proofNotes;

    private LocalDateTime completedAt;

    @PrePersist
    private void onCreate(){
        this.assignedAt = LocalDateTime.now();
    }
}

