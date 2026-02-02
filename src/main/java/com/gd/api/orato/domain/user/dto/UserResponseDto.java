package com.gd.api.orato.domain.user.dto;

import com.gd.api.orato.domain.user.EnglishLevel;
import com.gd.api.orato.domain.user.LearningObjective;
import com.gd.api.orato.domain.user.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

/**
 * DTO for User responses.
 * Follows DTO pattern - never expose entity directly.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {
    
    private Long id;
    private String email;
    private String name;
    private String photoUrl;
    private Role role;
    private EnglishLevel englishLevel;
    private Set<LearningObjective> objectives;
    private Integer availableMinutes;
    private Integer currentStreak;
    private Boolean onboardingCompleted;
    private LocalDateTime createdAt;
    private LocalDateTime lastLoginAt;
}
