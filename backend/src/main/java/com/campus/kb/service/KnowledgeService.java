package com.campus.kb.service;

import com.campus.kb.domain.entity.Knowledge;
import com.campus.kb.dto.SearchResult;

import java.util.List;

public interface KnowledgeService {

    List<SearchResult> search(String query, String category, int limit);

    List<String> categories();
}
