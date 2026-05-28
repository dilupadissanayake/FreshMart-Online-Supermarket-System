<div align="center">
  <img src="https://images.unsplash.com/photo-1542838132-92c53300491e?ixlib=rb-4.0.3&auto=format&fit=crop&w=800&q=80" alt="FreshMart Logo" width="100%" style="border-radius: 15px; margin-bottom: 20px; box-shadow: 0 4px 15px rgba(0,0,0,0.1); max-height: 250px; object-fit: cover;" />

  # 🛒 FreshMart Online Supermarket System

  <p align="center">
    <a href="#-features"><img src="https://img.shields.io/badge/Features-Comprehensive-brightgreen?style=for-the-badge&logo=appveyor" alt="Features" /></a>
    <a href="#-technology-stack"><img src="https://img.shields.io/badge/Built%20With-Spring%20Boot%203.5.6-blue?style=for-the-badge&logo=springboot" alt="Spring Boot" /></a>
    <a href="#-technology-stack"><img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk" alt="Java 21" /></a>
    <a href="#-database-schema"><img src="https://img.shields.io/badge/Database-MySQL-4479A1?style=for-the-badge&logo=mysql" alt="MySQL" /></a>
  </p>

  <p align="center">
    A state-of-the-art, secure, and fully-featured enterprise-grade web application representing a complete supermarket storefront, invoice processor, inventory manager, and customer feedback system.
  </p>
</div>

---

## 📖 Table of Contents

- [✨ Core Features](#-core-features)
- [🛠️ Technology Stack](#-technology-stack)
- [📂 Directory Architecture](#-directory-architecture)
- [⚙️ Database & Mappings](#-database--mappings)
- [🚀 Setup & Installation](#-setup--installation)
- [🔑 Default Credentials](#-default-credentials)
- [🛡️ Security Audits & Technical Remediation](#%EF%B8%8F-security-audits--technical-remediation)

---

## ✨ Core Features

The system features three tailored interfaces depending on user roles, operating smoothly to provide a premium customer shopping experience and extensive administrative controls.

<table width="100%">
  <tr>
    <td width="33%" valign="top">
      <h3>🟢 Customer Storefront</h3>
      <ul>
        <li><strong>Interactive Showcase:</strong> Elegant product grid with real-time stock levels and reorder warnings.</li>
        <li><strong>Category Sorting:</strong> Instant filtering of popular foods and items.</li>
        <li><strong>Persistent Cart:</strong> Fluid client-side cart handling with AJAX.</li>
        <li><strong>Checkout Flow:</strong> Secure ordering with standard billing and Cash on Delivery.</li>
        <li><strong>Order & Feedback:</strong> Full historical order tracking and product review hub.</li>
      </ul>
    </td>
    <td width="33%" valign="top">
      <h3>🔵 Staff Inventory Panel</h3>
      <ul>
        <li><strong>Real-time Dashboard:</strong> Summary of low stock alerts and overall product listings.</li>
        <li><strong>Stock Management:</strong> Fast updates to quantity levels with instant reorder triggers.</li>
        <li><strong>Department Routing:</strong> Role-based layouts customized for managers and delivery crew.</li>
      </ul>
    </td>
    <td width="33%" valign="top">
      <h3>🔴 Admin Control Center</h3>
      <ul>
        <li><strong>User Administration:</strong> Full CRUD operations for system customers and staff.</li>
        <li><strong>Catalog Manager:</strong> Adding, editing, and deleting items and categories.</li>
        <li><strong>Order Fulfillment:</strong> Admin tracking updates, payment marking, and shipping status adjustments.</li>
        <li><strong>Invoicing Terminal:</strong> Dynamic invoice creator with PDF-ready print templates.</li>
      </ul>
    </td>
  </tr>
</table>

---

## 🛠️ Technology Stack

FreshMart relies on a premium, modern technical stack engineered for high responsiveness, strong transactional safety, and robust presentation.

*   **Backend Core:** [Spring Boot 3.5.6](https://spring.io/projects/spring-boot) & [Java 21](https://openjdk.org/projects/jdk/21/)
*   **Security:** [Spring Security 6](https://spring.io/projects/spring-security) (Form-based role authentication)
*   **Database:** [MySQL](https://www.mysql.com/) (Using JpaRepository & Native Queries)
*   **ORM Layer:** Hibernate (With customized `@PrePersist` and `@PreUpdate` hooks)
*   **UI Rendering:** [Thymeleaf](https://www.thymeleaf.org/) (Server-side templating engine)
*   **CSS System:** [Bootstrap 5](https://getbootstrap.com/) & Customized Premium Stylesheets (featuring smooth gradients, micro-animations, and glassmorphism)
*   **Utilities:** Project Lombok & Jakarta Bean Validation

---

## 📂 Directory Architecture

The system utilizes a highly decoupled, layered design that cleanly divides responsibilities:

```
freshmart/
├── src/
│   ├── main/
│   │   ├── java/com/app/usermanagement/
│   │   │   ├── UserManagementApplication.java  # System entry point
│   │   │   ├── config/                          # Security & Data initializer hooks
│   │   │   ├── controller/                      # Thymeleaf MVC Controllers & REST APIs
│   │   │   ├── dto/                             # Data Transfer Objects
│   │   │   ├── entity/                          # JPA Entities
│   │   │   ├── repository/                      # JPA Repositories
│   │   │   └── service/                         # Transactional business logic
│   │   └── resources/
│   │       ├── application.properties           # Database URL, credentials & JPA configs
│   │       └── templates/                       # Thymeleaf views (separated by role)
│   │           ├── admin/                       # Administrative screens
│   │           ├── auth/                        # Forgot-password, Register, Login
│   │           ├── customer/                    # Shopping storefront & order details
│   │           ├── profile/                     # User profile settings
│   │           └── staff/                       # Inventory dashboards
└── pom.xml                                      # Maven build system configurations
```

---

## ⚙️ Database & Mappings

The relational domain captures the business rules of the supermarket. `User` utilizes an inheritance pattern to cleanly manage customers and staff.

```mermaid
classDiagram
    class User {
        +Long userId
        +String name
        +String email
        +String phone
        +String address
        +String password
        +UserRole role
        +LocalDateTime createdAt
        +boolean active
    }

    class Customer {
        +int loyaltyPoints
    }

    class Staff {
        +StaffRole staffRole
        +String department
    }

    class Order {
        +Long id
        +Long userId
        +LocalDateTime orderDate
        +BigDecimal totalAmount
        +OrderStatus status
        +String shippingAddress
        +String paymentMethod
        +String paymentStatus
    }

    class OrderItem {
        +Long id
        +Long orderId
        +Long productId
        +String productTitle
        +BigDecimal productPrice
        +Integer quantity
        +BigDecimal subtotal
    }

    User <|-- Customer : JOINED Inheritance
    User <|-- Staff : JOINED Inheritance
    Order "1" *-- "many" OrderItem : Composition
```

---

## 🚀 Setup & Installation

### 1. Prerequisites
- **Java Platform:** JDK 21 or higher installed.
- **Build Engine:** Maven 3+ installed.
- **Database Server:** MySQL Server 8+ running locally.

### 2. Database Initialization
Log in to your local MySQL terminal and create the application database:
```sql
CREATE DATABASE supermarket_db;
```

### 3. Application Configuration
Open `src/main/resources/application.properties` and configure your local MySQL credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/supermarket_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD

# Auto schema update
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

### 4. Build and Run the App
Navigate to the root directory and build using the Maven Wrapper:

**On Windows:**
```powershell
./mvnw.cmd clean install
./mvnw.cmd spring-boot:run
```

**On Linux / macOS:**
```bash
chmod +x mvnw
./mvnw clean install
./mvnw spring-boot:run
```

The application will start on **`http://localhost:8080`**.

---

## 🔑 Default Credentials

On startup, the system automatically initializes a default Administrator user if the database is empty:

*   **Email:** `admin@gmail.com`
*   **Password:** `admin123`
*   **System Role:** `ADMIN`

