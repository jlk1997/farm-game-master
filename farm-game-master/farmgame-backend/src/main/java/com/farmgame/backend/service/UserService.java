package com.farmgame.backend.service;

import com.farmgame.backend.dto.ApiResponse;
import com.farmgame.backend.entity.User;
import com.farmgame.backend.model.GameSave;
import com.farmgame.backend.repository.UserRepository;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;
    private final GameStateService stateService;

    public UserService(UserRepository userRepository,
                       com.fasterxml.jackson.databind.ObjectMapper objectMapper,
                       GameStateService stateService) {
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
        this.stateService = stateService;
    }

    @Transactional
    public ApiResponse save(String username, Map<String, Object> saveData) {
        User user = userRepository.findByUsernameIgnoreCase(username.trim()).orElse(null);
        if (user == null) {
            return new ApiResponse(false, "用户不存在，请先登录");
        }

        GameSave save = objectMapper.convertValue(saveData, GameSave.class);
        stateService.persist(user, save);
        return stateService.success(save, "存档已保存");
    }

    @Transactional(readOnly = true)
    public ApiResponse load(String username) {
        User user = userRepository.findByUsernameIgnoreCase(username.trim())
                .orElse(null);
        if (user == null) {
            return new ApiResponse(false, "用户不存在");
        }

        GameSave save = stateService.load(user);
        return stateService.success(save, "存档加载成功");
    }
}

