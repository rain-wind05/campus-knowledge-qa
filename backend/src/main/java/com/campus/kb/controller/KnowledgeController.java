package com.campus.kb.controller;

import com.campus.kb.dto.ApiResponse;
import com.campus.kb.dto.SearchRequest;
import com.campus.kb.dto.SearchResult;
import com.campus.kb.service.KnowledgeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @PostMapping("/search")
    public ApiResponse<List<SearchResult>> search(
            @Valid @RequestBody SearchRequest request,
            @RequestParam(defaultValue = "5") int limit) {
        return ApiResponse.ok(knowledgeService.search(request.getQuery(), request.getCategory(), limit));
    }

    @GetMapping("/categories")
    public ApiResponse<List<String>> categories() {
        return ApiResponse.ok(knowledgeService.categories());
    }

    @GetMapping("/health")
    public ApiResponse<String> health() {
        return ApiResponse.ok("ok");
    }
}
