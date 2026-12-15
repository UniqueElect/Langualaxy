package com.langualaxy.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langualaxy.config.SecurityConfig;
import com.langualaxy.config.TestProperties;
import com.langualaxy.dto.TestDTO;
import com.langualaxy.dto.TestResult;
import com.langualaxy.exception.ConflictException;
import com.langualaxy.exception.NotFoundException;
import com.langualaxy.request.*;
import com.langualaxy.service.JwtService;
import com.langualaxy.service.TestService;
import io.jsonwebtoken.MalformedJwtException;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TestController.class)
@Import(SecurityConfig.class)
public class TestControllerTest {
    @MockBean
    TestProperties testProperties;
    @MockBean
    JwtService jwtService;
    @MockBean
    UserDetailsService userDetailsService;
    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockBean
    TestService testService;

    @Test
    void getTest() throws Exception {
        when(testService.getTestById(2L)).thenReturn(new TestDTO(2L, "IQ test", 1L));
        mockMvc.perform(get("/api/tests/get/{testId}", 2L))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("IQ test"));
    }

    @Test
    void createTestWithValidTokenReturns201() throws Exception {
        TestCreationRequest request = validRequest();
        when(jwtService.readJwt("good")).thenReturn("admin");
        when(userDetailsService.loadUserByUsername("admin"))

                .thenReturn(User.withUsername("admin").password("x").roles("ADMIN").build());
        when(testService.createTest(any())).thenReturn(new TestDTO(1L, "IQ test", 1L));

        mockMvc.perform(post("/api/tests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "Bearer good"))
                .andExpect(status().isCreated());
    }

    @Test
    void createTestWithBadTokenReturns401() throws Exception {
        TestCreationRequest request = validRequest();
        when(jwtService.readJwt("bad")).thenThrow(new MalformedJwtException("bad"));
        mockMvc.perform(post("/api/tests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
                        .header("Authorization", "Bearer bad"))
                .andExpect(status().isUnauthorized());
        verify(testService, never()).createTest(any());
    }

    @Test
    void createTestWithoutTokenReturns401() throws Exception {
        TestCreationRequest request = validRequest();
        mockMvc.perform(post("/api/tests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
        verify(testService, never()).createTest(any());
    }

    @NotNull
    private static TestCreationRequest validRequest() {
        OptionRequest option1 = new OptionRequest();
        option1.setText("4");
        option1.setCorrect(true);

        OptionRequest option2 = new OptionRequest();
        option2.setText("5");
        option2.setCorrect(false);

        QuestionRequest question = new QuestionRequest();
        question.setText("2 + 2 = ?");
        question.setOptions(List.of(option1, option2));

        TestCreationRequest request = new TestCreationRequest();
        request.setName("IQ test");
        request.setQuestions(List.of(question));
        return request;
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createTestWithNoQuestionsReturnsBadRequest() throws Exception {

        TestCreationRequest request = new TestCreationRequest();
        request.setName("IQ test");

        when(testService.createTest(any())).thenReturn(new TestDTO(1L, "IQ test", 1L));

        mockMvc.perform(post("/api/tests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateWithOutdatedVersionReturns409() throws Exception {
        TestUpdateRequest request = new TestUpdateRequest("Iq test", 1L);
        when(testService.updateTest(eq(2L), any(TestUpdateRequest.class)))
                .thenThrow(new ConflictException("Your data is outdated"));
        mockMvc.perform(post("/api/tests/edit/{testId}", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }

    @Test
    void getMissingTestReturns404() throws Exception {
        when(testService.getTestById(2L)).thenThrow(new NotFoundException("Test", 2L));
        mockMvc.perform(get("/api/tests/get/{testId}", 2L))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "USER")
    void updateWithoutAdminRoleReturns403() throws Exception {
        TestUpdateRequest request = new TestUpdateRequest("Iq test", 1L);
        mockMvc.perform(post("/api/tests/edit/{testId}", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(status().isForbidden());
        verify(testService, never()).updateTest(any(), any());
    }

    @Test
    @WithMockUser(roles = "USER")
    void userCanSubmitTest() throws Exception {
        TestSubmitRequest request = new TestSubmitRequest();
        request.setAnswers(new HashMap<>());
        when(testService.submitTest(eq(2L), any(TestSubmitRequest.class)))
                .thenReturn(new TestResult(new HashSet<>()));
        mockMvc.perform(post("/api/tests/{testId}/submit", 2L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(jsonPath("$.correct").isArray())
                .andExpect(status().isOk());
    }
}
