package com.campus.kb;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class E2ETest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void seededDataIsSearchableThroughHttp() throws Exception {
        mockMvc.perform(post("/api/search?limit=3")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"宿舍几点关门\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0].title", containsString("门禁")))
                .andExpect(jsonPath("$.data[0].answer", containsString("23:00")));
    }

    @Test
    void categoryFilterWorks() throws Exception {
        mockMvc.perform(post("/api/search?limit=20")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"query\":\"申请\",\"category\":\"学籍\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].category").value("学籍"));
    }

    @Test
    void categoriesEndpointReturnsFiveCategories() throws Exception {
        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(5));
    }
}
