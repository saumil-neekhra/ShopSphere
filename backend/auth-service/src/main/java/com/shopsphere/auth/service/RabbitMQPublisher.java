package com.shopsphere.auth.service;

import com.shopsphere.common.constants.RabbitMQConstants;
import com.shopsphere.common.message.UserRegisteredMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RabbitMQPublisher {
    
    private final RabbitTemplate rabbitTemplate;

    public void publishUserRegistered(UserRegisteredMessage msg) {
        rabbitTemplate.convertAndSend(RabbitMQConstants.AUTH_EXCHANGE, RabbitMQConstants.ROUTING_USER_REGISTERED, msg);
    }

    public void publishSignupOtp(String email, String otp) {
        Map<String, String> payload = new HashMap<>();
        payload.put("email", email);
        payload.put("otp", otp);
        rabbitTemplate.convertAndSend(RabbitMQConstants.AUTH_EXCHANGE, RabbitMQConstants.ROUTING_SIGNUP_OTP, payload);
    }

    public void publishForgotPasswordOtp(String email, String otp) {
        Map<String, String> payload = new HashMap<>();
        payload.put("email", email);
        payload.put("otp", otp);
        rabbitTemplate.convertAndSend(RabbitMQConstants.AUTH_EXCHANGE, RabbitMQConstants.ROUTING_FORGOT_PASSWORD, payload);
    }
}
