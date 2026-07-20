package com.lautarorisso.blogging_platform_api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lautarorisso.blogging_platform_api.dto.ChangePasswordRequest;
import com.lautarorisso.blogging_platform_api.dto.UserProfileResponse;
import com.lautarorisso.blogging_platform_api.dto.UserUpdateRequest;
import com.lautarorisso.blogging_platform_api.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import com.lautarorisso.blogging_platform_api.dto.ErrorResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "User Profile", description = "User profile management APIs")
@RestController
@RequestMapping("/users/me")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "Get current user profile", description = "Retrieves the profile of the currently authenticated user", tags = {
            "User Profile" })
    @ApiResponse(responseCode = "200", description = "Profile retrieved successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserProfileResponse.class)))
    @GetMapping
    @PreAuthorize("hasAuthority('USER') OR hasAuthority('ADMIN')")
    public ResponseEntity<UserProfileResponse> getProfile(Authentication authentication) {
        return ResponseEntity.ok(userService.getProfile(authentication.getPrincipal().toString()));
    }

    @Operation(summary = "Update current user profile", description = "Updates the bio of the currently authenticated user", tags = {
            "User Profile" })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Profile update details", required = true, content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserUpdateRequest.class)))
    @ApiResponse(responseCode = "200", description = "Profile updated successfully", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserProfileResponse.class)))
    @ApiResponse(responseCode = "400", description = "Invalid update data", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PutMapping
    @PreAuthorize("hasAuthority('USER') OR hasAuthority('ADMIN')")
    public ResponseEntity<UserProfileResponse> updateProfile(@Valid @RequestBody UserUpdateRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(userService.updateProfile(authentication.getPrincipal().toString(), request));
    }

    @Operation(summary = "Delete current user", description = "Deletes the currently authenticated user account", tags = {
            "User Profile" })
    @ApiResponse(responseCode = "204", description = "User deleted successfully")
    @DeleteMapping
    @PreAuthorize("hasAuthority('USER') OR hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteProfile(Authentication authentication) {
        userService.deleteUser(authentication.getPrincipal().toString());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Change password", description = "Changes the password of the currently authenticated user", tags = {
            "User Profile" })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Password change details", required = true, content = @Content(mediaType = "application/json", schema = @Schema(implementation = ChangePasswordRequest.class)))
    @ApiResponse(responseCode = "200", description = "Password changed successfully")
    @ApiResponse(responseCode = "400", description = "Invalid request or incorrect current password", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping("/change-password")
    @PreAuthorize("hasAuthority('USER') OR hasAuthority('ADMIN')")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request,
            Authentication authentication) {
        userService.changePassword(authentication.getPrincipal().toString(), request);
        return ResponseEntity.ok().build();
    }
}
