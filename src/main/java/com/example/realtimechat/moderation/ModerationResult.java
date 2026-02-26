package com.example.realtimechat.moderation;

import java.util.List;

public record ModerationResult(
        ModerationDecision decision,
        String sanitizedText,
        int severityScore,
        List<String> matchedTerms
) {
}

