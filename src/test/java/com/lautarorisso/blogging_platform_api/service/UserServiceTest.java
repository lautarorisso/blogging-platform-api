package com.lautarorisso.blogging_platform_api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.lautarorisso.blogging_platform_api.dto.ChangePasswordRequest;
import com.lautarorisso.blogging_platform_api.dto.UserProfileResponse;
import com.lautarorisso.blogging_platform_api.dto.UserUpdateRequest;
import com.lautarorisso.blogging_platform_api.exception.InvalidCredentialsException;
import com.lautarorisso.blogging_platform_api.exception.UserNotFoundException;
import com.lautarorisso.blogging_platform_api.model.UserEntity;
import com.lautarorisso.blogging_platform_api.repository.UserRepository;
import com.lautarorisso.blogging_platform_api.security.Role;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserService userService;

    private UserEntity user;

    @BeforeEach
    void setUp() {
        user = new UserEntity();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("encodedPassword");
        user.setRole(Role.USER);
        user.setBio("Test bio");
    }

    @Test
    void shouldGetProfile() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        UserProfileResponse response = userService.getProfile("testuser");

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("testuser", response.getUsername());
        assertEquals("Test bio", response.getBio());
        verify(userRepository, times(1)).findByUsername("testuser");
    }

    @Test
    void shouldThrowWhenUserNotFoundOnGetProfile() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            userService.getProfile("nonexistent");
        });
    }

    @Test
    void shouldUpdateProfile() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userRepository.save(any(UserEntity.class))).thenReturn(user);

        UserUpdateRequest request = new UserUpdateRequest();
        request.setBio("Updated bio");

        UserProfileResponse response = userService.updateProfile("testuser", request);

        assertNotNull(response);
        assertEquals("Updated bio", response.getBio());
        verify(userRepository, times(1)).save(any(UserEntity.class));
    }

    @Test
    void shouldUpdateProfileWithNullBio() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(userRepository.save(any(UserEntity.class))).thenReturn(user);

        UserUpdateRequest request = new UserUpdateRequest();

        UserProfileResponse response = userService.updateProfile("testuser", request);

        assertNotNull(response);
        assertEquals("Test bio", response.getBio());
        verify(userRepository, times(1)).save(any(UserEntity.class));
    }

    @Test
    void shouldDeleteUser() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));

        userService.deleteUser("testuser");

        verify(userRepository, times(1)).delete(user);
    }

    @Test
    void shouldThrowWhenUserNotFoundOnDelete() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            userService.deleteUser("nonexistent");
        });

        verify(userRepository, never()).delete(any());
    }

    @Test
    void shouldChangePassword() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPassword", "encodedPassword")).thenReturn(true);
        when(passwordEncoder.encode("newPassword")).thenReturn("newEncodedPassword");
        when(userRepository.save(any(UserEntity.class))).thenReturn(user);

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("oldPassword");
        request.setNewPassword("newPassword");

        userService.changePassword("testuser", request);

        verify(passwordEncoder, times(1)).matches("oldPassword", "encodedPassword");
        verify(passwordEncoder, times(1)).encode("newPassword");
        verify(userRepository, times(1)).save(any(UserEntity.class));
    }

    @Test
    void shouldThrowOnWrongCurrentPassword() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "encodedPassword")).thenReturn(false);

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("wrongPassword");
        request.setNewPassword("newPassword");

        assertThrows(InvalidCredentialsException.class, () -> {
            userService.changePassword("testuser", request);
        });

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenUserNotFoundOnChangePassword() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());

        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setCurrentPassword("oldPassword");
        request.setNewPassword("newPassword");

        assertThrows(UserNotFoundException.class, () -> {
            userService.changePassword("nonexistent", request);
        });
    }
}
