package com.campus.kb.service;

import com.campus.kb.domain.entity.Knowledge;
import com.campus.kb.dto.SearchResult;
import com.campus.kb.repository.KnowledgeRepository;
import com.campus.kb.service.impl.KnowledgeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KnowledgeServiceImplTest {

    private KnowledgeRepository repository;
    private KnowledgeService service;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(KnowledgeRepository.class);
        service = new KnowledgeServiceImpl(repository);
        when(repository.findAll()).thenReturn(sampleData());
        when(repository.findByCategory(anyString())).thenAnswer(inv -> {
            String cat = inv.getArgument(0);
            return sampleData().stream().filter(k -> cat.equals(k.getCategory())).toList();
        });
    }

    @Test
    void searchByExactQuestionReturnsHit() {
        List<SearchResult> results = service.search("宿舍几点关门", null, 5);
        assertFalse(results.isEmpty());
        assertTrue(results.get(0).getTitle().contains("门禁"));
    }

    @Test
    void searchByPartialTokenReturnsHit() {
        List<SearchResult> results = service.search("关门时间", null, 5);
        assertFalse(results.isEmpty());
        assertTrue(results.stream().anyMatch(r -> r.getTitle().contains("门禁")));
    }

    @Test
    void searchByKeywordReturnsHit() {
        List<SearchResult> results = service.search("知网", null, 5);
        assertFalse(results.isEmpty());
        assertTrue(results.get(0).getCategory().equals("图书馆"));
    }

    @Test
    void searchByCategoryFiltersResults() {
        List<SearchResult> results = service.search("申请", "学籍", 5);
        assertFalse(results.isEmpty());
        assertTrue(results.stream().allMatch(r -> r.getCategory().equals("学籍")));
    }

    @Test
    void searchWithNoMatchReturnsEmpty() {
        List<SearchResult> results = service.search("外星人 visitation", null, 5);
        assertTrue(results.isEmpty());
    }

    @Test
    void searchWithBlankQueryReturnsEmpty() {
        assertTrue(service.search("   ", null, 5).isEmpty());
        assertTrue(service.search(null, null, 5).isEmpty());
    }

    @Test
    void respectLimit() {
        List<SearchResult> results = service.search("选课", null, 2);
        assertTrue(results.size() <= 2);
    }

    @Test
    void categoriesAreDistinctAndSorted() {
        List<String> categories = service.categories();
        assertEquals(List.of("图书馆", "学籍", "宿舍", "选课"), categories);
    }

    private List<Knowledge> sampleData() {
        return List.of(
                make(1L, "宿舍门禁时间", "宿舍几点关门", "门禁时间为23:00", "宿舍", "门禁 晚归 关门时间 23点"),
                make(2L, "选课开放时间", "选课什么时候开始", "开学前两周开放", "选课", "选课时间 选课开放"),
                make(3L, "知网访问", "在校外能访问知网吗", "通过VPN访问知网", "图书馆", "知网 电子资源 VPN"),
                make(4L, "转专业申请", "什么时候申请转专业", "第一学年第二学期", "学籍", "转专业 申请时间")
        );
    }

    private Knowledge make(Long id, String title, String question, String answer, String category, String keywords) {
        Knowledge k = new Knowledge();
        k.setId(id);
        k.setTitle(title);
        k.setQuestion(question);
        k.setAnswer(answer);
        k.setCategory(category);
        k.setKeywords(keywords);
        return k;
    }
}
