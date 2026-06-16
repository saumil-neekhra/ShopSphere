package com.shopsphere.notification.listener;

import com.shopsphere.common.constants.RabbitMQConstants;
import com.shopsphere.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import com.shopsphere.common.message.OrderCancelledMessage;
import com.shopsphere.common.message.OrderPlacedMessage;
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderEventListener {

    private final EmailService emailService;

    @RabbitListener(queues = RabbitMQConstants.QUEUE_NOTIFICATION_ORDER_PLACED)
    public void handleOrderPlaced(OrderPlacedMessage payload) {
        log.info("Received Order Placed event: {}", payload);
        String email = payload.getUserEmail();
        
        if (email == null) {
            log.error("Could not find email in order payload: {}", payload);
            return;
        }

        String orderId = String.valueOf(payload.getOrderId());
        String totalAmount = payload.getTotalAmount() != null ? payload.getTotalAmount().toString() : "0.0";
        
        log.info("Sending Order Confirmation Email to: {}", email);
        String subject = "ShopSphere Order Confirmation - #" + orderId;
        String body = "Thank you for your order!\n\n" +
                      "Your order #" + orderId + " has been successfully placed.\n" +
                      "Total Amount: $" + totalAmount + "\n\n" +
                      "We will notify you when your order ships.";
                      
        emailService.sendEmail(email, subject, body);
    }

    @RabbitListener(queues = RabbitMQConstants.QUEUE_NOTIFICATION_ORDER_CANCELLED)
    public void handleOrderCancelled(OrderCancelledMessage payload) {
        log.info("Received Order Cancelled event: {}", payload);
        // The order-service maps the user's email into the 'cancelledBy' field
        String email = payload.getCancelledBy();
        
        if (email == null) {
            log.error("Could not find email in order cancellation payload: {}", payload);
            return;
        }

        String orderId = String.valueOf(payload.getOrderId());
        String reason = payload.getReason() != null ? payload.getReason() : "No reason provided";
        
        log.info("Sending Order Cancellation Email to: {}", email);
        String subject = "ShopSphere Order Cancellation - #" + orderId;
        String body = "Your order has been cancelled.\n\n" +
                      "Order #" + orderId + " was successfully cancelled.\n" +
                      "Reason: " + reason + "\n\n" +
                      "If you have already paid, a refund will be processed shortly.";
                      
        emailService.sendEmail(email, subject, body);
    }
}
