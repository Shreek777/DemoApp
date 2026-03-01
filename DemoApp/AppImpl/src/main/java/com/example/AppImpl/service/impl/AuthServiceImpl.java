package com.example.AppImpl.service.impl;

import com.example.AppImpl.dto.AuthRequest;
import com.example.AppImpl.dto.AuthResponse;
import com.example.AppImpl.dto.RegisterRequest;
import com.example.AppImpl.enity.User;
import com.example.AppImpl.exceptions.DataFetchException;
import com.example.AppImpl.exceptions.DataPersistenceException;
import com.example.AppImpl.exceptions.DuplicateResourceException;
import com.example.AppImpl.exceptions.ResourceNotFoundException;
import com.example.AppImpl.repository.UserRepository;
import com.example.AppImpl.security.JwtService;
import com.example.AppImpl.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;


    /**
     *
     * @param request
     * @return AuthResponse
     */
    @Override
    public AuthResponse register(RegisterRequest request) {
        log.info("Starting user registration for email: {}", request.getEmail());

        try {
            if (userRepository.existsByEmail(request.getEmail())) {
                log.warn("Registration failed because email already exists: {}", request.getEmail());
                throw new DuplicateResourceException(
                        "Email already registered: " + request.getEmail());
            }
            log.info("Email is available, proceeding to create user with role: {}", request.getRole());
            User user = User.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .role(request.getRole())
                    .status(User.UserStatus.ACTIVE)
                    .build();

            User savedUser = userRepository.save(user);
            String token = jwtService.generateToken(savedUser);

            log.info("User registered successfully with id: {} and role: {}", savedUser.getId(), savedUser.getRole());
            return AuthResponse.builder()
                    .token(token)
                    .email(savedUser.getEmail())
                    .role(savedUser.getRole().name())
                    .message("Registration successful")
                    .build();

        } catch (DuplicateResourceException ex) {
            log.warn("Duplicate resource exception during registration for email: {}", request.getEmail());
            throw ex;
        } catch (DataIntegrityViolationException ex) {
            log.error("Database constraint violation during registration for email: {}, error: {}", request.getEmail(), ex.getMessage());
            throw new DataPersistenceException("Registration failed due to a data constraint. Please check your input.", ex);
        } catch (DataAccessException ex) {
            log.error("Database access error during registration for email: {}, error: {}", request.getEmail(), ex.getMessage(), ex);
            throw new DataPersistenceException(
                    "Registration failed due to a database error. Please try again.", ex);
        }
    }

    // ─────────────────────────────────────────────
    // LOGIN
    // ─────────────────────────────────────────────
    @Override
    public AuthResponse login(AuthRequest request) {
        log.info("Starting login process for email: {}", request.getEmail());
        try {
            log.info("Authenticating credentials for email: {}", request.getEmail());

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            log.info("Credentials verified successfully for email: {}", request.getEmail());
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> {
                        log.error("User not found in database for email: {}", request.getEmail());
                        return new ResourceNotFoundException(
                                "User not found with email: " + request.getEmail());
                    });

            String token = jwtService.generateToken(user);

            log.info("Login successful for user with id: {} and role: {}", user.getId(), user.getRole());
            return AuthResponse.builder()
                    .token(token)
                    .email(user.getEmail())
                    .role(user.getRole().name())
                    .message("Login successful")
                    .build();

        } catch (BadCredentialsException ex) {
            log.error("Invalid credentials provided for email: {}", request.getEmail());
            throw new ResourceNotFoundException("Invalid email or password");
        } catch (ResourceNotFoundException ex) {
            log.error("Resource not found exception during login for email: {}", request.getEmail());
            throw ex;
        } catch (DataAccessException ex) {
            log.error("Database access error during login for email: {}, error: {}", request.getEmail(), ex.getMessage(), ex);
            throw new DataFetchException(
                    "Login failed due to a database error. Please try again.", ex);
        }
    }
}