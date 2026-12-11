package com.langualaxy.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langualaxy.config.SecurityConfig;
import com.langualaxy.dto.UserDTO;
import com.langualaxy.exception.ConflictException;
import com.langualaxy.request.RegisterRequest;
import com.langualaxy.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
public class AuthControllerTest {
    @Autowired
    MockMvc mockMvc;
    @Autowired
    ObjectMapper objectMapper;
    @MockBean
    AuthService authService;

    @Test
    void register() throws Exception {
        RegisterRequest request = new RegisterRequest
                ("Tester", "tester@gmail.com", "sdfasdfdf");
        when(authService.register(request)).thenReturn(
                new UserDTO(1L, request.username(), request.email()));
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("Tester"))
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void registerWithBlankUsernameReturns400() throws Exception {
        RegisterRequest request = new RegisterRequest
                ("  ", "tester@gmail.com", "sdfasdfdf");
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
        verify(authService, never()).register(any());
    }

    @Test
    void registerWithExistingUsernameReturns409() throws Exception {
        RegisterRequest request = new RegisterRequest
                ("Tester", "tester@gmail.com", "sdfasdfdf");
        when(authService.register(request)).thenThrow(new ConflictException("User already exists"));
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());
    }
}
