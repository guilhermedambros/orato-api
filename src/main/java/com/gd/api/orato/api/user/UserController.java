package com.gd.api.orato.api.user;

import com.gd.api.orato.domain.user.User;
import com.gd.api.orato.domain.user.UserService;
import com.gd.api.orato.domain.user.dto.OnboardingDto;
import com.gd.api.orato.domain.user.dto.UpdateProfileDto;
import com.gd.api.orato.domain.user.dto.UserResponseDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * User Profile Controller.
 * Handles user profile and onboarding endpoints.
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<UserResponseDto> getProfile(@AuthenticationPrincipal User user) {
        UserResponseDto profile = userService.getUserProfile(user.getId());
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponseDto> updateProfile(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateProfileDto request
    ) {
        UserResponseDto updated = userService.updateProfile(user.getId(), request);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/onboarding")
    public ResponseEntity<UserResponseDto> completeOnboarding(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody OnboardingDto request
    ) {
        UserResponseDto updated = userService.completeOnboarding(user.getId(), request);
        return ResponseEntity.ok(updated);
    }
}
