# ShopSphere Architecture Diagrams

These diagrams provide a clear visual understanding of how the ShopSphere microservices interact with each other, how they are deployed, and how synchronous and asynchronous communication flows through the system.

## 1. Overall System Architecture
This diagram illustrates the high-level infrastructure of the project, showing how the frontend interacts with the backend via the API Gateway, the databases each service uses, and the observability stack.

```mermaid
graph TD
    Client["Web Browser / React Frontend"] -->|HTTP Requests| Gateway["API Gateway"]
    
    subgraph Infrastructure["Infrastructure"]
        Eureka["Eureka Server"]
        Config["Config Server (Git)"]
        Zipkin["Zipkin"]
        LokiStack["Loki / Promtail / Grafana"]
    end
    
    subgraph Microservices["Microservices"]
        Auth["Auth Service"]
        Catalog["Catalog Service"]
        Order["Order Service"]
        Admin["Admin Service"]
        Notification["Notification Service"]
    end
    
    Gateway -.->|Routes to| Auth
    Gateway -.->|Routes to| Catalog
    Gateway -.->|Routes to| Order
    Gateway -.->|Routes to| Admin
    
    Auth --- AuthDB[("MySQL: auth_db")]
    Catalog --- CatalogDB[("MySQL: catalog_db")]
    Catalog --- RedisCache[("Redis Cache")]
    Order --- OrderDB[("MySQL: order_db")]
    Admin --- AdminDB[("MySQL: admin_db")]
    
    Auth -.->|Publishes| RabbitMQ{"RabbitMQ Broker"}
    Order -.->|Publishes| RabbitMQ
    Catalog -.->|Publishes| RabbitMQ
    
    RabbitMQ -.->|Consumes| Notification
    RabbitMQ -.->|Consumes| Admin
    
    Auth -.->|Registers| Eureka
    Catalog -.->|Registers| Eureka
    Order -.->|Registers| Eureka
    Admin -.->|Registers| Eureka
    Notification -.->|Registers| Eureka
    Gateway -.->|Discovers via| Eureka
```

---

## 2. Synchronous Communication (Feign Clients)
When services need immediate responses (e.g., checking if stock is available before allowing a user to add an item to their cart), they communicate synchronously using Spring Cloud OpenFeign.

```mermaid
sequenceDiagram
    participant C as React Client
    participant AG as API Gateway
    participant AS as Admin Service
    participant OS as Order Service
    participant CS as Catalog Service

    Note over C,CS: Scenario 1: Checking out a cart
    C->>AG: POST /orders/checkout
    AG->>OS: Route to Order Service
    OS->>CS: Feign: checkStock(productId, qty)
    CS-->>OS: Return boolean (true/false)
    OS-->>AG: Return Checkout Response
    AG-->>C: Response

    Note over C,CS: Scenario 2: Placing an Order (Stock Reduction)
    C->>AG: POST /orders/place
    AG->>OS: Route to Order Service
    OS->>CS: Feign: reduceStock(productId, qty)
    CS-->>OS: Stock Successfully Reduced
    OS-->>AG: Order Placed Successfully
    AG-->>C: Response
    
    Note over C,AS: Scenario 3: Fetching Admin Dashboard Metrics
    C->>AG: GET /admin/dashboard/metrics/sync
    AG->>AS: Route to Admin Service
    AS->>OS: Feign: getOrderSummary()
    OS-->>AS: Return Map/DTO (totalOrders, totalRevenue)
    AS-->>AG: Combined Metrics Response
    AG-->>C: Admin Dashboard Data
```

---

## 3. Asynchronous Communication (RabbitMQ)
To keep the system fast and decoupled, events that don't require an immediate response to the user are handled asynchronously. For example, sending emails or updating background dashboard metrics.

```mermaid
graph LR
    subgraph Publishers["Publishers (Producers)"]
        AuthS["Auth Service"]
        OrderS["Order Service"]
        CatalogS["Catalog Service"]
    end

    subgraph Exchanges["Exchanges (RabbitMQ)"]
        AuthX(("shopsphere.auth"))
        OrderX(("shopsphere.order"))
        CatalogX(("shopsphere.catalog"))
    end

    subgraph Queues["Queues (RabbitMQ)"]
        Q1["user.registered.notification"]
        Q2["forgot.password.notification"]
        Q3["order.placed.notification"]
        Q4["order.cancelled.notification"]
        Q5["user.registered.q (Admin)"]
        Q6["order.placed.admin (Admin)"]
        Q7["stock.low-alert.q (Admin)"]
        Q8["stock.restocked.q (Admin)"]
    end

    subgraph Consumers["Consumers (Listeners)"]
        NotifS["Notification Service"]
        AdminS["Admin Service"]
    end

    %% Auth Flows
    AuthS -- "user.registered" --> AuthX
    AuthS -- "forgot.password" --> AuthX
    AuthX -.-> Q1
    AuthX -.-> Q2
    AuthX -.-> Q5
    
    %% Order Flows
    OrderS -- "order.placed" --> OrderX
    OrderS -- "order.cancelled" --> OrderX
    OrderX -.-> Q3
    OrderX -.-> Q4
    OrderX -.-> Q6
    
    %% Catalog Flows
    CatalogS -- "stock.low-alert" --> CatalogX
    CatalogS -- "stock.restocked" --> CatalogX
    CatalogX -.-> Q7
    CatalogX -.-> Q8

    %% Consumer Bindings
    Q1 --> NotifS
    Q2 --> NotifS
    Q3 --> NotifS
    Q4 --> NotifS
    
    Q5 --> AdminS
    Q6 --> AdminS
    Q7 --> AdminS
    Q8 --> AdminS
```

---

## 4. Admin Metrics Listener Flow
A detailed look at how the `MetricsListener` inside the `Admin Service` handles idempotency (preventing duplicate events) before updating the database.

```mermaid
flowchart TD
    A["Message Arrives from Queue"] --> B{"Check ProcessedMessage DB"}
    B -->|MessageId Exists| C["Log Warning & basicAck"]
    B -->|MessageId is New| D["Save MessageId to ProcessedMessage DB"]
    D --> E{"Determine Event Type"}
    
    E -->|Order Placed| F["Increment Target Orders & Revenue"]
    E -->|User Registered| G["Increment Target Users"]
    E -->|Stock Low| H["Create LowStockAlert & Increment Count"]
    E -->|Stock Restocked| I["Mark Alert Resolved & Decrement Count"]
    
    F --> J["Save AdminMetrics DB"]
    G --> J
    H --> J
    I --> J
    
    J --> K["channel.basicAck"]
    
    %% Error Handling
    A -.->|Exception| L["channel.basicNack - Send to DLX"]
```
