package com.gd.api.orato.domain.user;

import com.gd.api.orato.domain.user.dto.OnboardingDto;
import com.gd.api.orato.domain.user.dto.UpdateProfileDto;
import com.gd.api.orato.domain.user.dto.UserResponseDto;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Service for User domain logic.
 * Follows Single Responsibility Principle - only user business logic.
 * Follows Dependency Inversion Principle - depends on abstractions (interfaces).
 */
@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado: " + email));
    }

    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado"));
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
    }

    @Transactional
    public User createUser(String email, String password, String name) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email já está em uso");
        }

        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .name(name)
                .role(Role.FREE)
                .availableMinutes(50) // Free tier
                .build();

        return userRepository.save(user);
    }

    @Transactional
    public UserResponseDto completeOnboarding(Long userId, OnboardingDto dto) {
        User user = findById(userId);
        
        user.completeOnboarding(dto.getEnglishLevel(), dto.getObjectives());
        user = userRepository.save(user);
        
        return mapToDto(user);
    }

    @Transactional
    public UserResponseDto updateProfile(Long userId, UpdateProfileDto dto) {
        User user = findById(userId);

        // Check if email is being changed and if it's already in use
        if (!user.getEmail().equals(dto.getEmail())) {
            if (userRepository.existsByEmail(dto.getEmail())) {
                throw new IllegalArgumentException("Email já está em uso");
            }
            user.setEmail(dto.getEmail());
        }

        user.setName(dto.getName());
        if (dto.getPhotoUrl() != null) {
            user.setPhotoUrl(dto.getPhotoUrl());
        }

        user = userRepository.save(user);
        return mapToDto(user);
    }

    @Transactional
    public void updateLastLogin(Long userId) {
        User user = findById(userId);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Transactional
    public void generatePasswordResetToken(String email, String token) {
        User user = findByEmail(email);
        user.setPasswordResetToken(token);
        user.setPasswordResetExpiry(LocalDateTime.now().plusHours(1));
        userRepository.save(user);
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        User user = userRepository.findByPasswordResetToken(token)
                .orElseThrow(() -> new IllegalArgumentException("Token inválido"));

        if (user.getPasswordResetExpiry().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Token expirado");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetExpiry(null);
        userRepository.save(user);
    }

    @Transactional
    public void consumeMinutes(Long userId, int minutes) {
        User user = findById(userId);
        
        if (!user.hasUnlimitedAccess()) {
            user.consumeMinutes(minutes);
            userRepository.save(user);
        }
    }

    @Transactional
    public void incrementStreak(Long userId) {
        User user = findById(userId);
        user.incrementStreak();
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUserProfile(Long userId) {
        User user = findById(userId);
        return mapToDto(user);
    }

    // Mapper method - could be extracted to a separate Mapper class for larger projects
    private UserResponseDto mapToDto(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .photoUrl(user.getPhotoUrl())
                .role(user.getRole())
                .englishLevel(user.getEnglishLevel())
                .objectives(user.getObjectives())
                .availableMinutes(user.getAvailableMinutes())
                .currentStreak(user.getCurrentStreak())
                .onboardingCompleted(user.getOnboardingCompleted())
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }
}
