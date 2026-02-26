package com.example.realtimechat.moderation;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ModerationEngine {

    private final ProfanityWordRepository profanityWordRepository;

    @Value("${moderation.mask-character:*}")
    private String maskChar;

    @Value("${moderation.high-severity-threshold:3}")
    private int highSeverityThreshold;

    @Value("${moderation.block-severity-threshold:3}")
    private int blockSeverityThreshold;

    private volatile CachedRules cachedRules;

    public ModerationResult evaluate(ModerationRequest request) {
        CachedRules rules = loadRules();

        String normalized = normalize(request.rawText());

        List<Match> matches = findMatches(normalized, rules);
        if (matches.isEmpty()) {
            return new ModerationResult(ModerationDecision.ALLOW, request.rawText(), 0, List.of());
        }

        int maxSeverity = matches.stream().mapToInt(m -> m.word().getSeverity()).max().orElse(0);
        int totalSeverity = matches.stream().mapToInt(m -> m.word().getSeverity()).sum();

        Set<String> terms = new HashSet<>();
        for (Match m : matches) {
            terms.add(m.word().getTerm());
        }

        if (maxSeverity >= blockSeverityThreshold || totalSeverity >= highSeverityThreshold) {
            return new ModerationResult(
                    ModerationDecision.BLOCK,
                    "",
                    totalSeverity,
                    new ArrayList<>(terms)
            );
        }

        String masked = maskText(request.rawText(), matches);
        return new ModerationResult(
                ModerationDecision.MASK,
                masked,
                totalSeverity,
                new ArrayList<>(terms)
        );
    }

    public void invalidateCache() {
        cachedRules = null;
    }

    private synchronized CachedRules loadRules() {
        if (cachedRules != null) {
            return cachedRules;
        }
        List<ProfanityWord> activeWords = profanityWordRepository.findByIsActiveTrue();

        Map<String, ProfanityWord> exact = new HashMap<>();
        List<ProfanityWord> partial = new ArrayList<>();
        List<Pattern> regexes = new ArrayList<>();
        Map<Pattern, ProfanityWord> regexMap = new HashMap<>();

        for (ProfanityWord word : activeWords) {
            switch (word.getMatchType()) {
                case EXACT -> exact.put(word.getTerm().toLowerCase(Locale.ROOT), word);
                case PARTIAL -> partial.add(word);
                case REGEX -> {
                    Pattern p = Pattern.compile(word.getTerm(), Pattern.CASE_INSENSITIVE);
                    regexes.add(p);
                    regexMap.put(p, word);
                }
            }
        }

        cachedRules = new CachedRules(exact, partial, regexes, regexMap);
        return cachedRules;
    }

    private String normalize(String text) {
        if (text == null) return "";
        String lower = text.toLowerCase(Locale.ROOT);
        return lower;
    }

    private List<Match> findMatches(String normalized, CachedRules rules) {
        List<Match> matches = new ArrayList<>();

        String[] tokens = normalized.split("\\s+");
        int index = 0;
        for (String token : tokens) {
            ProfanityWord exactWord = rules.exact().get(token);
            if (exactWord != null) {
                matches.add(new Match(exactWord, token, index, index + token.length()));
            }
            index += token.length() + 1;
        }

        for (ProfanityWord word : rules.partial()) {
            String term = word.getTerm().toLowerCase(Locale.ROOT);
            int fromIndex = 0;
            while (true) {
                int pos = normalized.indexOf(term, fromIndex);
                if (pos == -1) break;
                matches.add(new Match(word, term, pos, pos + term.length()));
                fromIndex = pos + term.length();
            }
        }

        for (Pattern pattern : rules.regexes()) {
            var matcher = pattern.matcher(normalized);
            while (matcher.find()) {
                ProfanityWord word = rules.regexMap().get(pattern);
                if (word != null) {
                    matches.add(new Match(word, matcher.group(), matcher.start(), matcher.end()));
                }
            }
        }

        return matches;
    }

    private String maskText(String original, List<Match> matches) {
        if (matches.isEmpty()) return original;
        char[] chars = original.toCharArray();
        for (Match m : matches) {
            int start = Math.max(0, Math.min(m.start(), chars.length));
            int end = Math.max(start, Math.min(m.end(), chars.length));
            for (int i = start; i < end; i++) {
                chars[i] = maskChar.charAt(0);
            }
        }
        return new String(chars);
    }

    private record CachedRules(
            Map<String, ProfanityWord> exact,
            List<ProfanityWord> partial,
            List<Pattern> regexes,
            Map<Pattern, ProfanityWord> regexMap
    ) {}

    private record Match(
            ProfanityWord word,
            String text,
            int start,
            int end
    ) {}
}

