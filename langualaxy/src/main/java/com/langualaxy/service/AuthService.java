package com.langualaxy.service;

import com.langualaxy.dto.TokenDTO;
import com.langualaxy.dto.UserDTO;
import com.langualaxy.entity.AppUser;
import com.langualaxy.exception.ConflictException;
import com.langualaxy.mapper.UserMapper;
import com.langualaxy.repository.UserRepository;
import com.langualaxy.request.LoginRequest;
import com.langualaxy.request.RegisterRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JwtService jwtService;

    private final AuthenticationManager authenticationManager;

    public AuthService(PasswordEncoder passwordEncoder, UserRepository userRepository,
                       UserMapper userMapper, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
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
        UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(
                request.username(), request.password());
        authenticationManager.authenticate(authRequest);
        String jwt = jwtService.generateToken(request.username());
        return new TokenDTO(jwt);
    }
}
