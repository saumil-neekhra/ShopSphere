package com.shopsphere.notification.listener;

import com.shopsphere.common.constants.RabbitMQConstants;
import com.shopsphere.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthEventListener {

    private final EmailService emailService;

    @RabbitListener(queues = RabbitMQConstants.QUEUE_NOTIFICATION_USER_REGISTERED)
    public void handleUserRegistration(com.shopsphere.common.message.UserRegisteredMessage payload) {
        String email = payload.getEmail();
        log.info("Sending Welcome Email to: {}", email);
        String subject = "Welcome to ShopSphere!";
        String body = "Hello, thank you for registering at ShopSphere! We are thrilled to have you on board.";
        emailService.sendEmail(email, subject, body);
    }

    @RabbitListener(queues = RabbitMQConstants.QUEUE_NOTIFICATION_FORGOT_PASSWORD)
    public void handleForgotPassword(Map<String, String> payload) {
        String email = payload.get("email");
        String otpCode = payload.get("otp");
        log.info("Sending OTP Email to: {}", email);
        String subject = "ShopSphere Password Reset";
        String body = "Your OTP code for password reset is: " + otpCode;
        emailService.sendEmail(email, subject, body);
    }

    @RabbitListener(queues = RabbitMQConstants.QUEUE_NOTIFICATION_SIGNUP_OTP)
    public void handleSignupOtp(Map<String, String> payload) {
        String email = payload.get("email");
        String otpCode = payload.get("otp");
        log.info("Sending Signup OTP Email to: {}", email);
        String subject = "ShopSphere Registration OTP";
        String body = "Welcome to ShopSphere! Your OTP code to verify your account is: " + otpCode;
        emailService.sendEmail(email, subject, body);
    }
}
