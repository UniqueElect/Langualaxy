package com.langualaxy.config;

import com.langualaxy.entity.AppUser;
import com.langualaxy.entity.UserRole;
import com.langualaxy.repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminSetup implements ApplicationRunner {
    private final AdminProperties adminProperties;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSetup(AdminProperties adminProperties, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.adminProperties = adminProperties;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String username = adminProperties.username();
        if (username == null || username.isBlank() || userRepository.existsByUsername(username)) {
            return;
        }
        AppUser admin = new AppUser(username, adminProperties.email(),
                passwordEncoder.encode(adminProperties.password()));
        admin.setRole(UserRole.ADMIN);
        userRepository.save(admin);
    }
}
