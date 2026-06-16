# ShopSphere RabbitMQ Architecture Diagram

This diagram details the asynchronous, event-driven communication backbone of ShopSphere. It maps out how system events (like a user registering or an order being placed) are published to **Exchanges**, routed to specific **Queues**, and processed by **Consumers** (such as sending emails or updating admin metrics).

```mermaid
graph LR
    %% ==========================================
    %% EVENT PUBLISHERS (PRODUCERS)
    %% ==========================================
    subgraph Publishers["Publishers (Event Emitters)"]
        AuthS["Auth Service"]
        OrderS["Order Service"]
        CatalogS["Catalog Service"]
    end

    %% ==========================================
    %% RABBITMQ EXCHANGES
    %% ==========================================
    subgraph Exchanges["RabbitMQ Exchanges"]
        AuthX(("shopsphere.auth<br/>(Direct)"))
        OrderX(("shopsphere.order<br/>(Topic)"))
        CatalogX(("shopsphere.catalog<br/>(Direct)"))
        DLX(("shopsphere.dlx<br/>(Dead Letter)"))
    end

    %% ==========================================
    %% MESSAGE QUEUES
    %% ==========================================
    subgraph Queues["Message Queues"]
        Q1["signup.otp.notification"]
        Q2["forgot.password.notification"]
        Q3["user.registered.notification"]
        Q4["user.registered.q (Admin)"]
        Q5["order.placed.notification"]
        Q6["order.placed.admin (Admin)"]
        Q7["order.cancelled.notification"]
        Q8["stock.low-alert.q (Admin)"]
        Q9["shopsphere.dlq (Failed Messages)"]
    end

    %% ==========================================
    %% EVENT CONSUMERS (LISTENERS)
    %% ==========================================
    subgraph Consumers["Consumers (Event Listeners)"]
        NotifS["Notification Service<br/>(Fires Emails)"]
        AdminS["Admin Service<br/>(Updates Metrics)"]
    end

    %% ==========================================
    %% BINDINGS: AUTHENTICATION EVENTS
    %% ==========================================
    AuthS -- "signup.otp" --> AuthX
    AuthS -- "forgot.password" --> AuthX
    AuthS -- "user.registered" --> AuthX
    
    AuthX --> Q1
    AuthX --> Q2
    AuthX --> Q3
    AuthX --> Q4
    
    Q1 --> NotifS
    Q2 --> NotifS
    Q3 --> NotifS
    Q4 --> AdminS

    %% ==========================================
    %% BINDINGS: ORDER EVENTS
    %% ==========================================
    OrderS -- "order.placed" --> OrderX
    OrderS -- "order.cancelled" --> OrderX
    
    OrderX --> Q5
    OrderX --> Q6
    OrderX --> Q7
    
    Q5 --> NotifS
    Q6 --> AdminS
    Q7 --> NotifS

    %% ==========================================
    %% BINDINGS: CATALOG EVENTS
    %% ==========================================
    CatalogS -- "stock.low-alert" --> CatalogX
    CatalogX --> Q8
    Q8 --> AdminS

    %% ==========================================
    %% DEAD LETTER ROUTING (ERROR HANDLING)
    %% ==========================================
    NotifS -.->|Rejects on Failure| DLX
    AdminS -.->|Rejects on Failure| DLX
    DLX --> Q9
```
