package com.example.realtimechat.moderation;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ModerationEventRepository extends JpaRepository<ModerationEvent, Long> {
}

