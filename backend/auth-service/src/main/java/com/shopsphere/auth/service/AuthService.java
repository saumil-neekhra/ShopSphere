package com.shopsphere.auth.service;

import com.shopsphere.auth.dto.*;
import com.shopsphere.auth.model.RefreshToken;
import com.shopsphere.auth.model.User;
import com.shopsphere.auth.repository.RefreshTokenRepository;
import com.shopsphere.auth.repository.UserRepository;
import com.shopsphere.common.dto.UserDTO;
import com.shopsphere.common.enums.Role;
import com.shopsphere.common.exception.ConflictException;
import com.shopsphere.common.exception.ResourceNotFoundException;
import com.shopsphere.common.exception.UnauthorizedException;
import com.shopsphere.common.message.UserRegisteredMessage;
import com.shopsphere.common.util.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RabbitMQPublisher rabbitPublisher;

    private final Map<String, String> otpStorage = new ConcurrentHashMap<>();

    @Transactional
    public void signupRequest(SignupRequest request) {
        String trimmedEmail = request.getEmail() != null ? request.getEmail().trim() : null;
        if (userRepository.findByEmail(trimmedEmail).isPresent()) {
            throw new ConflictException("Email already registered");
        }

        User user = User.builder()
                .name(request.getName())
                .email(trimmedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .isActive(false)
                .build();
        userRepository.save(user);

        String otp = String.format("%06d", new java.util.Random().nextInt(999999));
        otpStorage.put(trimmedEmail + "_SIGNUP", otp);

        rabbitPublisher.publishSignupOtp(trimmedEmail, otp);
        System.out.println("SIGNUP OTP for " + trimmedEmail + ": " + otp); // Kept for debugging
    }

    @Transactional
    public UserDTO signupVerify(OtpRequest request) {
        String trimmedEmail = request.getEmail() != null ? request.getEmail().trim() : null;
        String savedOtp = otpStorage.get(trimmedEmail + "_SIGNUP");
        if (savedOtp == null || !savedOtp.equals(request.getOtp())) {
            throw new UnauthorizedException("Invalid or expired OTP");
        }

        User user = userRepository.findByEmail(trimmedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setActive(true);
        user = userRepository.save(user);
        otpStorage.remove(trimmedEmail + "_SIGNUP");

        UserRegisteredMessage msg = UserRegisteredMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .registeredAt(LocalDateTime.now())
                .build();
        rabbitPublisher.publishUserRegistered(msg);

        return mapToDTO(user);
    }

    // Keep existing login method signature but update refresh token
    @Transactional
    public AuthResponse login(LoginRequest request) {
        String trimmedEmail = request.getEmail() != null ? request.getEmail().trim() : null;
        User user = userRepository.findByEmail(trimmedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid credentials");
        }
        if (!user.isActive()) {
            throw new UnauthorizedException("Account is disabled or not verified");
        }

        String accessToken = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        refreshTokenRepository.deleteByUserId(user.getId());

        log.info("User logged in successfully: {}", user.getEmail());

        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .userId(user.getId())
                .expiryDate(LocalDateTime.now().plusDays(7))
                .isRevoked(false)
                .build();
        refreshTokenRepository.save(refreshToken);

        return new AuthResponse(accessToken, refreshToken.getToken(), user.getRole().name());
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken oldToken = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (oldToken.isRevoked() || oldToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new UnauthorizedException("Refresh token expired or revoked");
        }

        User user = oldToken.getUser();
        String newAccessToken = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());

        // Generate new refresh token and delete old
        refreshTokenRepository.delete(oldToken);
        
        log.info("Token refreshed for user: {}", user.getEmail());

        RefreshToken newRefreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .userId(user.getId())
                .expiryDate(LocalDateTime.now().plusDays(7))
                .isRevoked(false)
                .build();
        refreshTokenRepository.save(newRefreshToken);

        return new AuthResponse(newAccessToken, newRefreshToken.getToken(), user.getRole().name());
    }

    public UserDTO getProfile(String email) {
        String trimmedEmail = email != null ? email.trim() : null;
        User user = userRepository.findByEmail(trimmedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToDTO(user);
    }

    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        return mapToDTO(user);
    }

    public UserDTO searchAdminUser(String emailFragment) {
        User user = userRepository.findFirstByEmailContainingIgnoreCase(emailFragment)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToDTO(user);
    }

    public long countCustomers() {
        return userRepository.countByRole(Role.CUSTOMER);
    }

    @Transactional
    public UserDTO updateProfile(String email, com.shopsphere.auth.dto.UserProfileUpdateDTO request) {
        String trimmedEmail = email != null ? email.trim() : null;
        User user = userRepository.findByEmail(trimmedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (request.getName() != null) user.setName(request.getName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getGender() != null) user.setGender(request.getGender());
        if (request.getAddress() != null) user.setAddress(request.getAddress());
        
        log.info("User profile updated for email: {}", email);
        
        return mapToDTO(userRepository.save(user));
    }

    @Transactional
    public void logout(String email) {
        String trimmedEmail = email != null ? email.trim() : null;
        User user = userRepository.findByEmail(trimmedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        refreshTokenRepository.deleteByUserId(user.getId());
        log.info("User logged out: {}", email);
    }

    public void forgotPasswordRequest(ForgotPasswordRequest request) {
        String email = request.getEmail() != null ? request.getEmail().trim() : null;
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        String otp = String.format("%06d", new java.util.Random().nextInt(999999));
        otpStorage.put(email + "_PWD", otp);

        rabbitPublisher.publishForgotPasswordOtp(email, otp);
        System.out.println("PWD OTP for " + email + ": " + otp); // Kept for debugging
    }

    @Transactional
    public void forgotPasswordVerify(String otp, ResetPasswordRequest pwdRequest) {
        String email = pwdRequest.getEmail() != null ? pwdRequest.getEmail().trim() : null;
        String savedOtp = otpStorage.get(email + "_PWD");
        if (savedOtp == null || !savedOtp.equals(otp)) {
            throw new UnauthorizedException("Invalid or expired OTP");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setPassword(passwordEncoder.encode(pwdRequest.getNewPassword()));
        userRepository.save(user);
        otpStorage.remove(email + "_PWD");

        refreshTokenRepository.deleteByUserId(user.getId());
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest pwdRequest) {
        String trimmedEmail = email != null ? email.trim() : null;
        User user = userRepository.findByEmail(trimmedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(pwdRequest.getOldPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid current password");
        }

        user.setPassword(passwordEncoder.encode(pwdRequest.getNewPassword()));
        userRepository.save(user);

        refreshTokenRepository.deleteByUserId(user.getId());
    }

    private UserDTO mapToDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .isActive(user.isActive())
                .phone(user.getPhone())
                .gender(user.getGender())
                .address(user.getAddress())
                .build();
    }

    @Transactional
    public void initAdmin(SignupRequest request) {
        long adminCount = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN)
                .count();
        if (adminCount > 0) {
            throw new UnauthorizedException("Admin already initialized");
        }

        String trimmedEmail = request.getEmail() != null ? request.getEmail().trim() : null;
        if (userRepository.findByEmail(trimmedEmail).isPresent()) {
            throw new ConflictException("Email already registered");
        }

        User admin = User.builder()
                .name(request.getName())
                .email(trimmedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ADMIN)
                .isActive(true) // instantly active
                .build();
        userRepository.save(admin);
    }

    @Transactional
    public void createAdmin(SignupRequest request) {
        String trimmedEmail = request.getEmail() != null ? request.getEmail().trim() : null;
        if (userRepository.findByEmail(trimmedEmail).isPresent()) {
            throw new ConflictException("Email already registered");
        }

        User admin = User.builder()
                .name(request.getName())
                .email(trimmedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.ADMIN)
                .isActive(true) // instantly active
                .build();
        userRepository.save(admin);
    }
}
