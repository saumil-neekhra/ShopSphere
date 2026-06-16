# Frontend API Analysis & Implementation Plan

This document outlines the frontend structure, state management, and implementation details for the ShopSphere React application.

## 1. Project Setup
- **Framework:** React + Vite
- **Routing:** React Router DOM
- **State Management:** Redux Toolkit (`@reduxjs/toolkit`, `react-redux`)
- **API Client:** Axios
- **Styling:** Vanilla CSS (minimal and clean)

## 2. Folder Structure
- `src/components/`: Reusable, dumb components (Input, Button, Card, Navbar).
- `src/pages/`: Smart, route-level components (Login, Signup, ForgotPassword, Home, AdminDashboard).
- `src/store/`: Redux setup (`store.js`) and slices (e.g., `authSlice.js`).
- `src/services/`: API calls organized by domain (`api.js` or `auth.service.js`).
- `src/layouts/`: Layout wrappers.

## 3. State Management (Redux)
### Auth Slice (`authSlice.js`)
- **State:** `{ user: null, token: null, role: null, isAuthenticated: false, status: 'idle', error: null }`
- **Actions:**
  - `loginUser(email, password)`: Dispatches API call, stores token in `localStorage`, updates state.
  - `logout()`: Clears `localStorage` and resets state.
  - `signupRequest(name, email, password)`
  - `signupVerify(email, otp)`

## 4. Phase 1 Implementation (Authentication)
### Pages:
- **Login (`/login`)**: Email & Password fields. On success, redirects to `/` or `/admin` based on role.
- **Signup (`/signup`)**: Name, Email, Password. After submitting, shows OTP input field. Verifies via `/auth/signup/verify`. Redirects to Login.
- **Forgot Password (`/forgot-password`)**: Email field. After request, shows OTP & New Password fields. Verifies via `/auth/forgotpassword/verify`. Redirects to Login.

### Core UI Principles:
- Centered container/card for forms.
- Clean typography and spacing.
- Single primary button per form.
- Easy navigation between Auth pages.

## 5. API Configuration
- Base URL: `http://localhost:8080`
- Axios instance intercepts requests to attach the `Authorization: Bearer <token>` header if a token is present in `localStorage`.
- Handled via `src/services/api.js`.

## 6. Phase 2 Implementation (Home & Catalog)
### Components:
- **Navbar (`Navbar.jsx`)**:
  - Sticky top navigation.
  - Left: Logo navigating to `/`.
  - Center: Search bar that pushes to `/search?q=query`.
  - Right: Conditional links (Cart, Orders, Profile, Logout vs. Login, Sign Up) based on Redux `isAuthenticated`.
- **Product Card (`ProductCard.jsx`)**:
  - Displays product image, name (truncated to 2 lines), and price.
  - Add to Cart button checks authentication before calling `POST /orders/cart`.
  - Disables button and changes text if `stockQuantity <= 0`.
  - Clicking card navigates to `/product/:id`.

### Pages:
- **Home (`/`)**:
  - Main landing page with e-commerce layout.
  - Fetches all categories via `GET /catalog/categories`.
  - Concurrently fetches top 8 products per category via `GET /catalog/categories/{id}/products`.
  - Renders categories vertically, with a horizontal scrollable row of `ProductCard`s for each.
- **Search Results (`/search`)**:
  - Two-column layout: left filter sidebar, right horizontal product cards.
  - Backend integration: Fetches via `GET /catalog/products/search?q={query}&page={page}&sort={sort}`.
  - Features backend pagination and sorting.
  - Features frontend-side filtering for Category selection and Max Price threshold.
- **Product Details (`/product/:id`)**:
  - Fetches single product via `GET /catalog/products/{id}`.
  - Two-column layout: Large image left, product details right.
  - Includes a quantity selector constrained between `1` and `stockQuantity`.
  - Add to Cart calls `POST /orders/cart` with both `productId` and `quantity`.
- **Cart Page (`/cart`)**:
  - Two column layout: Cart Items list and Order Summary.
  - Shows top bar with User Address (selected from User Profile).
  - Calls `GET /orders/cart` to load cart list.
  - Updates quantity via `POST /orders/cart` (sends `quantity: 1` or `-1`).
  - Removes items via `DELETE /orders/cart/{itemId}`.
  - Buy Now calls `POST /orders/checkout/start` and routes to `/checkout`.
- **Profile Page (`/profile`)**:
  - Two sections: Profile Information and Change Password.
  - Fetches `GET /auth/me` to display user details.
  - Form edits are mocked for standard attributes (phone, gender) as backend does not explicitly provide a PUT endpoint for user profile data, but the local state updates.
  - Change Password triggers `POST /auth/changepassword` using old and new password, successfully updating credentials and logging out the user if successful.
- **Orders Page (`/orders`)**:
  - Displays user's order history using `GET /orders/search`.
  - Supports backend status filtering (`?status=`) and frontend-based Date and Sort (Latest/Oldest) filtering.
  - Active orders (`PLACED`, `SHIPPED`) present a "Cancel Order" button that posts to `POST /orders/{orderId}/cancel`.
  - Orders are mapped as individual cards, and their respective `items` are rendered as rows.
- **Checkout Page (`/checkout`)**:
  - Requires `order` object passed through React Router state from `/cart` after calling `POST /orders/checkout/start`.
  - Features a multi-section form layout for Address, Delivery Method, and Payment Method.
  - Final "Place Order" button sequentially calls:
    1. `POST /checkout/{orderId}/address` (with `{ address: string }`)
    2. `POST /checkout/{orderId}/delivery` (with `{ deliveryMethod: string }`)
    3. `POST /checkout/{orderId}/payment` (with `{ mode: string }` from `PaymentMode` enum)
    4. `POST /checkout/{orderId}/place`
  - On success, redirects to the Orders page.
- **Admin Dashboard (`/admin`)**:
  - Displays top-level metrics fetched from `GET /admin/dashboard/metrics`.
  - Simple minimal UI grid grouping multiple admin actions on a single page:
    - **Create Category**: `POST /catalog/admin/categories`
    - **Add Product**: `POST /catalog/admin/products`
    - **Create Admin**: `POST /auth/admin/create`
    - **Update Order Status**: `PATCH /orders/admin/orders/{orderId}/status?status={status}`
    - **Increase Inventory**: `PUT /catalog/admin/products/{id}/increase-stock?amount={amount}`
