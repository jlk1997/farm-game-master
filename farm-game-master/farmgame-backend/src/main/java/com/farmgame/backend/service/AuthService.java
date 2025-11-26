package com.farmgame.backend.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.farmgame.backend.dto.AuthResponse;
import com.farmgame.backend.dto.LoginRequest;
import com.farmgame.backend.dto.RegisterRequest;
import com.farmgame.backend.entity.User;
import com.farmgame.backend.repository.UserRepository;
import com.farmgame.backend.security.JwtService;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final TypeReference<Map<String, Object>> MAP_TYPE = new TypeReference<Map<String, Object>>() {};

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ObjectMapper objectMapper;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       ObjectMapper objectMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.getUsername().trim();
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            return new AuthResponse(false, "用户名已存在", null, null);
        }
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword().trim()));
        userRepository.save(user);

        String token = jwtService.generateToken(user.getUsername());
        return new AuthResponse(true, "注册成功", token, Collections.emptyMap());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String username = request.getUsername().trim();
        String rawPassword = request.getPassword().trim();

        Optional<User> userOptional = userRepository.findByUsernameIgnoreCase(username);
        if (!userOptional.isPresent()) {
            return new AuthResponse(false, "用户不存在", null, null);
        }

        User user = userOptional.get();
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            return new AuthResponse(false, "密码错误", null, null);
        }

        Map<String, Object> save = extractSave(user);
        String token = jwtService.generateToken(user.getUsername());
        return new AuthResponse(true, "登录成功", token, save);
    }

    private Map<String, Object> extractSave(User user) {
        if (user.getSaveData() == null || user.getSaveData().isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(user.getSaveData(), MAP_TYPE);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("存档数据解析失败", e);
        }
    }
}

