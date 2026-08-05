package com.smartcommunity.platform.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.DateTimeException;
import java.time.LocalDateTime;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = "email"))
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private String name;
    @Column(nullable = false, unique = true, length = 150)
    private String email;
    @Column(length = 250)
    private String password;
    @Column(length = 30)
    private String phone;
    @Column(length = 100)
    private String city;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private Role role;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    @Builder.Default
    private UserStatus status = UserStatus.APPROVED;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = (this.role == Role.NGO || this.role == Role.VOLUNTEER)
                    ? UserStatus.PENDING
                    : UserStatus.APPROVED;
        }
    }
}
