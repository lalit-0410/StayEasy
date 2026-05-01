package com.PG.Stay.Entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class User {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false)
        private String name;

        @Column(nullable = false, unique = true)
        private String email;

        @Column(nullable = false)
        private String password;          // BCrypt hashed

        @Column(nullable = false)
        private String role;              // USER | OWNER | ADMIN

        @Column(nullable = false)
        @Builder.Default
        private boolean active = true;

        private String phone;

        @Builder.Default
        private LocalDateTime createdAt = LocalDateTime.now();
    }

