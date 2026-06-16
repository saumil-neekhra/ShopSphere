# ShopSphere Request Flow Diagram (Synchronous)

This sequence diagram illustrates a synchronous request lifecycle within the ShopSphere platform. It specifically traces the data flow when a user initiates a checkout, highlighting how the API Gateway handles routing and how microservices use **OpenFeign** to communicate synchronously internally.

```mermaid
sequenceDiagram
    autonumber
    
    participant Client as React Client (Frontend)
    participant Gateway as API Gateway
    participant Order as Order Service
    participant Catalog as Catalog Service
    participant DB as Order MySQL Database

    %% ==========================================
    %% SCENARIO: INITIATING CHECKOUT
    %% ==========================================
    Note over Client,DB: Scenario: User initiates the checkout process
    
    Client->>Gateway: POST /orders/checkout/start (Header: Authorization Bearer JWT)
    
    %% Gateway Verification
    activate Gateway
    Note over Gateway: Gateway validates JWT Signature
    Gateway->>Order: Routes Request (using Eureka Discovery Name)
    activate Order
    
    %% Inter-Service Communication via Feign
    Order->>Catalog: Feign Client: checkStock(productId, quantity)
    activate Catalog
    Note over Catalog: Queries Catalog DB to check inventory
    Catalog-->>Order: Returns boolean (True / False)
    deactivate Catalog
    
    %% Process and Return
    alt If Stock is Available
        Order->>DB: Creates PENDING Order Entity
        activate DB
        DB-->>Order: Saves successfully
        deactivate DB
        Order-->>Gateway: Returns Initialized OrderDTO (Success)
        Gateway-->>Client: Returns JSON Response (HTTP 200 OK)
    else If Stock is Unavailable
        Order-->>Gateway: Throws BadRequestException (Insufficient Stock)
        Gateway-->>Client: Returns Error JSON Response (HTTP 400 Bad Request)
    end
    deactivate Order
    deactivate Gateway
```
