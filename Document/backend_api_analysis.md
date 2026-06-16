# ShopSphere Backend API & Frontend Requirements Document

This document captures all the backend endpoints, data models, and frontend architecture requirements needed to build the ShopSphere e-commerce frontend without having to re-analyze the project.

## 1. Frontend Architecture & Rules
*   **Tech Stack:** React (Functional Components, Hooks), React Router, Redux Toolkit, Basic CSS.
*   **Design Goal:** Clean, minimal, beginner-friendly. **No complex styling libraries or animations.**
*   **Folder Structure:**
    *   `components/`: Reusable UI elements (Buttons, Cards, Inputs)
    *   `pages/`: Route-level components (Home, ProductList, ProductDetails, Cart, Checkout, Profile, Orders)
    *   `layouts/`: Shared wrappers (Navbar, Footer, ProtectedRoute)
    *   `store/`: Redux Toolkit setup (slices for Cart, Auth, Product, Orders)
    *   `hooks/`: Custom hooks if needed (e.g., `useAuth`, `useCart`).
*   **Behavior:** Fetch products, handle auth, manage cart/checkout state via Redux thunks, and properly handle loading/error states. Use `axios` or `fetch` for API calls.

## 2. API Gateway Configuration
*   **Base URL:** `http://localhost:8080`
*   **Response Format:** Most endpoints return a wrapped `ApiResponse<T>`:
    ```typescript
    interface ApiResponse<T> {
      success: boolean;
      message: string;
      data: T;
      timestamp: string;
    }
    ```
*   **Authentication:** Requires JWT Bearer tokens in the `Authorization: Bearer <token>` header for protected routes.
*   **Pagination:** List endpoints return a `PagedResponse<T>` containing `content`, `pageNumber`, `pageSize`, `totalElements`, `totalPages`, and `isLast`.

## 3. Auth Service Endpoints (`/auth`)
*   `POST /auth/signup/request`: Submits signup, sends OTP. Body: `{ name, email, password, role }`
*   `POST /auth/signup/verify`: Verifies OTP. Body: `{ email, otp }`. Returns `UserDTO`.
*   `POST /auth/login`: Authenticates. Body: `{ email, password }`. Returns `AuthResponse` (`accessToken`, `refreshToken`, `role`).
*   `POST /auth/refresh`: Refresh access token. Body: `{ token }`. Returns `AuthResponse`.
*   `GET /auth/me`: Retrieves current profile. Requires Auth header. Returns `UserDTO`.
*   `POST /auth/logout`: Invalidates session.
*   `POST /auth/changepassword`: Change password while logged in. Body: `{ oldPassword, newPassword }`
*   `POST /auth/forgotpassword/request`: Request password reset OTP. Body: `{ email }`
*   `POST /auth/forgotpassword/verify`: Verify OTP and set a new password. Body: `{ email, newPassword }`, Query Param: `otp`

## 4. Catalog Service Endpoints (`/catalog`)
*   `GET /catalog/products`: Paginated products. Params: `page=0`, `size=12`, `sort=id,asc`. Returns `PagedResponse<ProductDTO>`.
*   `GET /catalog/products/{id}`: Product details. Returns `ProductDTO`.
*   `GET /catalog/featured`: Featured products. Returns `List<ProductDTO>`.
*   `GET /catalog/categories`: All categories. Returns `List<CategoryDTO>`.
*   `GET /catalog/categories/search`: Search categories. Params: `q`. Returns `List<CategoryDTO>`.
*   `GET /catalog/products/search`: Search products. Params: `q`, `page`, `size`. Returns `PagedResponse<ProductDTO>`.
*   `GET /catalog/categories/{id}/products`: Products by category. Returns `List<ProductDTO>`.
*   `POST /catalog/products/{id}/reviews`: Add a review. Body: `{ rating, comment }`. Returns `ReviewDTO`. Requires Auth.
*   `GET /catalog/products/{id}/reviews`: Get product reviews. Returns `List<ReviewDTO>`.
*   `GET /catalog/wishlist`: Get user's wishlist. Returns `List<WishlistDTO>`. Requires Auth.
*   `POST /catalog/wishlist`: Add to wishlist. Body: `{ productId }`. Returns `WishlistDTO`. Requires Auth.
*   `DELETE /catalog/wishlist/{id}`: Remove from wishlist. Requires Auth.

*(Admin Catalog Endpoints exist at `/catalog/admin/**` for managing products/categories/stock).*

## 5. Order Service Endpoints (`/orders`)
*(Mapped via Gateway as `/order/**` and `/orders/**`)*
**Crucial Note:** Secure endpoints require `Authorization` header.

### Cart
*   `GET /orders/cart`: Gets user's cart. Returns `CartDTO`.
*   `POST /orders/cart`: Adds/updates item. Body: `CartItemRequest` (`{ productId, quantity }`). Returns `CartDTO`.
*   `DELETE /orders/cart/{itemId}`: Removes item. **Requires `CartItemDTO.id`**, not `productId`.

### Checkout Flow
1.  `POST /orders/checkout/start` → Returns `OrderDTO`
2.  `POST /orders/checkout/{orderId}/address` → Body: `AddressRequest` (fields: fullName, streetAddress, city, state, zipCode, country, isDefault), Returns `OrderDTO`
3.  `POST /orders/checkout/{orderId}/delivery` → Body: `DeliveryRequest` (fields: deliveryMethod), Returns `OrderDTO`
4.  `POST /orders/checkout/{orderId}/payment` → Body: `PaymentRequest` (fields: paymentMode), Returns `PaymentDTO`
5.  `POST /orders/checkout/{orderId}/place` → Returns final `OrderDTO`

### Order Management
*   `GET /orders/{orderId}`: Get order details. Returns `OrderDTO`.
*   `GET /orders/search`: Get user's orders. Returns list/page of `OrderDTO`.
*   `GET /orders/{orderId}/payment-status`: Get payment status. Returns `PaymentDTO` or status string.
*   `POST /orders/{orderId}/cancel`: Cancel an order.

*(Admin Order Endpoints exist at `/orders/admin/**` for viewing all orders and updating statuses).*

## 6. Core Data Models (DTOs)

```typescript
// --- Catalog ---
interface CategoryDTO {
  id: number;
  name: string;
  description: string;
  imageUrl: string;
  isActive: boolean;
  createdAt: string;
}

interface ProductDTO {
  id: number;
  name: string;
  description: string;
  price: number;
  originalPrice: number;
  stockQuantity: number;
  imageUrl: string;
  categoryId: number;
  categoryName: string;
  isFeatured: boolean;
  isActive: boolean;
}

interface ReviewDTO {
  id: number;
  productId: number;
  userId: number;
  rating: number;
  comment: string;
  createdAt: string;
}

interface WishlistDTO {
  id: number;
  userId: number;
  productId: number;
  product: ProductDTO;
  addedAt: string;
}

// --- Auth ---
interface UserDTO {
  id: number;
  name: string;
  email: string;
  phone: string;
  gender: string;
  role: 'USER' | 'ADMIN';
  isActive: boolean;
  address: string;
}

// --- Cart & Orders ---
interface CartDTO {
  id: number;
  userId: number;
  items: CartItemDTO[];
  totalAmount: number;
}

interface CartItemDTO {
  id: number; // Used for DELETE requests
  productId: number;
  productName: string;
  imageUrl: string;
  unitPrice: number;
  quantity: number;
}

interface OrderItemDTO {
  id: number;
  productId: number;
  productName: string;
  imageUrl: string;
  unitPrice: number;
  quantity: number;
}

interface OrderDTO {
  id: number;
  userId: number;
  status: string; // PENDING, PLACED, SHIPPED, DELIVERED, CANCELLED
  totalAmount: number;
  shippingAddress: string;
  deliveryMethod: string;
  paymentMode: string;
  paymentStatus: string;
  items: OrderItemDTO[];
}

interface PaymentDTO {
  id: number;
  orderId: number;
  paymentMode: string;
  paymentStatus: string; // PENDING, COMPLETED, FAILED
  transactionId: string;
  amount: number;
  createdAt: string;
}
```
