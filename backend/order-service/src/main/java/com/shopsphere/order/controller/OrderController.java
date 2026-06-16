package com.shopsphere.order.controller;

import com.shopsphere.common.dto.ApiResponse;
import com.shopsphere.order.dto.*;
import com.shopsphere.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.shopsphere.common.constants.AppConstants.HEADER_USER_ID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Order Controller", description = "Endpoints for managing carts, checkout, and orders")
public class OrderController {

    private final OrderService orderService;

    // --- CART ---

    @GetMapping("/cart")
    @Operation(summary = "Get user cart", description = "Retrieve the current shopping cart for the authenticated user")
    public ResponseEntity<ApiResponse<CartDTO>> getCart(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID) Long userId) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getCart(userId), "Cart fetched"));
    }

    @PostMapping("/cart")
    @Operation(summary = "Add item to cart", description = "Add a product to the user's shopping cart")
    public ResponseEntity<ApiResponse<CartDTO>> addToCart(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID) Long userId,
            @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(ApiResponse.success(orderService.addToCart(userId, request), "Added to cart"));
    }

    @DeleteMapping("/cart/{itemId}")
    @Operation(summary = "Remove item from cart", description = "Remove a specific item from the user's shopping cart")
    public ResponseEntity<ApiResponse<Void>> removeFromCart(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID) Long userId,
            @Parameter(description = "Cart Item ID to remove", example = "101")
            @PathVariable(name = "itemId") Long itemId) {
        orderService.removeFromCart(userId, itemId);
        return ResponseEntity.ok(ApiResponse.success(null, "Removed from cart"));
    }

    // --- CHECKOUT ---

    @PostMapping("/checkout/start")
    @Operation(summary = "Start checkout", description = "Initialize the checkout process for the current cart")
    public ResponseEntity<ApiResponse<OrderDTO>> checkoutStart(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID) Long userId) {
        return ResponseEntity.ok(ApiResponse.success(orderService.checkoutStart(userId), "Checkout started"));
    }

    @PostMapping("/checkout/{orderId}/address")
    @Operation(summary = "Set checkout address", description = "Provide the shipping address for the order")
    public ResponseEntity<ApiResponse<OrderDTO>> checkoutAddress(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID) Long userId,
            @Parameter(description = "Order ID", example = "5001")
            @PathVariable(name = "orderId") Long orderId,
            @RequestBody AddressRequest request) {
        return ResponseEntity.ok(ApiResponse.success(orderService.checkoutAddress(userId, orderId, request), "Address updated"));
    }

    @PostMapping("/checkout/{orderId}/delivery")
    @Operation(summary = "Set delivery method", description = "Select the delivery method for the order")
    public ResponseEntity<ApiResponse<OrderDTO>> checkoutDelivery(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID) Long userId,
            @Parameter(description = "Order ID", example = "5001")
            @PathVariable(name = "orderId") Long orderId,
            @RequestBody DeliveryRequest request) {
        return ResponseEntity.ok(ApiResponse.success(orderService.checkoutDelivery(userId, orderId, request), "Delivery method updated"));
    }

    @PostMapping("/checkout/{orderId}/payment")
    @Operation(summary = "Process payment", description = "Initialize payment for the order")
    public ResponseEntity<ApiResponse<PaymentDTO>> checkoutPayment(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID) Long userId,
            @Parameter(description = "Order ID", example = "5001")
            @PathVariable(name = "orderId") Long orderId,
            @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(ApiResponse.success(orderService.checkoutPayment(userId, orderId, request), "Payment initialized"));
    }

    @PostMapping("/checkout/{orderId}/place")
    @Operation(summary = "Place order", description = "Finalize and place the order")
    public ResponseEntity<ApiResponse<OrderDTO>> placeOrder(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID) Long userId,
            @Parameter(description = "Order ID", example = "5001")
            @PathVariable(name = "orderId") Long orderId,
            java.security.Principal principal) {
        String userEmail = principal != null ? principal.getName() : "unknown@example.com";
        return ResponseEntity.ok(ApiResponse.success(orderService.placeOrder(userId, orderId, userEmail), "Order placed successfully"));
    }

    @PostMapping("/checkout/{orderId}/verify")
    @Operation(summary = "Verify Razorpay payment", description = "Verify the Razorpay payment signature and place the order")
    public ResponseEntity<ApiResponse<OrderDTO>> verifyPayment(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID) Long userId,
            @Parameter(description = "Order ID", example = "5001")
            @PathVariable(name = "orderId") Long orderId,
            @RequestBody PaymentVerificationRequest request,
            java.security.Principal principal) {
        String userEmail = principal != null ? principal.getName() : "unknown@example.com";
        return ResponseEntity.ok(ApiResponse.success(orderService.verifyPayment(userId, orderId, request, userEmail), "Payment verified and order placed"));
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "Cancel order", description = "Cancel an order and return stock")
    public ResponseEntity<ApiResponse<OrderDTO>> cancelOrder(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID) Long userId,
            @Parameter(description = "Order ID", example = "5001")
            @PathVariable(name = "orderId") Long orderId,
            java.security.Principal principal) {
        String userEmail = principal != null ? principal.getName() : "unknown@example.com";
        return ResponseEntity.ok(ApiResponse.success(orderService.cancelOrder(userId, orderId, userEmail), "Order cancelled successfully"));
    }

    // --- SEARCH & ADMIN ---

    @GetMapping("/search")
    @Operation(summary = "Search user orders", description = "Search for orders belonging to the authenticated user")
    public ResponseEntity<ApiResponse<List<OrderDTO>>> searchOrders(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID, required = false) Long userId,
            @Parameter(description = "Order status filter", example = "PLACED")
            @RequestParam(name = "status", required = false) com.shopsphere.common.enums.OrderStatus status) {
        return ResponseEntity.ok(ApiResponse.success(orderService.searchOrders(userId, status), "Orders fetched"));
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get order details", description = "Retrieve complete details for a specific order")
    public ResponseEntity<ApiResponse<OrderDTO>> getOrderDetails(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID) Long userId,
            @Parameter(description = "Order ID", example = "5001")
            @PathVariable(name = "orderId") Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrderDetails(userId, orderId), "Order details fetched"));
    }

    @GetMapping("/{orderId}/payment-status")
    @Operation(summary = "Get payment status", description = "Retrieve payment status for a specific order")
    public ResponseEntity<ApiResponse<PaymentDTO>> getPaymentStatus(
            @Parameter(description = "Authenticated User ID", example = "1")
            @RequestHeader(name = HEADER_USER_ID) Long userId,
            @Parameter(description = "Order ID", example = "5001")
            @PathVariable(name = "orderId") Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getPaymentStatus(userId, orderId), "Payment status fetched"));
    }

    @GetMapping("/admin/orders")
    @Operation(summary = "Admin search all orders", description = "Search all orders across the system (Admin only)")
    public ResponseEntity<ApiResponse<List<OrderDTO>>> getAdminOrders(
            @Parameter(description = "Filter by User ID", example = "1")
            @RequestParam(name = "userId", required = false) Long userId,
            @Parameter(description = "Filter by Status", example = "DELIVERED")
            @RequestParam(name = "status", required = false) com.shopsphere.common.enums.OrderStatus status) {
        return ResponseEntity.ok(ApiResponse.success(orderService.searchOrders(userId, status), "All orders fetched for admin"));
    }

    @PatchMapping("/admin/orders/{orderId}/status")
    @Operation(summary = "Update order status", description = "Manually update the status of an order (Admin only)")
    public ResponseEntity<ApiResponse<OrderDTO>> updateOrderStatus(
            @Parameter(description = "Order ID", example = "5001")
            @PathVariable(name = "orderId") Long orderId,
            @Parameter(description = "New Status", example = "SHIPPED")
            @RequestParam(name = "status") com.shopsphere.common.enums.OrderStatus status) {
        return ResponseEntity.ok(ApiResponse.success(orderService.updateOrderStatus(orderId, status), "Order status updated"));
    }

    @GetMapping("/admin/carts/search")
    @Operation(summary = "Admin search cart", description = "Search for a specific user's cart (Admin only)")
    public ResponseEntity<ApiResponse<CartDTO>> searchCart(
            @Parameter(description = "User ID", example = "1")
            @RequestParam(name = "userId") Long userId) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getCart(userId), "Cart fetched for user"));
    }
    @GetMapping("/admin/summary")
    @Operation(summary = "Get order summary metrics", description = "Retrieve total orders and total revenue (Admin only)")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getOrderSummary() {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrderSummary(), "Order summary fetched"));
    }
}
