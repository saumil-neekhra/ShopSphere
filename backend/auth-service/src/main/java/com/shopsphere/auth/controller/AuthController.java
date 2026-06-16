package com.shopsphere.auth.controller;

import com.shopsphere.auth.dto.*;
import com.shopsphere.auth.service.AuthService;
import com.shopsphere.common.dto.ApiResponse;
import com.shopsphere.common.dto.UserDTO;
import com.shopsphere.common.exception.UnauthorizedException;
import com.shopsphere.common.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController // automatically handling the conversion of Java objects into formats like JSON
                // or XML.
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication Controller", description = "Endpoints for user registration, login, and profile management")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/signup/request")
    @Operation(summary = "Request User signup", description = "Register a new user in the system and send OTP")
    public ResponseEntity<ApiResponse<Void>> signupRequest(@RequestBody SignupRequest request) {
        authService.signupRequest(request);
        return new ResponseEntity<>(ApiResponse.success(null, "OTP sent successfully to email"), HttpStatus.CREATED);
    }

    @PostMapping("/signup/verify")
    @Operation(summary = "Verify User signup", description = "Verify OTP to activate user account")
    public ResponseEntity<ApiResponse<UserDTO>> signupVerify(@RequestBody OtpRequest request) {
        UserDTO user = authService.signupVerify(request);
        return new ResponseEntity<>(ApiResponse.success(user, "User registered and verified successfully"),
                HttpStatus.CREATED);
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return JWT tokens")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Login successful"));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh token", description = "Obtain a new access token using a refresh token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Token refreshed successfully"));
    }

    @GetMapping("/me")
    @Operation(summary = "Get user profile", description = "Retrieve the profile of the currently authenticated user")
    public ResponseEntity<ApiResponse<UserDTO>> getProfile(java.security.Principal principal) {
        if (principal == null) {
            throw new UnauthorizedException("User not authenticated");
        }

        UserDTO user = authService.getProfile(principal.getName());
        return ResponseEntity.ok(ApiResponse.success(user, "Profile fetched"));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current user profile", description = "Updates name, phone, and gender")
    public ResponseEntity<ApiResponse<UserDTO>> updateProfile(
            java.security.Principal principal,
            @RequestBody com.shopsphere.auth.dto.UserProfileUpdateDTO updateRequest) {

        if (principal == null) {
            throw new UnauthorizedException("User not authenticated");
        }

        UserDTO updatedUser = authService.updateProfile(principal.getName(), updateRequest);
        return ResponseEntity.ok(ApiResponse.success(updatedUser, "Profile updated successfully"));
    }

    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Invalidate the user session")
    public ResponseEntity<ApiResponse<Void>> logout(java.security.Principal principal) {
        if (principal != null) {
            authService.logout(principal.getName());
        }
        return ResponseEntity.ok(ApiResponse.success(null, "Logged out successfully"));
    }

    @PostMapping("/changepassword")
    @Operation(summary = "Change password", description = "Update the password for the currently logged-in user")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            java.security.Principal principal,
            @RequestBody ChangePasswordRequest pwdRequest) {

        if (principal == null) {
            throw new UnauthorizedException("User not authenticated");
        }

        authService.changePassword(principal.getName(), pwdRequest);
        return ResponseEntity.ok(ApiResponse.success(null, "Password changed successfully. You have been logged out."));
    }

    @PostMapping("/forgotpassword/request")
    @Operation(summary = "Request Forgot Password OTP", description = "Send OTP to email for password reset")
    public ResponseEntity<ApiResponse<Void>> forgotPasswordRequest(@RequestBody ForgotPasswordRequest request) {
        authService.forgotPasswordRequest(request);
        return ResponseEntity.ok(ApiResponse.success(null, "OTP sent to email for password reset"));
    }

    @PostMapping("/forgotpassword/verify")
    @Operation(summary = "Verify Forgot Password OTP", description = "Verify OTP and set a new password")
    public ResponseEntity<ApiResponse<Void>> forgotPasswordVerify(
            @RequestParam("otp") String otp,
            @RequestBody ResetPasswordRequest pwdRequest) {

        authService.forgotPasswordVerify(otp, pwdRequest);
        return ResponseEntity.ok(
                ApiResponse.success(null, "Password reset successfully. You have been logged out of all sessions."));
    }

    @PostMapping("/admin/init")
    @Operation(summary = "Initialize first admin", description = "Create the first admin user if none exists")
    public ResponseEntity<ApiResponse<Void>> initAdmin(@RequestBody SignupRequest request) {
        authService.initAdmin(request);
        return new ResponseEntity<>(ApiResponse.success(null, "Admin initialized successfully"), HttpStatus.CREATED);
    }

    @PostMapping("/admin/create")
    @Operation(summary = "Create admin", description = "Create a new admin user (restricted to existing admins)")
    public ResponseEntity<ApiResponse<Void>> createAdmin(@RequestBody SignupRequest request,
            HttpServletRequest httpRequest) {
        authService.createAdmin(request);
        return new ResponseEntity<>(ApiResponse.success(null, "Admin created successfully"), HttpStatus.CREATED);
    }

    @GetMapping("/admin/users/search")
    @Operation(summary = "Search user by email", description = "Search user by email (Admin only)")
    public ResponseEntity<ApiResponse<UserDTO>> searchUser(@RequestParam(name = "email") String email) {
        UserDTO user = authService.searchAdminUser(email);
        return ResponseEntity.ok(ApiResponse.success(user, "User fetched successfully"));
    }

    @GetMapping("/admin/users/customer-count")
    @Operation(summary = "Count total customers", description = "Get the total count of users with CUSTOMER role (Admin only)")
    public ResponseEntity<ApiResponse<Long>> getCustomerCount() {
        return ResponseEntity
                .ok(ApiResponse.success(authService.countCustomers(), "Customer count fetched successfully"));
    }
    @GetMapping("/users/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieve user details by ID (Internal/Admin only)")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable(name = "id") Long id) {
        UserDTO user = authService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user, "User fetched successfully"));
    }
}
