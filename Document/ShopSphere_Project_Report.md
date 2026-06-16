<div align="center">
  <br/><br/><br/><br/><br/>
  <h1 style="color: #003366;">ShopSphere</h1>
  <h2 style="color: #004080;">Microservices-Based E-Commerce Platform</h2>
  <br/><br/><br/>
  <p><strong>Submitted By:</strong></p>
  <h3>Saumil Neekhra</h3>
  <br/><br/>
  <p><strong>Internship / Training:</strong></p>
  <p>Capgemini Training Program</p>
  <br/>
  <p><strong>Department:</strong></p>
  <p>Computer Science & Engineering</p>
  <br/>
  <p><strong>College Name:</strong> [Enter College Name Here]</p>
  <p><strong>Academic Session:</strong> [Enter Academic Session Here]</p>
  <br/><br/>
  <p><em>[ Optional: Insert College Logo & Capgemini Logo Here ]</em></p>
  <br/><br/><br/><br/><br/>
</div>

<div style="page-break-after: always;"></div>

---

# ABSTRACT / PROJECT OVERVIEW

### What is ShopSphere?
ShopSphere is a robust, highly scalable, and distributed e-commerce platform built on a microservices architecture. It provides a complete end-to-end shopping experience, ranging from user authentication and product catalog browsing to shopping cart management, secure checkout, and automated email notifications.

### Why the Project Was Built
The project was developed to transition from traditional monolithic application design to a modern, decoupled ecosystem. It serves to solve the challenges of scalability, fault tolerance, and independent deployment that enterprise-grade retail platforms face under high traffic.

### Objective of the System
The primary objective is to deliver a production-style retail platform that ensures:
- **High Availability**: Services can fail and recover independently.
- **Scalability**: Individual components (like the Catalog or Order service) can be scaled horizontally based on demand.
- **Maintainability**: Separation of concerns allows isolated feature development.

### Technologies Used
ShopSphere leverages an industry-standard technology stack. The backend is powered by **Java** and **Spring Boot**, utilizing **Spring Cloud** for distributed system management. The frontend is a responsive Single Page Application (SPA) built with **React.js**. 

### Microservices Architecture Overview
The platform is divided into distinct, domain-driven services: Auth, Catalog, Order, Admin, and Notification. These services sit behind a centralized API Gateway and discover each other via a Eureka Service Registry. Communication is handled dynamically through both synchronous REST calls (OpenFeign) and asynchronous message queues (RabbitMQ).

### Key Features of the Platform
- **Distributed Ecosystem**: Loosely coupled microservices architecture.
- **Event-Driven Communication**: Real-time asynchronous processing for notifications and admin metrics.
- **Dockerized Deployment**: Containerized services ensuring consistent environments across development and production.
- **Modern User Interface**: A dynamic, state-managed React frontend.

<div style="page-break-after: always;"></div>

---

# TECHNOLOGY STACK

The technology stack is divided into specialized categories to form a complete technical ecosystem.

### Backend Development
| Technology | Role |
| :--- | :--- |
| **Java** | Core programming language for microservices. |
| **Spring Boot** | Framework for building standalone, production-grade Spring applications. |
| **Spring Security** | Framework for authentication, authorization, and securing APIs. |
| **Hibernate / JPA** | Object-Relational Mapping (ORM) for interacting with the database. |

### Frontend Development
| Technology | Role |
| :--- | :--- |
| **React.js** | Library for building the interactive user interface. |
| **Redux Toolkit** | Centralized state management (Cart, Auth state). |
| **HTML/CSS/JS** | Core web technologies for layout and minimal, clean styling. |

### Microservices Infrastructure
| Technology | Role |
| :--- | :--- |
| **API Gateway** | Central entry point handling routing, rate limiting, and CORS. |
| **Eureka Server** | Service registry for dynamic service discovery. |
| **Config Server** | Centralized configuration management via Git. |
| **OpenFeign** | Declarative REST client for synchronous inter-service communication. |

### Messaging & Caching
| Technology | Role |
| :--- | :--- |
| **RabbitMQ** | Message broker for asynchronous, event-driven communication. |
| **Redis** | In-memory data structure store used for caching high-read catalog data. |

### Database Management
| Technology | Role |
| :--- | :--- |
| **MySQL 8.0** | Relational database handling persistent data for multiple isolated schemas. |

### DevOps & Monitoring
| Technology | Role |
| :--- | :--- |
| **Docker & Compose** | Containerization and orchestration of the local environment. |
| **Zipkin** | Distributed tracing system to track requests across microservices. |
| **Loki & Promtail** | Log aggregation and collection stack. |
| **Grafana** | Visualization dashboard for monitoring metrics and logs. |
| **SonarQube** | Continuous inspection of code quality and security vulnerabilities. |

### Testing
| Technology | Role |
| :--- | :--- |
| **JUnit & Mockito** | Frameworks for unit testing and mocking dependencies in Java. |

<div style="page-break-after: always;"></div>

---

# SYSTEM ARCHITECTURE

The overall system architecture demonstrates the distributed nature of ShopSphere, illustrating how infrastructure, microservices, and client applications interact seamlessly.

*(Insert Full Architecture Diagram Screenshot Here)*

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
```

### Architectural Breakdown

- **Frontend Communication**: The React client never talks to microservices directly. All traffic routes through the **API Gateway**, which acts as a reverse proxy, handling CORS, JWT token validation, and rate limiting.
- **Service Discovery**: The **Eureka Server** maintains a dynamic registry of all active microservices. The API Gateway queries Eureka to find the physical IP addresses and ports of the services it needs to route to.
- **Centralized Configuration**: The **Config Server** manages environment properties (like database credentials and JWT secrets) centrally, feeding them to services upon startup.
- **Synchronous vs Asynchronous**: Services communicate synchronously via **OpenFeign** for immediate data requirements (e.g., stock checking), while **RabbitMQ** handles asynchronous background tasks (e.g., sending emails).
- **Caching**: **Redis** is implemented within the Catalog Service to cache frequently accessed data, drastically reducing database load and improving response times.

### Core Microservices
1. **Auth Service**: Manages user identities, JWT generation, and OTP verifications.
2. **Catalog Service**: Handles products, categories, inventory, and reviews.
3. **Order Service**: Manages the shopping cart and checkout lifecycle.
4. **Notification Service**: Listens for system events and dispatches emails.
5. **Admin Service**: Aggregates platform metrics and handles critical alerts.

<div style="page-break-after: always;"></div>

---

# REQUEST FLOW ARCHITECTURE

Understanding how a single request travels through a distributed system is critical. The following flow demonstrates a typical synchronous operation.

*(Insert Request Flow Diagram Screenshot Here)*

```mermaid
sequenceDiagram
    participant Client as React Client
    participant Gateway as API Gateway
    participant Order as Order Service
    participant Catalog as Catalog Service

    Client->>Gateway: POST /orders/checkout/start (with JWT)
    Note over Gateway: Validates JWT Signature
    Gateway->>Order: Routes request to Order Service
    Order->>Catalog: Feign Client: checkStock(productId, qty)
    Catalog-->>Order: Returns boolean (Stock Available)
    Order-->>Gateway: Returns Initialized OrderDTO
    Gateway-->>Client: Returns JSON Response to UI
```

### Explanation of the Request Flow

1. **Client Initiation**: The user performs an action on the React frontend (e.g., clicking "Checkout"). The frontend attaches the user's JWT bearer token and sends an HTTP request.
2. **API Gateway Interception**: The Gateway receives the request. It performs edge-level security checks, primarily **JWT validation**. If the token is invalid, it halts the request. 
3. **Service Routing**: The Gateway uses the requested path (e.g., `/orders/**`) to query the Eureka Registry, resolving the physical address of the target service. It then load-balances and routes the request.
4. **Inter-Service Communication**: The receiving microservice (Order Service) often requires data from another domain to fulfill the request. It uses **OpenFeign** to make an internal, synchronous REST API call to the target service (Catalog Service) to verify inventory.
5. **Response Delivery**: Once the primary service completes its business logic and database transactions, it returns an `ApiResponse` object back through the Gateway to the frontend client.

<div style="page-break-after: always;"></div>

---

# EVENT-DRIVEN COMMUNICATION

To ensure the system remains highly responsive, operations that do not require an immediate response to the user are decoupled using an event-driven architecture.

*(Insert RabbitMQ Architecture Diagram Screenshot Here)*

### Synchronous vs. Asynchronous Communication

**Synchronous Communication**:
- Handled via **OpenFeign** and direct REST API calls.
- Used when a service *must* wait for a response to proceed (e.g., the Order Service must know if a product is in stock before allowing a purchase).
- Can create tight coupling and cascading failures if not protected by Circuit Breakers.

**Asynchronous Communication**:
- Handled via **RabbitMQ** exchanges and queues.
- Used for "Fire and Forget" event processing. The producing service drops a message onto an exchange and immediately returns a response to the user, not waiting for the consumer to finish processing.
- Enhances fault tolerance and user experience speed.

### Event Processing Examples

1. **User Registration**:
   - The Auth Service publishes a `user.registered` event to the `shopsphere.auth` exchange.
   - The **Notification Service** consumes this from a queue to send a welcome email.
   - The **Admin Service** consumes this from a separate queue to increment the total user count metric.
2. **Order Placed**:
   - The Order Service publishes an `order.placed` event.
   - The Notification Service sends an order confirmation email to the customer.
   - The Admin Service updates the total system revenue metric.
3. **Low Stock Alerts**:
   - If an order reduces a product's stock below a threshold, the Catalog Service fires a `stock.low-alert` event.
   - The Admin Service consumes this to log a critical restock alert for administrators.

<div style="page-break-after: always;"></div>

---

# DATABASE DESIGN & CONNECTION STRUCTURE

ShopSphere strictly adheres to the microservices database-per-service pattern to ensure high cohesion and loose coupling.

*(Insert ER Diagram or Database Schema Screenshot Here)*

### Database Isolation Concept
In a monolithic application, all modules share a single massive database. In ShopSphere, each microservice owns its data schema. Services cannot directly query another service's database; they must request data through published APIs or events. This prevents tight coupling and allows databases to be scaled or migrated independently.

### MySQL Database Architecture

1. **Auth DB (`auth_db`)**:
   - Stores user credentials, roles, profile information, and OTP verification states.
2. **Catalog DB (`catalog_db`)**:
   - Stores the product catalog, hierarchical category relationships, inventory quantities, user reviews, and wishlists.
3. **Order DB (`order_db`)**:
   - Stores shopping carts, individual cart items, order headers, order line items, and payment transaction logs.
4. **Admin DB (`admin_db`)**:
   - Stores aggregated dashboard metrics (revenue, total orders) and processed message IDs to ensure RabbitMQ message idempotency (preventing duplicate processing).

### Data Access Layer
- **Spring Data JPA**: Used to significantly reduce boilerplate data access code. It automatically generates SQL queries based on repository method names.
- **Hibernate ORM**: Serves as the underlying JPA provider, mapping Java POJOs (Entities) to relational database tables.
- **Repository Pattern**: Data access logic is strictly isolated in Repository interfaces, keeping the business service layer clean.

<div style="page-break-after: always;"></div>

---

# FRONTEND DESIGN & USER INTERFACE

The ShopSphere frontend is engineered using React.js to provide a fast, responsive, and stateful user experience. 

*(Insert Home Page & Login Page Screenshots Here)*
*(Insert Cart/Wishlist & Admin Dashboard Screenshots Here)*

### Key Frontend Features

- **Product Browsing & Discovery**: A dynamic home page featuring categorized product rows and featured items.
- **Search Functionality**: A dedicated search page with backend-integrated pagination and frontend filtering for categories and price thresholds.
- **Authentication UI**: Clean, minimalistic forms for Login, Signup (with OTP verification), and Forgot Password flows.
- **Cart & Secure Checkout**: Real-time cart state management via Redux, leading into a multi-step checkout wizard capturing address, delivery, and payment methods.
- **Order Management**: Users can view their historical orders, check statuses, and cancel active orders.
- **Responsive Design**: The application uses fluid CSS layouts to adapt seamlessly to desktop, tablet, and mobile screens.

### Architecture & Component Structure

- **Smart vs. Dumb Components**: The architecture separates route-level "Smart" pages (e.g., `Home.jsx`, `Checkout.jsx`) that handle API logic, from reusable "Dumb" components (e.g., `ProductCard.jsx`, `Navbar.jsx`) that only manage presentation.
- **Redux Toolkit**: Manages global state, specifically user authentication tokens and cart data, ensuring the UI instantly reacts to state changes without unnecessary network requests.
- **API Integration**: Utilizes Axios with interceptors to automatically append JWT Authorization headers to secured endpoints, routing all traffic through the backend API Gateway on port `5173 -> 8080`.

<div style="page-break-after: always;"></div>

---

# DOCKERIZATION & DEPLOYMENT

To guarantee that ShopSphere runs identically across all development, testing, and production environments, the entire infrastructure and microservices ecosystem is containerized using Docker.

*(Insert Docker Desktop / Container Status Screenshot Here)*

### Container Orchestration

The project utilizes `docker-compose` to orchestrate the deployment of 15+ interconnected containers with a single command (`docker-compose up`).

### Deployed Containers

1. **Infrastructure Containers**:
   - `mysql:8.0`: Relational database container mapped with persistent volumes.
   - `redis:7.0-alpine`: In-memory data store.
   - `rabbitmq:3.12-management-alpine`: Message broker with management UI exposed on port 15672.
2. **Backend Microservices**:
   - Custom Dockerfiles package each Spring Boot JAR.
   - Services are deployed in dependency order (e.g., the Config Server and Eureka boot before the core business services).
3. **Frontend Container**:
   - The Vite React application is containerized and exposed to the host machine on port 5173.
4. **Monitoring Stack**:
   - Grafana, Loki, Promtail, Zipkin, and SonarQube run in lightweight containers attached to the internal `shopsphere-network`.

### Local Deployment Environment
The Docker Compose setup creates an isolated bridge network (`shopsphere-network`). Containers communicate internally using DNS resolution based on container names (e.g., the Auth service connects to `jdbc:mysql://mysql:3306/auth_db`), completely removing the need to manage localhost port conflicts.

<div style="page-break-after: always;"></div>

---

# MONITORING & OBSERVABILITY

In a distributed microservices ecosystem, traditional debugging (like reading console logs) becomes impossible. ShopSphere integrates an enterprise-grade observability stack to monitor system health and trace requests.

*(Insert Grafana Dashboard Screenshot Here)*
*(Insert Zipkin Distributed Tracing Screenshot Here)*
*(Insert SonarQube Code Quality Screenshot Here)*

### Distributed Tracing (Zipkin)
When a request hits the API Gateway, Spring Cloud Sleuth generates a unique Trace ID. This ID is passed along in the HTTP headers to all downstream services (e.g., Gateway -> Order -> Catalog). **Zipkin** collects these spans, allowing developers to visually see the entire journey of a request and identify exact bottlenecks or failing services.

### Centralized Logging (Loki Stack)
Instead of checking logs inside individual Docker containers, **Promtail** runs as an agent, capturing container logs and shipping them to **Loki**. 

### Monitoring Dashboards (Grafana)
**Grafana** acts as the visualization pane. It connects to Loki to provide a centralized, searchable log interface, allowing engineers to query logs across all 5 microservices simultaneously based on severity, service name, or Trace ID.

### Code Quality Analysis (SonarQube)
**SonarQube** is deployed alongside a dedicated Postgres database to analyze the Java codebase statically. It provides actionable reports on:
- Code Smells & Technical Debt
- Code Duplication
- Security Vulnerabilities & Bugs

<div style="page-break-after: always;"></div>

---

# KEY LEARNING OUTCOMES

The development of the ShopSphere platform provided profound exposure to enterprise software engineering practices.

### Technical Learnings
- **Backend Engineering & Spring Boot**: Deepened expertise in building robust RESTful APIs, utilizing Spring Security for JWT authentication, and Spring Data JPA for complex database interactions.
- **Distributed Systems Architecture**: Learned how to design, decouple, and manage microservices, dealing with the complexities of service discovery (Eureka) and centralized configuration.
- **React.js Frontend Development**: Mastered state management using Redux Toolkit and the integration of frontend applications with secure, cross-origin APIs.
- **Docker & Deployment**: Gained hands-on experience writing Dockerfiles and utilizing Docker Compose to orchestrate multi-container environments and networks.
- **Asynchronous Messaging**: Implemented RabbitMQ to achieve event-driven architecture, learning concepts like Exchanges, Routing Keys, Queues, and Dead Letter Exchanges (DLX).
- **Observability Tools**: Acquired the ability to configure and utilize Zipkin for distributed tracing and the Grafana/Loki stack for centralized logging.

### Professional Learnings
- **System Design Thinking**: Transitioned from monolithic thinking to distributed system design, learning to evaluate trade-offs between synchronous and asynchronous communication.
- **Debugging Distributed Systems**: Developed advanced problem-solving skills necessary to track bugs across network boundaries using Trace IDs.
- **Scalable Architecture Understanding**: Gained a practical understanding of how large-scale retail platforms manage state, cache data, and process background events to maintain high availability under load.

<div style="page-break-after: always;"></div>

---

# CONCLUSION

The ShopSphere project successfully demonstrates the architecture and implementation of a modern, scalable e-commerce platform. By breaking down the application into specialized, loosely coupled microservices (Auth, Catalog, Order, Admin, Notification), the system achieves a level of fault tolerance and scalability that monolithic architectures cannot provide.

Throughout the development lifecycle, advanced enterprise patterns were implemented, including API Gateway routing, dynamic service discovery, distributed caching with Redis, and robust event-driven background processing utilizing RabbitMQ. The integration of a comprehensive observability stack (Zipkin, Grafana, Loki) ensures the system remains monitorable and maintainable in a production-like environment.

This project transformed theoretical concepts into practical engineering experience by implementing a scalable microservices-based ecommerce platform using modern backend, frontend, DevOps, and observability technologies. It serves as a strong foundational proof-of-concept for enterprise retail software engineering.
