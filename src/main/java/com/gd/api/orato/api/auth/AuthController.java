package com.gd.api.orato.api.auth;

import com.gd.api.orato.api.auth.dto.*;
import com.gd.api.orato.domain.user.User;
import com.gd.api.orato.domain.user.UserService;
import com.gd.api.orato.domain.user.dto.UserResponseDto;
import com.gd.api.orato.infrastructure.security.JwtTokenProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Authentication Controller.
 * Handles all authentication-related endpoints.
 * Follows RESTful principles and clean architecture.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // TODO: Configure properly for production
@Slf4j
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtTokenProvider tokenProvider;

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> register(@Valid @RequestBody RegisterRequestDto request) {
        log.info("Registering new user: {}", request.getEmail());

        // Create user
        User user = userService.createUser(
                request.getEmail(),
                request.getPassword(),
                request.getName()
        );

        // Authenticate
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Generate tokens
        String accessToken = tokenProvider.generateToken(authentication);
        String refreshToken = tokenProvider.generateRefreshToken(user.getEmail());

        // Map user to DTO
        UserResponseDto userDto = userService.getUserProfile(user.getId());

        AuthResponseDto response = AuthResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .user(userDto)
                .build();

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        log.info("User login attempt: {}", request.getEmail());

        // Authenticate
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Get user
        User user = userService.findByEmail(request.getEmail());
        
        // Update last login
        userService.updateLastLogin(user.getId());

        // Generate tokens
        String accessToken = tokenProvider.generateToken(authentication);
        String refreshToken = tokenProvider.generateRefreshToken(user.getEmail());

        // Map user to DTO
        UserResponseDto userDto = userService.getUserProfile(user.getId());

        AuthResponseDto response = AuthResponseDto.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .user(userDto)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<AuthResponseDto> refreshToken(@Valid @RequestBody RefreshTokenRequestDto request) {
        String refreshToken = request.getRefreshToken();

        if (!tokenProvider.validateToken(refreshToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String email = tokenProvider.getEmailFromToken(refreshToken);
        User user = userService.findByEmail(email);

        // Generate new access token
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user,
                null,
                user.getAuthorities()
        );
        
        String newAccessToken = tokenProvider.generateToken(authentication);
        String newRefreshToken = tokenProvider.generateRefreshToken(email);

        UserResponseDto userDto = userService.getUserProfile(user.getId());

        AuthResponseDto response = AuthResponseDto.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .user(userDto)
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDto request) {
        log.info("Password reset requested for: {}", request.getEmail());

        try {
            // Generate reset token
            String resetToken = UUID.randomUUID().toString();
            
            userService.generatePasswordResetToken(request.getEmail(), resetToken);

            // TODO: Send email with reset link
            // emailService.sendPasswordResetEmail(request.getEmail(), resetToken);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Email de recuperação enviado com sucesso");
            response.put("token", resetToken); // TODO: Remove in production, only for development

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error in password reset", e);
            // Don't reveal if email exists - security best practice
            Map<String, String> response = new HashMap<>();
            response.put("message", "Se o email existir, um link de recuperação será enviado");
            return ResponseEntity.ok(response);
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@Valid @RequestBody ResetPasswordRequestDto request) {
        log.info("Password reset attempt with token: {}", request.getToken());

        userService.resetPassword(request.getToken(), request.getNewPassword());

        Map<String, String> response = new HashMap<>();
        response.put("message", "Senha alterada com sucesso");

        return ResponseEntity.ok(response);
    }
}
