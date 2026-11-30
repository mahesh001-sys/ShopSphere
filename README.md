# ShopSphere – Full Stack E-Commerce Management System

ShopSphere is a full-stack e-commerce web application developed using Java, Spring Boot, React, and MySQL. It provides a platform where customers can browse products, manage their shopping carts, place orders, and track their purchases. It also includes an admin dashboard for managing products, categories, orders, and payment transactions.

## Project Links

- **GitHub Repository:** https://github.com/mahesh001-sys/ShopSphere
- **Live Demo:** Coming Soon

## About the Project

I developed ShopSphere to understand how a real-world e-commerce application works from both the customer and administrator perspectives.

Customers can create an account, log in, browse available products, view product details, add items to their cart, place orders, and view their order history. They can also cancel eligible orders, and the application automatically restores the product stock.

The admin dashboard provides options to manage products and categories, view customer orders, update order statuses, and manage payment transactions.

I used Spring Boot to develop the backend REST APIs and React to build the frontend. MySQL is used to store application data. Spring Security and JWT handle authentication and role-based access, while BCrypt is used for password hashing.

The application follows a modular backend structure and a feature-based frontend structure. I also integrated the React production build into the Spring Boot application, allowing both frontend and backend to run through a single executable JAR.

## Features

### Customer Features
- Customer registration and login.
- JWT-based authentication.
- Browse available products.
- View individual product details.
- Add products to the shopping cart.
- Update product quantities.
- Remove products from the cart.
- Place orders using available payment options.
- View order history.
- Cancel eligible orders.
- Automatic stock restoration after order cancellation.

### Admin Features
- Admin authentication and role-based access.
- Admin dashboard.
- Add, update, and delete products.
- Manage product categories.
- View customer orders.
- Update order statuses.
- View payment transactions.
- Filter and update payment transaction statuses.

### Security Features
- Spring Security configuration.
- JWT authentication.
- Role-based authorisation for ADMIN and CUSTOMER.
- BCrypt password hashing.
- Protected admin APIs.
- Global exception handling.
- Input validation.

### Payment Management
- Supports COD, UPI, CARD, and NET_BANKING options.
- Payment transaction records.
- Payment status management.
- Supports PENDING, SUCCESS, FAILED, and REFUNDED statuses.

**Note:** Payment processing is currently simulated for demonstration purposes. A real payment gateway such as Razorpay or Stripe has not been integrated.

## Technology Stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 4 |
| Frontend | React 19, JavaScript |
| UI | Bootstrap 5, CSS |
| Database | MySQL 8.4 |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT, BCrypt |
| API | REST APIs |
| Build Tools | Maven, Vite, npm |
| Testing | JUnit, Mockito, H2 |
| Version Control | Git, GitHub |

## Application Architecture

```text
                 ShopSphere
                      |
          +-----------+-----------+
          |                       |
      React Frontend          Spring Boot
          |                       |
      React Router             REST APIs
          |                       |
      Components          Spring Security
          |                       |
      API Service          Business Logic
                                  |
                            Spring Data JPA
                                  |
                               MySQL
```

The React frontend communicates with the Spring Boot backend through REST APIs. Spring Data JPA handles database operations, while Spring Security protects application resources based on user roles.

## Project Structure

```text
ShopSphere/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/shopsphere/
│   │   │   │   ├── auth/
│   │   │   │   ├── cart/
│   │   │   │   ├── category/
│   │   │   │   ├── common/
│   │   │   │   ├── config/
│   │   │   │   ├── customer/
│   │   │   │   ├── frontend/
│   │   │   │   ├── order/
│   │   │   │   ├── payment/
│   │   │   │   ├── product/
│   │   │   │   └── security/
│   │   │   │
│   │   │   └── resources/
│   │   └── test/
│   │
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── context/
│   │   ├── features/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── App.jsx
│   │   └── main.jsx
│   │
│   └── package.json
│
├── database/
├── docs/
├── .gitignore
└── README.md
```

## Prerequisites

Install the following software before running the application:

- Java Development Kit (JDK) 21
- MySQL 8.4
- Node.js and npm
- Git

## Installation and Setup

### 1. Clone the Repository

```bash
git clone https://github.com/mahesh001-sys/ShopSphere.git
cd ShopSphere
```

### 2. Create the Database

Open MySQL and execute:

```sql
CREATE DATABASE shopsphere_db;
```

### 3. Configure Environment Variables

Set the following environment variables before starting the backend:

```text
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_secure_jwt_secret
```

Use a strong secret for JWT signing. Do not upload actual passwords or secret keys to GitHub.

### 4. Run the Backend and Build the Frontend

Open the terminal inside the backend folder:

```bash
cd backend
```

Run the following command:

```bash
mvnw.cmd clean verify
```

This command runs the backend tests and builds the React frontend for production.

### 5. Start the Application

After a successful build, execute:

```bash
java -jar target/shopsphere-backend-0.0.1-SNAPSHOT.jar
```

### 6. Open the Application

Open the following URL in your browser:

```text
http://localhost:8080
```

The Spring Boot application serves the React frontend and backend APIs.

## Running the Frontend Separately (Development)

For frontend development, open another terminal:

```bash
cd frontend
npm install
npm run dev
```

Open:

```text
http://localhost:5173
```

The Vite development server forwards API requests to the Spring Boot backend running on port 8080.

## API Overview

| Module | Endpoint | Description |
|---|---|---|
| Health | `/api/health` | Application health check |
| Authentication | `/api/auth/**` | Registration and login |
| Products | `/api/products` | Product operations |
| Categories | `/api/categories` | Category operations |
| Customers | `/api/customers` | Customer operations |
| Cart | `/api/cart/**` | Shopping cart operations |
| Orders | `/api/orders/**` | Customer order operations |
| Payments | `/api/payments/**` | Payment transaction operations |
| Admin Payments | `/api/admin/payments/**` | Admin payment management |

Protected endpoints require a valid JWT token and the appropriate user role.

## Testing

The backend includes automated tests using JUnit, Mockito, and H2.

The following checks have been completed:

- Backend compilation and Maven verification.
- Automated backend tests: **118 tests passed**.
- Frontend production build.
- ESLint checks: **0 warnings and 0 errors**.
- Customer registration and login.
- Product browsing and cart operations.
- Order placement and cancellation.
- Admin product and category management.
- Admin order and payment management.
- Role-based access verification.

Run backend tests using:

```bash
cd backend
mvnw.cmd clean verify
```

Run frontend lint checks using:

```bash
cd frontend
npm run lint
```

Build the frontend using:

```bash
npm run build
```

## Future Improvements

- Integrate a real payment gateway.
- Add product search, sorting, and advanced filtering.
- Add product reviews and ratings.
- Add order tracking.
- Improve application deployment and hosting.
- Add more automated frontend tests.

## What I Learned

While developing ShopSphere, I gained practical experience in:

- Developing REST APIs using Java and Spring Boot.
- Building frontend applications using React.
- Connecting React applications with Spring Boot APIs.
- Designing and managing relational databases using MySQL.
- Implementing JWT authentication and role-based authorisation.
- Managing shopping carts, orders, and product stock.
- Writing automated tests using JUnit and Mockito.
- Building and packaging a full-stack application.


---

If you find this project useful, feel free to explore the repository.