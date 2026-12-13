package com.risencore.risencore_api.controller;

import com.risencore.risencore_api.dto.ChangePasswordRequestDTO;
import com.risencore.risencore_api.dto.UserDataExportDTO;
import com.risencore.risencore_api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Endpoints for managing user accounts and profiles")
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "Change User Password",
            description =
                    "Allows a non-demo user to change their password. The request must include the"
                            + " current password and the new password.",
            responses = {
                @io.swagger.v3.oas.annotations.responses.ApiResponse(
                        responseCode = "200",
                        description = "Password changed successfully"),
                @io.swagger.v3.oas.annotations.responses.ApiResponse(
                        responseCode = "400",
                        description = "Bad Request - Invalid input data"),
                @io.swagger.v3.oas.annotations.responses.ApiResponse(
                        responseCode = "401",
                        description = "Unauthorized - Invalid current password")
            })
    @PatchMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @Valid @RequestBody ChangePasswordRequestDTO request) {
        userService.changePassword(request);
        return ResponseEntity.ok("Password changed successfully");
    }

    @Operation(
            summary = "Export Current User Data",
            description = "Exports all tasks, habits, budget entries, and wellness logs as JSON.")
    @GetMapping("/me/export")
    public ResponseEntity<UserDataExportDTO> exportMyData() {
        return ResponseEntity.ok(userService.exportCurrentUserData());
    }

    @Operation(
            summary = "Delete Own Account",
            description =
                    "Immediately and permanently deletes the authenticated sandbox or demo account"
                            + " and all associated records.")
    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteMyAccount() {
        userService.deleteCurrentUserAccount();
        return ResponseEntity.noContent().build();
    }
}
