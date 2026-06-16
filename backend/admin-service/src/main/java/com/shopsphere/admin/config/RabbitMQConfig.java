package com.shopsphere.admin.config;

import com.shopsphere.common.constants.RabbitMQConstants;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public Queue orderPlacedAdminQueue() {
        return QueueBuilder.durable(RabbitMQConstants.QUEUE_ADMIN_ORDER_PLACED)
                .withArgument("x-dead-letter-exchange", RabbitMQConstants.DLX_EXCHANGE).build();
    }

    @Bean
    public Queue userRegisteredQueue() {
        return QueueBuilder.durable(RabbitMQConstants.QUEUE_ADMIN_USER_REGISTERED)
                .withArgument("x-dead-letter-exchange", RabbitMQConstants.DLX_EXCHANGE).build();
    }

    @Bean
    public Queue stockLowAlertQueue() {
        return QueueBuilder.durable(RabbitMQConstants.QUEUE_ADMIN_STOCK_LOW)
                .withArgument("x-dead-letter-exchange", RabbitMQConstants.DLX_EXCHANGE).build();
    }
    
    @Bean
    public Queue stockRestockedQueue() {
        return QueueBuilder.durable(RabbitMQConstants.QUEUE_ADMIN_STOCK_RESTOCKED)
                .withArgument("x-dead-letter-exchange", RabbitMQConstants.DLX_EXCHANGE).build();
    }

    @Bean
    public TopicExchange orderExchange() {
        return new TopicExchange(RabbitMQConstants.ORDER_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange authExchange() {
        return new DirectExchange(RabbitMQConstants.AUTH_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange catalogExchange() {
        return new DirectExchange(RabbitMQConstants.CATALOG_EXCHANGE, true, false);
    }

    @Bean
    public Binding bindOrderPlacedAdmin() {
        return BindingBuilder.bind(orderPlacedAdminQueue()).to(orderExchange()).with(RabbitMQConstants.ROUTING_ORDER_PLACED);
    }

    @Bean
    public Binding bindUserRegistered() {
        return BindingBuilder.bind(userRegisteredQueue()).to(authExchange()).with(RabbitMQConstants.ROUTING_USER_REGISTERED);
    }

    @Bean
    public Binding bindStockLowAlert() {
        return BindingBuilder.bind(stockLowAlertQueue()).to(catalogExchange()).with(RabbitMQConstants.ROUTING_STOCK_LOW);
    }

    @Bean
    public Binding bindStockRestocked() {
        return BindingBuilder.bind(stockRestockedQueue()).to(catalogExchange()).with(RabbitMQConstants.ROUTING_STOCK_RESTOCKED);
    }
}
