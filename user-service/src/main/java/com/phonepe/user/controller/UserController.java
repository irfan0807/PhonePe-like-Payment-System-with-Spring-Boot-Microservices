package com.phonepe.user.controller;

import com.phonepe.common.dto.BaseResponse;
import com.phonepe.user.dto.UserLoginRequest;
import com.phonepe.user.dto.UserRegistrationRequest;
import com.phonepe.user.dto.UserResponse;
import com.phonepe.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @PostMapping("/register")
    public ResponseEntity<BaseResponse<Map<String, Object>>> register(
            @Valid @RequestBody UserRegistrationRequest request) {
        BaseResponse<Map<String, Object>> response = userService.registerUser(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/login")
    public ResponseEntity<BaseResponse<Map<String, Object>>> login(
            @Valid @RequestBody UserLoginRequest request) {
        BaseResponse<Map<String, Object>> response = userService.loginUser(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{userId}")
    public ResponseEntity<BaseResponse<UserResponse>> getUser(@PathVariable String userId) {
        BaseResponse<UserResponse> response = userService.getUserById(userId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/profile")
    public ResponseEntity<BaseResponse<UserResponse>> getProfile(
            @RequestHeader("X-User-Id") String userId) {
        BaseResponse<UserResponse> response = userService.getUserById(userId);
        return ResponseEntity.ok(response);
    }
}