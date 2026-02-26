package com.example.realtimechat.moderation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProfanityWordRepository extends JpaRepository<ProfanityWord, Long> {

    List<ProfanityWord> findByIsActiveTrue();
}

