package com.phonepe.user.grpc;

import com.phonepe.grpc.user.*;
import com.phonepe.user.entity.User;
import com.phonepe.user.repository.UserRepository;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.Optional;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class UserGrpcService extends UserServiceGrpc.UserServiceImplBase {
    
    private final UserRepository userRepository;
    
    @Override
    public void getUser(GetUserRequest request, StreamObserver<GetUserResponse> responseObserver) {
        try {
            Optional<User> userOpt = userRepository.findById(request.getUserId());
            
            if (userOpt.isEmpty()) {
                responseObserver.onError(new RuntimeException("User not found"));
                return;
            }
            
            User user = userOpt.get();
            GetUserResponse response = GetUserResponse.newBuilder()
                    .setUserId(user.getId())
                    .setPhoneNumber(user.getPhoneNumber())
                    .setEmail(user.getEmail() != null ? user.getEmail() : "")
                    .setFullName(user.getFullName())
                    .setStatus(mapUserStatus(user.getStatus()))
                    .setCreatedAt(user.getCreatedAt().toEpochSecond(java.time.ZoneOffset.UTC))
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error in getUser gRPC call: ", e);
            responseObserver.onError(e);
        }
    }
    
    @Override
    public void validateUser(ValidateUserRequest request, StreamObserver<ValidateUserResponse> responseObserver) {
        try {
            Optional<User> userOpt = userRepository.findById(request.getUserId());
            
            ValidateUserResponse.Builder responseBuilder = ValidateUserResponse.newBuilder();
            
            if (userOpt.isEmpty()) {
                responseBuilder.setIsValid(false).setMessage("User not found");
            } else {
                User user = userOpt.get();
                boolean isValid = user.getStatus() == User.UserStatus.ACTIVE &&
                        user.getPhoneNumber().equals(request.getPhoneNumber());
                
                responseBuilder.setIsValid(isValid)
                        .setMessage(isValid ? "User is valid" : "User validation failed");
            }
            
            responseObserver.onNext(responseBuilder.build());
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error in validateUser gRPC call: ", e);
            responseObserver.onError(e);
        }
    }
    
    @Override
    public void updateUserStatus(UpdateUserStatusRequest request, StreamObserver<UpdateUserStatusResponse> responseObserver) {
        try {
            Optional<User> userOpt = userRepository.findById(request.getUserId());
            
            if (userOpt.isEmpty()) {
                responseObserver.onError(new RuntimeException("User not found"));
                return;
            }
            
            User user = userOpt.get();
            user.setStatus(mapGrpcUserStatus(request.getStatus()));
            userRepository.save(user);
            
            UpdateUserStatusResponse response = UpdateUserStatusResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("User status updated successfully")
                    .build();
            
            responseObserver.onNext(response);
            responseObserver.onCompleted();
            
        } catch (Exception e) {
            log.error("Error in updateUserStatus gRPC call: ", e);
            responseObserver.onError(e);
        }
    }
    
    private UserStatus mapUserStatus(User.UserStatus status) {
        return switch (status) {
            case ACTIVE -> UserStatus.ACTIVE;
            case INACTIVE -> UserStatus.INACTIVE;
            case SUSPENDED -> UserStatus.SUSPENDED;
            case BLOCKED -> UserStatus.BLOCKED;
        };
    }
    
    private User.UserStatus mapGrpcUserStatus(UserStatus status) {
        return switch (status) {
            case ACTIVE -> User.UserStatus.ACTIVE;
            case INACTIVE -> User.UserStatus.INACTIVE;
            case SUSPENDED -> User.UserStatus.SUSPENDED;
            case BLOCKED -> User.UserStatus.BLOCKED;
            case UNRECOGNIZED -> User.UserStatus.INACTIVE;
        };
    }
}