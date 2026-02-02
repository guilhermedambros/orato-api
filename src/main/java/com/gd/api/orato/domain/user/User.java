package com.gd.api.orato.domain.user;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * User entity representing a user in the system.
 * Implements UserDetails for Spring Security integration.
 * Follows Single Responsibility Principle - only handles user data.
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_email", columnList = "email"),
        @Index(name = "idx_created_at", columnList = "createdAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    @Email(message = "Email deve ser válido")
    @NotBlank(message = "Email é obrigatório")
    private String email;

    @Column(nullable = false)
    @Size(min = 8, message = "Senha deve ter no mínimo 8 caracteres")
    private String password;

    @Column(nullable = false, length = 100)
    @NotBlank(message = "Nome é obrigatório")
    private String name;

    @Column(length = 500)
    private String photoUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private Role role = Role.FREE;

    @Enumerated(EnumType.STRING)
    private EnglishLevel englishLevel;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_objectives", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "objective")
    @Builder.Default
    private Set<LearningObjective> objectives = new HashSet<>();

    @Column(nullable = false)
    @Builder.Default
    private Integer availableMinutes = 50; // Free tier: 50 min/month

    @Column(nullable = false)
    @Builder.Default
    private Integer currentStreak = 0;

    @Column(nullable = false)
    @Builder.Default
    private Boolean onboardingCompleted = false;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    private LocalDateTime lastLoginAt;

    @Column(length = 500)
    private String passwordResetToken;

    private LocalDateTime passwordResetExpiry;

    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean accountNonExpired = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean accountNonLocked = true;

    @Column(nullable = false)
    @Builder.Default
    private Boolean credentialsNonExpired = true;

    // OAuth2 fields
    private String provider; // "google", "apple", "local"
    private String providerId;

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // UserDetails implementation
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return accountNonExpired;
    }

    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return credentialsNonExpired;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

    // Business methods
    public void completeOnboarding(EnglishLevel level, Set<LearningObjective> objectives) {
        this.englishLevel = level;
        this.objectives = objectives;
        this.onboardingCompleted = true;
    }

    public void consumeMinutes(int minutes) {
        if (this.availableMinutes < minutes) {
            throw new IllegalStateException("Minutos insuficientes");
        }
        this.availableMinutes -= minutes;
    }

    public void addMinutes(int minutes) {
        this.availableMinutes += minutes;
    }

    public void incrementStreak() {
        this.currentStreak++;
    }

    public void resetStreak() {
        this.currentStreak = 0;
    }

    public boolean hasUnlimitedAccess() {
        return role == Role.PRO || role == Role.PREMIUM || role == Role.ADMIN;
    }
}
