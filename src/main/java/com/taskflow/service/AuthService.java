package com.taskflow.service;

import com.taskflow.common.util.InputNormalizer;
import com.taskflow.dto.request.auth.LoginRequest;
import com.taskflow.dto.request.auth.RegisterRequest;
import com.taskflow.dto.response.auth.AuthResponse;
import com.taskflow.dto.response.auth.UserResponse;
import com.taskflow.entity.UserEntity;
import com.taskflow.exception.ApiException;
import com.taskflow.mapper.AuthMapper;
import com.taskflow.mapper.UserMapper;
import com.taskflow.repository.UserRepository;
import com.taskflow.security.JwtService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final AuthMapper authMapper;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            UserMapper userMapper,
            AuthMapper authMapper
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
        this.authMapper = authMapper;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        String normalizedEmail = InputNormalizer.normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw ApiException.conflict("email already in use");
        }

        UserEntity user = new UserEntity();
        user.setName(InputNormalizer.trimToNull(request.name()));
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));

        UserEntity savedUser = userRepository.save(user);
        log.info("User registered userId={} email={}", savedUser.getId(), savedUser.getEmail());

        return userMapper.toUserResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = InputNormalizer.normalizeEmail(request.email());
        UserEntity user = userRepository.findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(ApiException::invalidCredentials);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw ApiException.invalidCredentials();
        }

        String token = jwtService.generateToken(user);
        log.info("User logged in userId={} email={}", user.getId(), user.getEmail());

        return authMapper.toAuthResponse(token, jwtService.extractExpiration(token), user);
    }
}
