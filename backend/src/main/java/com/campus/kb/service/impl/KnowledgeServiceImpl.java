package com.campus.kb.service.impl;

import com.campus.kb.domain.entity.Knowledge;
import com.campus.kb.dto.SearchResult;
import com.campus.kb.repository.KnowledgeRepository;
import com.campus.kb.service.KnowledgeService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class KnowledgeServiceImpl implements KnowledgeService {

    private static final Set<String> STOP_WORDS = Set.of(
            "的", "了", "吗", "呢", "啊", "吧", "是", "有", "在", "和", "与", "或",
            "我", "你", "他", "她", "它", "这", "那", "请", "问", "怎", "么", "什么",
            "如何", "可以", "是否", "多少", "哪", "几", "一", "个"
    );

    private static final int EXACT_TITLE_BONUS = 12;
    private static final int EXACT_FIELD_BONUS = 8;
    private static final int TOKEN_TITLE_BONUS = 5;
    private static final int TOKEN_KEYWORD_BONUS = 4;
    private static final int TOKEN_QUESTION_BONUS = 3;
    private static final int TOKEN_ANSWER_BONUS = 1;
    private static final int DEFAULT_LIMIT = 5;
    private static final int MAX_LIMIT = 20;

    private final KnowledgeRepository repository;

    public KnowledgeServiceImpl(KnowledgeRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<SearchResult> search(String query, String category, int limit) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        String q = query.trim().toLowerCase(Locale.ROOT);
        List<String> tokens = tokenize(q);
        List<Knowledge> pool = (category == null || category.isBlank())
                ? repository.findAll()
                : repository.findByCategory(category);

        int effectiveLimit = limit <= 0 ? DEFAULT_LIMIT : Math.min(limit, MAX_LIMIT);

        List<SearchResult> results = new ArrayList<>();
        for (Knowledge item : pool) {
            int score = score(item, q, tokens);
            if (score > 0) {
                results.add(new SearchResult(
                        item.getId(), item.getTitle(), item.getQuestion(),
                        item.getAnswer(), item.getCategory(), score));
            }
        }

        results.sort(Comparator.comparingInt(SearchResult::getScore).reversed()
                .thenComparing(SearchResult::getId));
        return results.stream().limit(effectiveLimit).toList();
    }

    @Override
    public List<String> categories() {
        return repository.findAll().stream()
                .map(Knowledge::getCategory)
                .filter(c -> c != null && !c.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    private int score(Knowledge item, String query, List<String> tokens) {
        String title = lower(item.getTitle());
        String question = lower(item.getQuestion());
        String answer = lower(item.getAnswer());
        String keywords = lower(item.getKeywords());

        int score = 0;
        if (title.contains(query)) {
            score += EXACT_TITLE_BONUS;
        }
        if (question.contains(query) || keywords.contains(query) || answer.contains(query)) {
            score += EXACT_FIELD_BONUS;
        }
        for (String token : tokens) {
            if (title.contains(token)) {
                score += TOKEN_TITLE_BONUS;
            }
            if (keywords.contains(token)) {
                score += TOKEN_KEYWORD_BONUS;
            }
            if (question.contains(token)) {
                score += TOKEN_QUESTION_BONUS;
            }
            if (answer.contains(token)) {
                score += TOKEN_ANSWER_BONUS;
            }
        }
        return score;
    }

    private List<String> tokenize(String query) {
        Set<String> tokens = new LinkedHashSet<>();
        StringBuilder buf = new StringBuilder();
        for (int i = 0; i < query.length(); i++) {
            char c = query.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                buf.append(c);
            } else {
                addToken(tokens, buf.toString());
                buf.setLength(0);
            }
        }
        addToken(tokens, buf.toString());

        List<String> result = new ArrayList<>();
        for (String token : tokens) {
            result.add(token);
            if (token.length() >= 4 && isChinese(token)) {
                for (int i = 0; i + 2 <= token.length(); i++) {
                    String bigram = token.substring(i, i + 2);
                    if (!STOP_WORDS.contains(bigram)) {
                        result.add(bigram);
                    }
                }
            }
        }
        return result;
    }

    private void addToken(Set<String> tokens, String raw) {
        if (raw == null || raw.isBlank()) {
            return;
        }
        String t = raw.trim();
        if (t.length() >= 2 && !STOP_WORDS.contains(t)) {
            tokens.add(t);
        }
    }

    private boolean isChinese(String s) {
        for (char c : s.toCharArray()) {
            if (Character.UnicodeScript.of(c) != Character.UnicodeScript.HAN) {
                return false;
            }
        }
        return true;
    }

    private String lower(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }
}
