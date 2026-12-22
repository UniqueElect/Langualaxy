package com.langualaxy.service;


import com.langualaxy.dto.TokenDTO;
import com.langualaxy.dto.UserDTO;
import com.langualaxy.entity.AppUser;
import com.langualaxy.exception.ConflictException;
import com.langualaxy.mapper.UserMapper;
import com.langualaxy.repository.UserRepository;
import com.langualaxy.request.LoginRequest;
import com.langualaxy.request.RegisterRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    UserRepository userRepository;
    @Mock
    PasswordEncoder passwordEncoder;
    @Mock
    AuthenticationManager authenticationManager;
    @Mock
    JwtService jwtService;
    @InjectMocks
    AuthService authService;
    @Spy
    UserMapper userMapper;
    @Mock
    RefreshTokenService refreshTokenService;

    @Test
    void repositorySavesEncodedPassword() {
        when(passwordEncoder.encode("aboba")).thenReturn("hashed");
        RegisterRequest request = new RegisterRequest
                ("Tester", "tester@gmail.com", "aboba");
        when(userRepository.save(any())).thenReturn(new AppUser());
        UserDTO user = authService.register(request);
        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertEquals("hashed", captor.getValue().getPassword());
    }

    @Test
    void repositoryDoesntSaveDupeUsername() {
        RegisterRequest request = new RegisterRequest
                ("Tester", "tester@gmail.com", "aboba");
        when(userRepository.existsByUsername("Tester")).thenReturn(true);
        assertThrows(ConflictException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginReturnsToken() {
        LoginRequest request = new LoginRequest("Tester", "12345678");
        UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(
                request.username(), request.password());
        when(jwtService.generateToken("Tester")).thenReturn("good");
        AppUser user = new AppUser("Tester", "aboba@gmail.com", "12345678");
        when(userRepository.findByUsername("Tester")).thenReturn
                (Optional.of(user));
        when(refreshTokenService.create(user)).thenReturn("refresh");
        TokenDTO tokenDTO = authService.login(request);
        assertEquals("good", tokenDTO.accessToken());
        assertEquals("refresh", tokenDTO.refreshToken());
        verify(authenticationManager).authenticate(authRequest);
    }

    @Test
    void authenticateThrowBadCredentials() {
        LoginRequest request = new LoginRequest("Tester", "12345678");
        UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(
                request.username(), request.password());
        when(authenticationManager.authenticate(authRequest))
                .thenThrow(new BadCredentialsException("Wrong username or password"));
        assertThrows(BadCredentialsException.class,
                () -> authService.login(request));
        verify(jwtService, never()).generateToken(any());
    }
}
