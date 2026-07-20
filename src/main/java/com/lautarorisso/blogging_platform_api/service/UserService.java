package com.lautarorisso.blogging_platform_api.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lautarorisso.blogging_platform_api.dto.UserProfileResponse;
import com.lautarorisso.blogging_platform_api.dto.UserUpdateRequest;
import com.lautarorisso.blogging_platform_api.exception.UserNotFoundException;
import com.lautarorisso.blogging_platform_api.model.UserEntity;
import com.lautarorisso.blogging_platform_api.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    public UserProfileResponse getProfile(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
        return toProfileResponse(user);
    }

    @Transactional
    public UserProfileResponse updateProfile(String username, UserUpdateRequest request) {
        log.info("Updating profile for user: {}", username);
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        return toProfileResponse(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(String username) {
        log.info("Deleting user: {}", username);
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UserNotFoundException(username));
        userRepository.delete(user);
    }

    private UserProfileResponse toProfileResponse(UserEntity user) {
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .bio(user.getBio())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
