package com.phonepe.user.dto;

import com.phonepe.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private String id;
    private String phoneNumber;
    private String email;
    private String fullName;
    private User.UserStatus status;
    private Boolean isPhoneVerified;
    private Boolean isEmailVerified;
    private Boolean isKycCompleted;
    private LocalDateTime createdAt;
    
    public static UserResponse from(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .phoneNumber(user.getPhoneNumber())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .status(user.getStatus())
                .isPhoneVerified(user.getIsPhoneVerified())
                .isEmailVerified(user.getIsEmailVerified())
                .isKycCompleted(user.getIsKycCompleted())
                .createdAt(user.getCreatedAt())
                .build();
    }
}