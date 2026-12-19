package com.langualaxy.controller;

import com.langualaxy.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class TestControllerIT extends AbstractIntegrationTest {
    @Autowired
    MockMvc mockMvc;

    @Test
    public void badSortPropertyReturns400() throws Exception {
        mockMvc.perform(get("/api/tests/all").param("sort", "abc"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void sortPropertyReturns200() throws Exception {
        mockMvc.perform(get("/api/tests/all").param("sort", "title"))
                .andExpect(status().isOk());
    }
}
