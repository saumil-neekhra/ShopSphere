# ShopSphere System Architecture Diagram

This diagram provides a high-level view of the ShopSphere ecosystem, illustrating how client requests are routed through the API Gateway, how services are discovered via Eureka, and the isolation of databases per microservice.

```mermaid
graph TD
    %% ==========================================
    %% CLIENT LAYER
    %% ==========================================
    Client["Web Browser / React Frontend"]
    
    %% ==========================================
    %% GATEWAY LAYER
    %% ==========================================
    Gateway["API Gateway (Port: 8080)"]
    Client -->|HTTP Requests| Gateway
    
    %% ==========================================
    %% INFRASTRUCTURE & OBSERVABILITY
    %% ==========================================
    subgraph Infrastructure["Infrastructure & Observability Stack"]
        Eureka["Eureka Server (Port: 8761)"]
        Config["Config Server (Port: 8888)"]
        Zipkin["Zipkin Tracing (Port: 9411)"]
        LokiStack["Loki / Promtail / Grafana"]
        Sonar["SonarQube (Port: 9000)"]
    end
    
    %% ==========================================
    %% BUSINESS MICROSERVICES
    %% ==========================================
    subgraph Microservices["Core Microservices Layer"]
        Auth["Auth Service (Port: 8081)"]
        Catalog["Catalog Service (Port: 8082)"]
        Order["Order Service (Port: 8083)"]
        Admin["Admin Service (Port: 8084)"]
        Notification["Notification Service (Port: 8085)"]
    end
    
    %% ==========================================
    %% ROUTING & DISCOVERY
    %% ==========================================
    Gateway -.->|Routes Traffic| Auth
    Gateway -.->|Routes Traffic| Catalog
    Gateway -.->|Routes Traffic| Order
    Gateway -.->|Routes Traffic| Admin
    
    Auth -.->|Registers| Eureka
    Catalog -.->|Registers| Eureka
    Order -.->|Registers| Eureka
    Admin -.->|Registers| Eureka
    Notification -.->|Registers| Eureka
    Gateway -.->|Discovers Services via| Eureka
    
    %% ==========================================
    %% DATABASES & CACHING
    %% ==========================================
    subgraph Storage["Data & Caching Layer"]
        AuthDB[("MySQL: auth_db")]
        CatalogDB[("MySQL: catalog_db")]
        OrderDB[("MySQL: order_db")]
        AdminDB[("MySQL: admin_db")]
        RedisCache[("Redis Cache")]
    end

    Auth --- AuthDB
    Catalog --- CatalogDB
    Catalog --- RedisCache
    Order --- OrderDB
    Admin --- AdminDB
    
    %% ==========================================
    %% EVENT BROKER
    %% ==========================================
    RabbitMQ{"RabbitMQ Broker (Port: 5672)"}
    
    Auth -.->|Publishes Events| RabbitMQ
    Order -.->|Publishes Events| RabbitMQ
    Catalog -.->|Publishes Events| RabbitMQ
    
    RabbitMQ -.->|Consumes Events| Notification
    RabbitMQ -.->|Consumes Events| Admin
```
