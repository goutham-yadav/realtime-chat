package com.example.realtimechat.chat;

import com.example.realtimechat.user.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "messages", indexes = {
        @Index(name = "idx_messages_room_created_at", columnList = "room_id, createdAt"),
        @Index(name = "idx_messages_sender_id", columnList = "sender_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String rawContent;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String sanitizedContent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private MessageStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ModerationStatus moderationStatus;

    @Column(columnDefinition = "TEXT")
    private String moderationReason;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant deletedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "deleted_by")
    private User deletedBy;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        if (status == null) {
            status = MessageStatus.VISIBLE;
        }
        if (moderationStatus == null) {
            moderationStatus = ModerationStatus.NONE;
        }
    }
}

