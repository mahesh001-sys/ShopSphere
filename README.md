# ShopSphere – Full Stack E-Commerce Management System

ShopSphere is a full-stack e-commerce application I developed using Java, Spring Boot, React, and MySQL.

The idea behind this project was to build something similar to a real e-commerce application rather than just creating a basic shopping website. I wanted to understand how the customer side and the admin side work together, how data moves between the frontend and backend, and how features such as authentication, shopping carts, orders, and payment management are handled.

The application allows customers to browse products, add items to their cart, place orders, and track their purchases. Administrators can manage products, categories, customer orders, and payment transactions through a separate dashboard.

## Project Links

- **GitHub Repository:** [ShopSphere](https://github.com/mahesh001-sys/ShopSphere)
- **Live Application:** [Open ShopSphere](https://shopsphere-production-b43cd299.up.railway.app)
- **Project Demo Video:** [Watch the ShopSphere Demo](https://youtu.be/PWtaqonJ0Ys)

[![ShopSphere – Full Stack E-Commerce Project Demo](https://img.youtube.com/vi/PWtaqonJ0Ys/0.jpg)](https://youtu.be/PWtaqonJ0Ys)

*The demo video is available on YouTube as an unlisted video. Anyone with the link can watch it.*

---

## 1. Why I Built This Project

I wanted to move beyond small practice applications and build a complete project that would help me understand how different parts of a full-stack application work together.

I chose an e-commerce system because it involves several important areas of software development:

- User registration and authentication.
- Managing products and categories.
- Connecting frontend pages with backend APIs.
- Working with relational databases.
- Managing shopping carts and orders.
- Handling product stock and order cancellation.
- Implementing role-based access.
- Testing application features.
- Building and deploying an application.

I started by setting up the backend and database, then developed the main application modules and connected them to the React frontend. After integrating the customer and admin features, I worked on testing, fixing issues, preparing the production build, and deploying the application.

This project gave me an opportunity to work through the development process of a full-stack application, from the initial setup to a live deployment.

## 2. Features

### Customer Features

- Create a customer account and log in.
- Browse available products.
- View individual product details.
- Add products to the shopping cart.
- Increase or decrease product quantities.
- Remove products from the cart.
- Place orders using available payment options.
- View previous orders and order details.
- Cancel eligible orders.
- Automatically restore product stock after order cancellation.

### Admin Features

- Secure admin login.
- View the admin dashboard.
- Add, update, and delete products.
- Create and manage product categories.
- View customer orders.
- Update order statuses.
- View payment transactions.
- Filter and manage payment transaction statuses.

### Security Features

- Spring Security configuration.
- JWT-based authentication.
- Role-based access for ADMIN and CUSTOMER.
- BCrypt password hashing.
- Protected admin APIs.
- Request validation.
- Global exception handling.

### Payment Management

The application supports the following payment options:

- Cash on Delivery (COD)
- UPI
- Card
- Net Banking

It also includes payment transaction records and status management, with statuses such as PENDING, SUCCESS, FAILED, and REFUNDED.

**Payment note:** Online payment processing is currently simulated for demonstration purposes. A real payment gateway such as Razorpay or Stripe has not been integrated.

---

## 3. Technology Stack

| Area | Technologies |
|---|---|
| Programming Language | Java 21 |
| Backend | Spring Boot 4 |
| Frontend | React 19, JavaScript |
| UI | Bootstrap 5, CSS |
| Database | MySQL 8.4 |
| ORM | Spring Data JPA, Hibernate |
| Security | Spring Security, JWT, BCrypt |
| API | REST APIs |
| Backend Build Tool | Maven |
| Frontend Build Tool | Vite, npm |
| Testing | JUnit, Mockito, H2 |
| Version Control | Git, GitHub |
| Deployment | Railway, Docker |

---

## 4. Application Architecture

The application follows a frontend-backend architecture.

```text
                    ShopSphere
                         |
              +----------+----------+
              |                     |
         React Frontend         Spring Boot
              |                     |
         React Router            REST APIs
              |                     |
          Components          Spring Security
              |                     |
          API Service          Business Logic
                                    |
                               Spring Data JPA
                                    |
                                  MySQL
```

The React frontend communicates with the Spring Boot backend through REST APIs.

Spring Security checks authentication and user roles before allowing access to protected resources. The backend handles the application logic, while Spring Data JPA manages communication with the MySQL database.

---

## 5. Project Structure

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
│   │   │   │   ├── order/
│   │   │   │   ├── payment/
│   │   │   │   ├── product/
│   │   │   │   └── security/
│   │   │   └── resources/
│   │   └── test/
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
│   └── package.json
│
├── database/
├── docs/
├── .gitignore
└── README.md
```

The backend is organized into separate modules so that features such as authentication, products, categories, carts, orders, and payments can be maintained independently.

The frontend uses a feature-based structure to keep related components and functionality organized.

---

## 6. Development Journey

I developed ShopSphere in stages, adding and testing features as the application grew.

### Stage 1 – Project Setup

I started by creating the project structure and setting up the development environment.

I configured Java 21, Spring Boot, Maven, React, Vite, and MySQL. I also created the GitHub repository to track changes throughout development.

### Stage 2 – Backend Development

I built the main backend modules using Spring Boot.

These included:

- Authentication and user management.
- Product management.
- Category management.
- Customer management.
- Shopping cart operations.
- Order management.
- Payment management.

I used Spring Data JPA to connect the application with MySQL and created REST APIs for communication with the frontend.

### Stage 3 – Authentication and Security

I implemented registration and login using Spring Security and JWT.

Passwords are stored using BCrypt hashing. I also added role-based access so that customers and administrators have access to the features intended for their roles.

Protected APIs require valid authentication, and admin operations are restricted to users with the ADMIN role.

### Stage 4 – Shopping Cart and Order Management

I worked on the shopping cart and order flow.

Customers can add products, update quantities, and place orders. I also implemented order cancellation with stock restoration.

One important part of this work was making sure that product stock is updated correctly when orders are placed or canceled.

### Stage 5 – React Frontend

After building the backend APIs, I developed the React frontend and connected it to the backend.

I created the customer-facing pages, product views, shopping cart, checkout, order history, and admin dashboard.

I also worked on form validation, login interactions, navigation, and API error handling.

### Stage 6 – Payment Management

I added payment options and a payment transaction management module.

The application supports Cash on Delivery and simulated online payment flows. Online payment initiation and confirmation are handled by the backend, but the application does not connect to an actual payment provider.

### Stage 7 – Testing and Fixing Issues

I tested the main application flows and worked through issues found during development.

I used JUnit and Mockito for backend testing and H2 for test database operations.

I also checked the frontend production build and lint results before preparing the final application package.

### Stage 8 – Production Build and Deployment

Once the main features were working, I configured the application to serve the React production build through Spring Boot.

This allows the frontend and backend to run from a single executable JAR.

I used Docker and Railway for deployment and connected the application to a hosted MySQL database.

The deployed application can be accessed through the live demo link above.

---

## 7. API Overview

| Module | Endpoint | Purpose |
|---|---|---|
| Health | `/api/health` | Application health check |
| Authentication | `/api/auth/**` | Registration and login |
| Products | `/api/products` | Product operations |
| Categories | `/api/categories` | Category operations |
| Customers | `/api/customers` | Customer operations |
| Cart | `/api/cart/**` | Shopping cart operations |
| Orders | `/api/orders/**` | Order operations |
| Payments | `/api/payments/**` | Payment transactions |
| Admin Payments | `/api/admin/payments/**` | Admin payment management |

Protected endpoints require a valid JWT token and the appropriate user role.

---

## 8. Installation and Setup

### Prerequisites

Install the following tools:

- Java Development Kit (JDK) 21
- MySQL 8.4
- Node.js and npm
- Git

### Step 1 – Clone the Repository

```bash
git clone https://github.com/mahesh001-sys/ShopSphere.git
cd ShopSphere
```

### Step 2 – Create the Database

Open MySQL and execute:

```sql
CREATE DATABASE shopsphere_db;
```

### Step 3 – Configure Environment Variables

Set the following environment variables before starting the backend:

```text
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_secure_jwt_secret
```

Use your own database credentials and a strong JWT secret. Do not upload actual passwords or secret keys to GitHub.

### Step 4 – Build the Application

Open a terminal inside the backend folder:

```bash
cd backend
```

On Windows:

```cmd
mvnw.cmd clean verify
```

On Linux or macOS:

```bash
./mvnw clean verify
```

This runs the backend tests and creates the production application package, including the React frontend build.

### Step 5 – Start the Application

After a successful build, run:

On Windows:

```cmd
java -jar target\shopsphere-backend-0.0.1-SNAPSHOT.jar
```

On Linux or macOS:

```bash
java -jar target/shopsphere-backend-0.0.1-SNAPSHOT.jar
```

### Step 6 – Open the Application

Visit:

```text
http://localhost:8080
```

The Spring Boot application serves the React frontend and backend APIs.

### Running the Frontend Separately During Development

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

Make sure the Spring Boot backend is running on port 8080. The Vite development server forwards API requests to it.

---

## 9. Testing and Verification

Testing was an important part of completing the project. I used automated backend tests and frontend checks to verify the application before preparing the final build.

### Latest Verification Results

| Check | Result |
|---|---|
| Backend automated tests | 118 passed |
| Test failures | 0 |
| Test errors | 0 |
| Skipped tests | 0 |
| Maven clean verify | BUILD SUCCESS |
| Frontend production build | Successful |
| Frontend lint | 0 warnings, 0 errors |

### Features Tested

- Customer registration and login.
- JWT authentication and role-based access.
- Product browsing and management.
- Shopping cart operations.
- Order placement and cancellation.
- Product stock restoration after cancellation.
- Admin product and category management.
- Admin order management.
- Payment management pages.

To run the backend verification:

```bash
cd backend
mvnw.cmd clean verify
```

To build the frontend:

```bash
cd frontend
npm run build
```

To check frontend lint:

```bash
npm run lint
```

---

## 10. Challenges and What I Learned

Working on ShopSphere helped me understand several areas of full-stack development more clearly.

Some of the important things I worked through were:

- Connecting React components to Spring Boot REST APIs.
- Handling authentication using JWT and Spring Security.
- Separating customer and administrator access.
- Managing product stock during order placement and cancellation.
- Handling validation and errors across the application.
- Keeping frontend and backend functionality connected.
- Writing automated tests for backend services.
- Creating a single production package containing the frontend and backend.
- Deploying the application with Docker, Railway, and a hosted MySQL database.

I also learned that completing a project involves more than writing code. Testing, debugging, configuration, deployment, and checking the application in a real environment are all important parts of the development process.

---

## 11. Future Improvements

There are still features I would like to add to ShopSphere:

- Integrate a real payment gateway such as Razorpay.
- Add product search, sorting, and advanced filters.
- Add customer product reviews and ratings.
- Add order tracking.
- Add more automated frontend tests.
- Improve the application with additional customer and admin features.

---

## 12. Final Thoughts

ShopSphere has been a valuable hands-on project for me because I got to work on both the frontend and backend of the same application.

From setting up the project and building REST APIs to implementing authentication, connecting the database, developing the React interface, writing tests, and deploying the application, I got practical experience with the complete development process.

I built this project to strengthen my Java full-stack development skills and to have a working application that demonstrates what I have learned.

Thanks for taking the time to explore ShopSphere!

If you find this project useful, feel free to explore the repository.