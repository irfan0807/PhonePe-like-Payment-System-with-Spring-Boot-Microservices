package com.phonepe.user.service;

import com.phonepe.common.dto.BaseResponse;
import com.phonepe.user.dto.UserLoginRequest;
import com.phonepe.user.dto.UserRegistrationRequest;
import com.phonepe.user.dto.UserResponse;
import com.phonepe.user.entity.User;
import com.phonepe.user.repository.UserRepository;
import com.phonepe.user.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    
    @Transactional
    public BaseResponse<Map<String, Object>> registerUser(UserRegistrationRequest request) {
        try {
            // Check if user already exists
            if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
                return BaseResponse.error("User with this phone number already exists", "USER_EXISTS");
            }
            
            if (request.getEmail() != null && userRepository.existsByEmail(request.getEmail())) {
                return BaseResponse.error("User with this email already exists", "EMAIL_EXISTS");
            }
            
            // Create new user
            User user = User.builder()
                    .phoneNumber(request.getPhoneNumber())
                    .email(request.getEmail())
                    .fullName(request.getFullName())
                    .passwordHash(passwordEncoder.encode(request.getPassword()))
                    .pin(passwordEncoder.encode(request.getPin()))
                    .status(User.UserStatus.ACTIVE)
                    .isPhoneVerified(false)
                    .isEmailVerified(false)
                    .isKycCompleted(false)
                    .build();
            
            user = userRepository.save(user);
            
            // Generate JWT token
            String token = jwtUtil.generateToken(user.getId());
            
            // Cache user data in Redis
            cacheUserData(user);
            
            // Publish user registration event
            publishUserRegistrationEvent(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("user", UserResponse.from(user));
            response.put("token", token);
            
            return BaseResponse.success("User registered successfully", response);
            
        } catch (Exception e) {
            log.error("Error registering user: ", e);
            return BaseResponse.error("Registration failed", "REGISTRATION_ERROR");
        }
    }
    
    public BaseResponse<Map<String, Object>> loginUser(UserLoginRequest request) {
        try {
            Optional<User> userOpt = userRepository.findByPhoneNumber(request.getPhoneNumber());
            
            if (userOpt.isEmpty()) {
                return BaseResponse.error("Invalid credentials", "INVALID_CREDENTIALS");
            }
            
            User user = userOpt.get();
            
            if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
                return BaseResponse.error("Invalid credentials", "INVALID_CREDENTIALS");
            }
            
            if (user.getStatus() != User.UserStatus.ACTIVE) {
                return BaseResponse.error("Account is not active", "ACCOUNT_INACTIVE");
            }
            
            // Generate JWT token
            String token = jwtUtil.generateToken(user.getId());
            
            // Cache user data in Redis
            cacheUserData(user);
            
            Map<String, Object> response = new HashMap<>();
            response.put("user", UserResponse.from(user));
            response.put("token", token);
            
            return BaseResponse.success("Login successful", response);
            
        } catch (Exception e) {
            log.error("Error during login: ", e);
            return BaseResponse.error("Login failed", "LOGIN_ERROR");
        }
    }
    
    public BaseResponse<UserResponse> getUserById(String userId) {
        try {
            // Try to get from cache first
            UserResponse cachedUser = (UserResponse) redisTemplate.opsForValue().get("user:" + userId);
            if (cachedUser != null) {
                return BaseResponse.success(cachedUser);
            }
            
            Optional<User> userOpt = userRepository.findById(userId);
            if (userOpt.isEmpty()) {
                return BaseResponse.error("User not found", "USER_NOT_FOUND");
            }
            
            User user = userOpt.get();
            UserResponse userResponse = UserResponse.from(user);
            
            // Cache the user data
            redisTemplate.opsForValue().set("user:" + userId, userResponse, 1, TimeUnit.HOURS);
            
            return BaseResponse.success(userResponse);
            
        } catch (Exception e) {
            log.error("Error getting user by ID: ", e);
            return BaseResponse.error("Failed to get user", "GET_USER_ERROR");
        }
    }
    
    private void cacheUserData(User user) {
        try {
            UserResponse userResponse = UserResponse.from(user);
            redisTemplate.opsForValue().set("user:" + user.getId(), userResponse, 1, TimeUnit.HOURS);
        } catch (Exception e) {
            log.error("Error caching user data: ", e);
        }
    }
    
    private void publishUserRegistrationEvent(User user) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("eventType", "USER_REGISTERED");
            event.put("userId", user.getId());
            event.put("phoneNumber", user.getPhoneNumber());
            event.put("email", user.getEmail());
            event.put("fullName", user.getFullName());
            event.put("timestamp", System.currentTimeMillis());
            
            kafkaTemplate.send("user-events", event);
        } catch (Exception e) {
            log.error("Error publishing user registration event: ", e);
        }
    }
}