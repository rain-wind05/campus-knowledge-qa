package com.campus.kb.controller;

import com.campus.kb.dto.SearchResult;
import com.campus.kb.service.KnowledgeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(KnowledgeController.class)
class KnowledgeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private KnowledgeService knowledgeService;

    @Test
    void searchReturnsOk() throws Exception {
        SearchResult r = new SearchResult(1L, "宿舍门禁", "宿舍几点关门", "23:00关门", "宿舍", 20);
        when(knowledgeService.search(anyString(), nullable(String.class), anyInt())).thenReturn(List.of(r));

        mockMvc.perform(post("/api/search")
                        .param("limit", "5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"宿舍关门\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].title").value("宿舍门禁"));
    }

    @Test
    void searchWithBlankQueryReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    @Test
    void healthReturnsOk() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("ok"));
    }
}
