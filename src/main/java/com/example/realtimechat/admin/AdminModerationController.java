package com.example.realtimechat.admin;

import com.example.realtimechat.moderation.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/moderation")
@RequiredArgsConstructor
public class AdminModerationController {

    private final ProfanityWordRepository profanityWordRepository;
    private final ModerationEngine moderationEngine;
    private final UserRestrictionService userRestrictionService;

    @GetMapping("/profanity-words")
    public List<ProfanityWord> listProfanityWords() {
        return profanityWordRepository.findAll();
    }

    @PostMapping("/profanity-words")
    public ProfanityWord addProfanityWord(@RequestBody ProfanityWord word) {
        word.setId(null);
        ProfanityWord saved = profanityWordRepository.save(word);
        moderationEngine.invalidateCache();
        return saved;
    }

    @PutMapping("/profanity-words/{id}")
    public ProfanityWord updateProfanityWord(@PathVariable Long id, @RequestBody ProfanityWord updates) {
        ProfanityWord existing = profanityWordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Profanity word not found"));
        existing.setTerm(updates.getTerm());
        existing.setSeverity(updates.getSeverity());
        existing.setMatchType(updates.getMatchType());
        existing.setActive(updates.isActive());
        existing.setNotes(updates.getNotes());
        ProfanityWord saved = profanityWordRepository.save(existing);
        moderationEngine.invalidateCache();
        return saved;
    }

    @PostMapping("/ban")
    public UserBan banUser(@RequestParam Long userId,
                           @RequestParam UserRestrictionScope scope,
                           @RequestParam(required = false) Long roomId,
                           @RequestParam(required = false) String reason) {
        return userRestrictionService.banUser(userId, scope, roomId, reason, null);
    }

    @PostMapping("/mute")
    public UserMute muteUser(@RequestParam Long userId,
                             @RequestParam UserRestrictionScope scope,
                             @RequestParam(required = false) Long roomId,
                             @RequestParam(required = false) String reason) {
        return userRestrictionService.muteUser(userId, scope, roomId, reason, null);
    }
}

