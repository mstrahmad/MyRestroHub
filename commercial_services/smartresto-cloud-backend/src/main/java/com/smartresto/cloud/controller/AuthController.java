package com.smartresto.cloud.controller;

import com.smartresto.cloud.entity.TenantEntity;
import com.smartresto.cloud.entity.UserEntity;
import com.smartresto.cloud.repository.TenantRepository;
import com.smartresto.cloud.repository.UserRepository;
import com.smartresto.cloud.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/v1/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");

        if (username == null || password == null) {
            Map<String, Object> err = new HashMap<>();
            err.put("status", "ERROR");
            err.put("message", "Username and password are required");
            return ResponseEntity.badRequest().body(err);
        }

        Optional<UserEntity> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty() || !passwordEncoder.matches(password, userOpt.get().getPasswordHash())) {
            Map<String, Object> err = new HashMap<>();
            err.put("status", "ERROR");
            err.put("message", "Invalid credentials");
            return ResponseEntity.status(401).body(err);
        }

        UserEntity user = userOpt.get();
        String token = jwtTokenProvider.generateToken(user.getUsername(), user.getTenantId(), user.getRole());

        Map<String, Object> response = new HashMap<>();
        response.put("status", "SUCCESS");
        response.put("accessToken", token);
        response.put("expiresIn", 900);
        response.put("tenantId", user.getTenantId());
        response.put("userRole", user.getRole());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/pair-device")
    public ResponseEntity<Map<String, Object>> pairDevice(@RequestBody Map<String, String> body) {
        String deviceName = body.getOrDefault("deviceName", "POS Terminal 1");
        Map<String, Object> response = new HashMap<>();
        response.put("status", "PAIRED");
        response.put("deviceId", UUID.randomUUID().toString());
        response.put("deviceName", deviceName);
        response.put("pairedAt", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }
}