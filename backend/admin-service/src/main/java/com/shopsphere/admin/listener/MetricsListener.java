package com.shopsphere.admin.listener;

import com.shopsphere.admin.entity.LowStockAlert;
import com.shopsphere.admin.entity.ProcessedMessage;
import com.shopsphere.admin.model.AdminMetrics;
import com.shopsphere.admin.repository.LowStockAlertRepository;
import com.shopsphere.admin.repository.MetricsRepository;
import com.shopsphere.admin.repository.ProcessedMessageRepository;
import com.shopsphere.common.constants.RabbitMQConstants;
import com.shopsphere.common.message.OrderPlacedMessage;
import com.shopsphere.common.message.StockLowAlertMessage;
import com.shopsphere.common.message.UserRegisteredMessage;
import com.rabbitmq.client.Channel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MetricsListener {

    private final MetricsRepository metricsRepository;
    private final ProcessedMessageRepository processedMessageRepository;
    private final LowStockAlertRepository lowStockAlertRepository;

    private AdminMetrics getMetrics() {
        return metricsRepository.findById("SINGLETON").orElseGet(() -> {
            AdminMetrics am = new AdminMetrics("SINGLETON", 0L, 0L, 0.0, 0);
            return metricsRepository.save(am);
        });
    }

    private boolean isAlreadyProcessed(String messageId, String queue) {
        if (messageId == null)
            return false;
        if (processedMessageRepository.existsById(messageId)) {
            log.warn("Message {} already processed on queue {}", messageId, queue);
            return true;
        }
        processedMessageRepository.save(new ProcessedMessage(messageId, queue, LocalDateTime.now()));
        return false;
    }

    @Transactional
    @RabbitListener(queues = RabbitMQConstants.QUEUE_ADMIN_ORDER_PLACED, ackMode = "MANUAL")
    public void handleOrderPlaced(OrderPlacedMessage payload, Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        try {
            if (isAlreadyProcessed(payload.getMessageId(), RabbitMQConstants.QUEUE_ADMIN_ORDER_PLACED)) {
                channel.basicAck(tag, false);
                return;
            }
            log.info("Received Order Placed Event in Admin: {}", payload);
            AdminMetrics metrics = getMetrics();
            Double amt = payload.getTotalAmount().doubleValue();

            metrics.setTargetTotalOrders(metrics.getTargetTotalOrders() + 1);
            metrics.setTargetTotalRevenue(metrics.getTargetTotalRevenue() + amt);
            metricsRepository.save(metrics);

            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("Error processing Order Placed: ", e);
            channel.basicNack(tag, false, false); // Send to DLX
        }
    }

    @Transactional
    @RabbitListener(queues = RabbitMQConstants.QUEUE_ADMIN_USER_REGISTERED, ackMode = "MANUAL")
    public void handleUserRegistered(UserRegisteredMessage payload, Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        try {
            if (isAlreadyProcessed(payload.getMessageId(), RabbitMQConstants.QUEUE_ADMIN_USER_REGISTERED)) {
                channel.basicAck(tag, false);
                return;
            }
            log.info("Received User Registered Event in Admin: {}", payload);
            AdminMetrics metrics = getMetrics();
            metrics.setTargetTotalUsers(metrics.getTargetTotalUsers() + 1);
            metricsRepository.save(metrics);

            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("Error processing User Registered: ", e);
            channel.basicNack(tag, false, false);
        }
    }

    @Transactional
    @RabbitListener(queues = RabbitMQConstants.QUEUE_ADMIN_STOCK_LOW, ackMode = "MANUAL")
    public void handleStockAlert(StockLowAlertMessage payload, Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        try {
            if (isAlreadyProcessed(payload.getMessageId(), RabbitMQConstants.QUEUE_ADMIN_STOCK_LOW)) {
                channel.basicAck(tag, false);
                return;
            }
            log.info("Received Low Stock Alert in Admin: {}", payload);

            // Persist full alert details (upsert-style: resolve old, create new)
            if (!lowStockAlertRepository.existsByProductIdAndResolvedFalse(payload.getProductId())) {
                LowStockAlert alert = LowStockAlert.builder()
                        .productId(payload.getProductId())
                        .productName(payload.getProductName())
                        .currentStock(payload.getCurrentStock())
                        .threshold(payload.getThreshold())
                        .detectedAt(payload.getDetectedAt() != null ? payload.getDetectedAt() : LocalDateTime.now())
                        .resolved(false)
                        .build();
                lowStockAlertRepository.save(alert);

                AdminMetrics metrics = getMetrics();
                metrics.setLowStockAlertsCount(metrics.getLowStockAlertsCount() + 1);
                metricsRepository.save(metrics);
            }

            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("Error processing Stock Alert: ", e);
            channel.basicNack(tag, false, false);
        }
    }

    @Transactional
    @RabbitListener(queues = RabbitMQConstants.QUEUE_ADMIN_STOCK_RESTOCKED, ackMode = "MANUAL")
    public void handleStockRestocked(com.shopsphere.common.message.StockRestockedMessage payload, Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long tag) throws IOException {
        try {
            if (isAlreadyProcessed(payload.getMessageId(), RabbitMQConstants.QUEUE_ADMIN_STOCK_RESTOCKED)) {
                channel.basicAck(tag, false);
                return;
            }
            log.info("Received Stock Restocked Event in Admin: {}", payload);

            List<LowStockAlert> alerts = lowStockAlertRepository
                    .findByProductIdAndResolvedFalse(payload.getProductId());
            if (!alerts.isEmpty()) {
                alerts.forEach(alert -> alert.setResolved(true));
                lowStockAlertRepository.saveAll(alerts);

                AdminMetrics metrics = getMetrics();
                int resolvedCount = alerts.size();
                metrics.setLowStockAlertsCount(Math.max(0, metrics.getLowStockAlertsCount() - resolvedCount));
                metricsRepository.save(metrics);
            }

            channel.basicAck(tag, false);
        } catch (Exception e) {
            log.error("Error processing Stock Restocked: ", e);
            channel.basicNack(tag, false, false);
        }
    }
}
