package com.langualaxy.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.langualaxy.AbstractIntegrationTest;
import com.langualaxy.dto.TokenDTO;
import com.langualaxy.entity.AppUser;
import com.langualaxy.repository.UserRepository;
import com.langualaxy.request.LoginRequest;
import com.langualaxy.request.RefreshTokenRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
public class AuthControllerIT extends AbstractIntegrationTest {
    @Autowired
    MockMvc mockMvc;
    @Autowired
    UserRepository userRepository;
    @Autowired
    PasswordEncoder passwordEncoder;
    @Autowired
    ObjectMapper objectMapper;

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    @Test
    void refreshRotatesTokenAndRejectsOldOne() throws Exception {
        String password = passwordEncoder.encode("password");
        userRepository.save(new AppUser("refreshtester", "refresh@gmai.com", password));
        LoginRequest loginRequest = new LoginRequest("refreshtester", "password");
        TokenDTO tokenDTO = objectMapper.readValue(mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(), TokenDTO.class);
        String refresh = tokenDTO.refreshToken();
        RefreshTokenRequest refreshTokenRequest = new RefreshTokenRequest(refresh);
        TokenDTO newRefresh = objectMapper.readValue(mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshTokenRequest)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(), TokenDTO.class);
        assertNotEquals(refresh, newRefresh.refreshToken());
        mockMvc.perform(post("/api/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshTokenRequest)))
                .andExpect(status().isUnauthorized());
    }
}
