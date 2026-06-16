package com.shopsphere.notification.config;

import com.shopsphere.common.constants.RabbitMQConstants;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public DirectExchange authExchange() {
        return new DirectExchange(RabbitMQConstants.AUTH_EXCHANGE);
    }

    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(RabbitMQConstants.ORDER_EXCHANGE);
    }

    @Bean
    public Queue userRegisteredQueue() {
        return new Queue(RabbitMQConstants.QUEUE_NOTIFICATION_USER_REGISTERED);
    }

    @Bean
    public Queue forgotPasswordQueue() {
        return new Queue(RabbitMQConstants.QUEUE_NOTIFICATION_FORGOT_PASSWORD);
    }

    @Bean
    public Queue signupOtpQueue() {
        return new Queue(RabbitMQConstants.QUEUE_NOTIFICATION_SIGNUP_OTP);
    }

    @Bean
    public Queue orderPlacedQueue() {
        return new Queue(RabbitMQConstants.QUEUE_NOTIFICATION_ORDER_PLACED);
    }

    @Bean
    public Queue orderCancelledQueue() {
        return new Queue(RabbitMQConstants.QUEUE_NOTIFICATION_ORDER_CANCELLED);
    }

    @Bean
    public Binding bindingUserRegistered() {
        return BindingBuilder.bind(userRegisteredQueue()).to(authExchange()).with(RabbitMQConstants.ROUTING_USER_REGISTERED);
    }

    @Bean
    public Binding bindingForgotPassword() {
        return BindingBuilder.bind(forgotPasswordQueue()).to(authExchange()).with(RabbitMQConstants.ROUTING_FORGOT_PASSWORD);
    }

    @Bean
    public Binding bindingSignupOtp() {
        return BindingBuilder.bind(signupOtpQueue()).to(authExchange()).with(RabbitMQConstants.ROUTING_SIGNUP_OTP);
    }

    @Bean
    public Binding bindingOrderPlaced() {
        return BindingBuilder.bind(orderPlacedQueue()).to(orderExchange()).with(RabbitMQConstants.ROUTING_ORDER_PLACED);
    }

    @Bean
    public Binding bindingOrderCancelled() {
        return BindingBuilder.bind(orderCancelledQueue()).to(orderExchange()).with(RabbitMQConstants.ROUTING_ORDER_CANCELLED);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
