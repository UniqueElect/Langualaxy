package com.langualaxy.config;


import com.langualaxy.entity.AppUser;
import com.langualaxy.entity.UserRole;
import com.langualaxy.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AdminSetupTest {
    @Mock
    UserRepository userRepository;
    @Mock
    PasswordEncoder passwordEncoder;

    @Test
    void createsAdminWhenMissing() throws Exception {
        AdminSetup adminSetup = new AdminSetup(
                new AdminProperties("admin", "admin@gmail.com", "admin1234"),
                userRepository, passwordEncoder);
        when(passwordEncoder.encode("admin1234")).thenReturn("hashed");
        adminSetup.run(null);
        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userRepository).save(captor.capture());
        assertAll(
                () -> assertEquals(UserRole.ADMIN, captor.getValue().getRole()),
                () -> assertEquals("hashed", captor.getValue().getPassword())
        );
    }

    @Test
    void skipsWhenAdminExist() throws Exception {
        AdminSetup adminSetup = new AdminSetup(
                new AdminProperties("admin", "admin@gmail.com", "admin1234"),
                userRepository, passwordEncoder);
        when(userRepository.existsByUsername("admin")).thenReturn(true);
        adminSetup.run(null);
        verify(userRepository, never()).save(any());
    }

    @Test
    void skipsWhenAdminUsernameIsBlank() throws Exception {
        AdminSetup adminSetup = new AdminSetup(
                new AdminProperties("", "admin@gmail.com", "admin1234"),
                userRepository, passwordEncoder);
        adminSetup.run(null);
        verify(userRepository, never()).save(any());
    }
}
