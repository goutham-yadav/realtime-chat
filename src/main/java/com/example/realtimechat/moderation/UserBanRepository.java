package com.example.realtimechat.moderation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface UserBanRepository extends JpaRepository<UserBan, Long> {

    @Query("select b from UserBan b where b.user.id = :userId and " +
            "(b.expiresAt is null or b.expiresAt > :now)")
    List<UserBan> findActiveBans(@Param("userId") Long userId, @Param("now") Instant now);
}

