package com.langualaxy.service;

import com.langualaxy.dto.TokenDTO;
import com.langualaxy.dto.UserDTO;
import com.langualaxy.entity.AppUser;
import com.langualaxy.exception.ConflictException;
import com.langualaxy.mapper.UserMapper;
import com.langualaxy.repository.UserRepository;
import com.langualaxy.request.LoginRequest;
import com.langualaxy.request.RegisterRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    private final AuthenticationManager authenticationManager;
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    public AuthService(PasswordEncoder passwordEncoder, UserRepository userRepository,
                       UserMapper userMapper, AuthenticationManager authenticationManager, JwtService jwtService,
                       RefreshTokenService refreshTokenService) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    public UserDTO register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("User with username " + request.username() + " already exists");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new ConflictException("User with email " + request.email() + " already exists");
        }
        String encoded = passwordEncoder.encode(request.password());
        AppUser user = new AppUser(request.username(), request.email(), encoded);
        return userMapper.toDto(userRepository.save(user));
    }

    public TokenDTO login(LoginRequest request) {
        String username = request.username();
        UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(
                username, request.password());
        authenticationManager.authenticate(authRequest);
        String jwt = jwtService.generateToken(username);
        AppUser user = userRepository.findByUsername(username).orElseThrow();
        String refreshToken = refreshTokenService.create(user);
        log.info("User {} logged in successfully", username);
        return new TokenDTO(jwt, refreshToken);
    }

    @Transactional
    public TokenDTO refresh(String refreshToken) {
        AppUser user = refreshTokenService.rotate(refreshToken);
        String refresh = refreshTokenService.create(user);
        String access = jwtService.generateToken(user.getUsername());
        return new TokenDTO(access, refresh);
    }

    public void logout(String refreshToken) {
        refreshTokenService.delete(refreshToken);
    }
}
