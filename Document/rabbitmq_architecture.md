# ShopSphere RabbitMQ Architecture Guide

This document outlines the entire asynchronous messaging architecture for the ShopSphere microservices system. We use RabbitMQ to decouple services, ensure fault tolerance, and perform background processing (like sending emails and tracking metrics).

---

## 1. Authentication Exchange (`shopsphere.auth`)
**Type**: `DirectExchange`  
**Purpose**: Handles all messaging related to user identity, registration, and security.

### Event: User Signup OTP
- **Producer**: `auth-service` (when a user signs up).
- **Routing Key**: `signup.otp`
- **Queue**: `signup.otp.notification`
- **Consumer**: `notification-service`
- **Action**: Generates and sends an email to the user containing the 6-digit OTP required to activate their account.

### Event: Forgot Password
- **Producer**: `auth-service` (when a user requests a password reset).
- **Routing Key**: `forgot.password`
- **Queue**: `forgot.password.notification`
- **Consumer**: `notification-service`
- **Action**: Generates and sends an email to the user containing the OTP required to verify their password reset request.

### Event: User Registered Successfully
- **Producer**: `auth-service` (when a user successfully verifies their OTP).
- **Routing Key**: `user.registered`
- **Queue 1**: `user.registered.notification`
  - **Consumer**: `notification-service`
  - **Action**: Sends a welcome email to the newly registered user.
- **Queue 2**: `user.registered.q`
  - **Consumer**: `admin-service`
  - **Action**: Tracks system metrics, logging that a new user has joined the platform.

---

## 2. Order Exchange (`shopsphere.order`)
**Type**: `TopicExchange`  
**Purpose**: Manages the lifecycle of customer orders.

### Event: Order Placed
- **Producer**: `order-service` (when an order is successfully paid and finalized).
- **Routing Key**: `order.placed`
- **Queue 1**: `order.placed.notification`
  - **Consumer**: `notification-service`
  - **Action**: Sends an order confirmation email to the user, detailing the items purchased and the total amount paid.
- **Queue 2**: `order.placed.admin`
  - **Consumer**: `admin-service`
  - **Action**: Tracks sales metrics, logging the revenue and order volume for the admin dashboard.

### Event: Order Cancelled
- **Producer**: `order-service` (when a user or admin cancels an existing order).
- **Routing Key**: `order.cancelled`
- **Queue**: `order.cancelled.notification`
- **Consumer**: `notification-service`
- **Action**: Sends a cancellation confirmation email to the user, including the reason for cancellation and notifying them of an impending refund.

---

## 3. Catalog Exchange (`shopsphere.catalog`)
**Type**: `DirectExchange`  
**Purpose**: Manages inventory and product-related alerts.

### Event: Low Stock Alert
- **Producer**: `catalog-service` (when an item's stock drops below the `LOW_STOCK_THRESHOLD` during a purchase).
- **Routing Key**: `stock.low-alert`
- **Queue**: `stock.low-alert.q`
- **Consumer**: `admin-service`
- **Action**: Logs a critical alert for administrators indicating that a specific product needs to be restocked soon.

---

## 4. Dead Letter Exchange (`shopsphere.dlx` / `RABBITMQ_DLX`)
**Type**: `DirectExchange`  
**Purpose**: Provides a safety net for failed messages.

- **Routing Key**: `#` (Catch-all)
- **Queue**: `shopsphere.dlq`
- **Consumer**: None (Manual Intervention)
- **Action**: If any of the microservices fail to process a message (for example, if the `notification-service` throws an exception because an email server is down), the message is rejected and routed to the `shopsphere.dlq`. Administrators can inspect this queue to debug failures and manually requeue the messages once the issue is resolved.
