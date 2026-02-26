package com.example.realtimechat.moderation;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "profanity_words",
        indexes = @Index(name = "idx_profanity_term_active", columnList = "term, isActive"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfanityWord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String term;

    @Column(nullable = false)
    private int severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ProfanityMatchType matchType;

    @Column(nullable = false)
    private boolean isActive;

    @Column
    private String notes;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        if (!isActive) {
            isActive = true;
        }
        if (matchType == null) {
            matchType = ProfanityMatchType.EXACT;
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}

