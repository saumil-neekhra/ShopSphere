package com.shopsphere.common.constants;

/**
 * Centralized constants for RabbitMQ exchanges, routing keys, and queue names.
 */
public class RabbitMQConstants {

    // Exchanges
    public static final String AUTH_EXCHANGE = "shopsphere.auth";
    public static final String ORDER_EXCHANGE = "shopsphere.order";
    public static final String CATALOG_EXCHANGE = "shopsphere.catalog";
    public static final String DLX_EXCHANGE = "shopsphere.dlx";

    // Routing Keys - Auth
    public static final String ROUTING_USER_REGISTERED = "user.registered";
    public static final String ROUTING_FORGOT_PASSWORD = "forgot.password";
    public static final String ROUTING_SIGNUP_OTP = "signup.otp";

    // Routing Keys - Order
    public static final String ROUTING_ORDER_PLACED = "order.placed";
    public static final String ROUTING_ORDER_CANCELLED = "order.cancelled";

    // Routing Keys - Catalog/Stock
    public static final String ROUTING_STOCK_LOW = "stock.low-alert";
    public static final String ROUTING_STOCK_RESTOCKED = "stock.restocked";

    // Queues - Notification Service
    public static final String QUEUE_NOTIFICATION_USER_REGISTERED = "user.registered.notification";
    public static final String QUEUE_NOTIFICATION_FORGOT_PASSWORD = "forgot.password.notification";
    public static final String QUEUE_NOTIFICATION_SIGNUP_OTP = "signup.otp.notification";
    public static final String QUEUE_NOTIFICATION_ORDER_PLACED = "order.placed.notification";
    public static final String QUEUE_NOTIFICATION_ORDER_CANCELLED = "order.cancelled.notification";

    // Queues - Admin Service
    public static final String QUEUE_ADMIN_USER_REGISTERED = "user.registered.q";
    public static final String QUEUE_ADMIN_ORDER_PLACED = "order.placed.admin";
    public static final String QUEUE_ADMIN_STOCK_LOW = "stock.low-alert.q";
    public static final String QUEUE_ADMIN_STOCK_RESTOCKED = "stock.restocked.q";

}
