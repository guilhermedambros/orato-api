package com.gd.api.orato;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.gd.api.orato.domain.user.User;
import com.gd.api.orato.domain.user.UserRepository;
import com.gd.api.orato.domain.user.UserService;

@ExtendWith(MockitoExtension.class)
public class UserTests {
    @Mock 
    UserRepository userRepository;

    @Mock 
    PasswordEncoder passwordEncoder;

    @InjectMocks
    UserService userService;


    @Test
    void createUser_Success() {
        when(userRepository.existsByEmail("text@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword123");

        User result = userService.createUser("test@example.com", "password123", "Tester");
        assertNotNull(result);
        verify(userRepository).save(any(User.class));
    }
}
