# ShopSphere Entity-Relationship (ER) Diagram

ShopSphere uses a **Database-per-Service** architecture, meaning each microservice manages its own isolated database schema. Below is a comprehensive ER diagram that illustrates the core entities and how they logically relate across the different service domains.

```mermaid
erDiagram
    %% ==========================================
    %% AUTHENTICATION & USER DOMAIN (auth_db)
    %% ==========================================
    USER {
        bigint id PK
        string name
        string email UK
        string password_hash
        string phone
        string gender
        string role "USER, ADMIN"
        boolean is_active
        text address
        datetime created_at
    }

    %% ==========================================
    %% CATALOG & INVENTORY DOMAIN (catalog_db)
    %% ==========================================
    CATEGORY {
        bigint id PK
        string name
        string description
        string image_url
        boolean is_active
        datetime created_at
    }

    PRODUCT {
        bigint id PK
        bigint category_id FK
        string name
        text description
        decimal price
        decimal original_price
        int stock_quantity
        string image_url
        boolean is_featured
        boolean is_active
    }

    REVIEW {
        bigint id PK
        bigint product_id FK
        bigint user_id "Logical FK"
        int rating "1-5"
        text comment
        datetime created_at
    }

    WISHLIST {
        bigint id PK
        bigint user_id "Logical FK"
        bigint product_id FK
        datetime added_at
    }

    %% ==========================================
    %% ORDER & CHECKOUT DOMAIN (order_db)
    %% ==========================================
    CART {
        bigint id PK
        bigint user_id "Logical FK"
        decimal total_amount
    }

    CART_ITEM {
        bigint id PK
        bigint cart_id FK
        bigint product_id "Logical FK"
        int quantity
        decimal unit_price
    }

    ORDER {
        bigint id PK
        bigint user_id "Logical FK"
        string status "PENDING, PLACED, SHIPPED, CANCELLED"
        decimal total_amount
        text shipping_address
        string delivery_method
        string payment_mode
        string payment_status
        datetime created_at
    }

    ORDER_ITEM {
        bigint id PK
        bigint order_id FK
        bigint product_id "Logical FK"
        int quantity
        decimal unit_price
    }

    PAYMENT {
        bigint id PK
        bigint order_id FK
        string transaction_id
        string payment_mode
        string payment_status "PENDING, COMPLETED, FAILED"
        decimal amount
        datetime created_at
    }

    %% ==========================================
    %% ADMIN & SYSTEM DOMAIN (admin_db)
    %% ==========================================
    ADMIN_METRICS {
        bigint id PK
        int total_users
        int total_orders
        decimal total_revenue
        int active_low_stock_alerts
    }

    PROCESSED_MESSAGE {
        string message_id PK "RabbitMQ Message ID"
        string event_type
        datetime processed_at
    }

    %% ==========================================
    %% RELATIONSHIPS (Physical and Logical)
    %% ==========================================
    
    %% Catalog Relationships (Physical FKs)
    CATEGORY ||--o{ PRODUCT : "contains"
    PRODUCT ||--o{ REVIEW : "receives"
    PRODUCT ||--o{ WISHLIST : "is added to"

    %% Order Relationships (Physical FKs)
    CART ||--o{ CART_ITEM : "contains"
    ORDER ||--o{ ORDER_ITEM : "contains"
    ORDER ||--|| PAYMENT : "processed via"

    %% Cross-Domain / Logical Relationships
    %% These are NOT physical foreign keys in the DB, but logical references via IDs
    USER ||--o{ REVIEW : "writes (Logical)"
    USER ||--o{ WISHLIST : "maintains (Logical)"
    USER ||--o{ CART : "owns (Logical)"
    USER ||--o{ ORDER : "places (Logical)"
    PRODUCT ||--o{ CART_ITEM : "added as (Logical)"
    PRODUCT ||--o{ ORDER_ITEM : "purchased as (Logical)"
```

### Architectural Notes on the ER Diagram:
1. **Physical Foreign Keys (`FK`)**: Solid relationships exist within the *same* database schema. For instance, `PRODUCT` has a strict relational foreign key to `CATEGORY` inside `catalog_db`.
2. **Logical Foreign Keys**: Dotted/Logical relationships exist *across* microservice boundaries. For instance, `ORDER` inside `order_db` references a `user_id`, but it does not have a strict physical foreign key constraint to the `USER` table inside `auth_db`. Instead, the system relies on the API Gateway and Auth Service's JWT token to guarantee the ID's validity.
