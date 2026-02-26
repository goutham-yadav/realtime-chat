package com.example.realtimechat.moderation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface UserMuteRepository extends JpaRepository<UserMute, Long> {

    @Query("select m from UserMute m where m.user.id = :userId and " +
            "(m.expiresAt is null or m.expiresAt > :now)")
    List<UserMute> findActiveMutes(@Param("userId") Long userId, @Param("now") Instant now);
}

