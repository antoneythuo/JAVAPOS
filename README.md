# Smart POS System

A comprehensive Point of Sale (POS) system built with Spring Boot, featuring product management, inventory tracking, sales processing, and reporting capabilities.

## 🚀 Features

- **User Management**: Role-based authentication (Admin/Cashier) with JWT
- **Product Management**: CRUD operations for products with SKU validation
- **Inventory Management**: Stock tracking, low-stock alerts, and restocking
- **Sales Processing**: Transaction creation with automatic total calculation
- **Reporting**: Daily, weekly, and monthly sales reports
- **Security**: Spring Security with JWT authentication
- **Database**: PostgreSQL with Flyway migrations
- **API Documentation**: OpenAPI/Swagger UI

## 🛠️ Technology Stack

- **Java 17**
- **Spring Boot 3.3.3**
- **Spring Security** with JWT
- **Spring Data JPA** with Hibernate
- **PostgreSQL** database
- **Flyway** for database migrations
- **Maven** build tool
- **Lombok** for reducing boilerplate
- **Docker** for containerization

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose (for containerized setup)
- PostgreSQL (if running locally)

## 🚀 Quick Start with Docker

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd smart-pos
   ```

2. **Start the application**
   ```bash
   docker-compose up -d
   ```

3. **Access the application**
   - **API**: http://localhost:8080
   - **Swagger UI**: http://localhost:8080/swagger-ui.html
   - **Database**: localhost:5432 (smartpos/smartpos)

## 🔧 Local Development Setup

1. **Set up PostgreSQL database**
   ```sql
   CREATE DATABASE smartpos;
   CREATE USER smartpos WITH PASSWORD 'smartpos';
   GRANT ALL PRIVILEGES ON DATABASE smartpos TO smartpos;
   ```

2. **Configure application properties**
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/smartpos
       username: smartpos
       password: smartpos
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

## 🔐 Default Users

The system comes with pre-configured users:

| Username | Password | Role    | Description           |
|----------|----------|---------|-----------------------|
| admin    | admin123 | ADMIN   | Full system access    |
| cashier  | cashier123 | CASHIER | Sales operations only |

## 📚 API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration (Admin only)

### Products
- `GET /api/products` - List all products
- `POST /api/products` - Create product (Admin only)
- `PUT /api/products/{id}` - Update product (Admin only)
- `DELETE /api/products/{id}` - Delete product (Admin only)

### Inventory
- `GET /api/inventory` - List inventory items
- `GET /api/inventory/low-stock` - Get low-stock items (Admin only)
- `POST /api/inventory/restock` - Restock product (Admin only)
- `PUT /api/inventory/{productId}/threshold` - Set low-stock threshold (Admin only)

### Sales
- `POST /api/sales` - Create sale transaction
- `GET /api/sales/{id}` - Get sale details

### Reports
- `GET /api/reports?period=daily` - Daily sales report (Admin only)
- `GET /api/reports?period=weekly` - Weekly sales report (Admin only)
- `GET /api/reports?period=monthly` - Monthly sales report (Admin only)

### Users
- `GET /api/users` - List users (Admin only)

## 🔑 Authentication

All endpoints (except `/api/auth/**`) require authentication. Include the JWT token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

## 📊 Sample Data

The system comes with sample products:
- Laptop (SKU: LAP001) - $999.99
- Mouse (SKU: MOU001) - $29.99
- Keyboard (SKU: KEY001) - $79.99
- Monitor (SKU: MON001) - $299.99
- Headphones (SKU: HEA001) - $89.99

## 🧪 Running Tests

```bash
# Run all tests
mvn test

# Run tests with coverage
mvn test jacoco:report
```

## 🐳 Docker Commands

```bash
# Build and start services
docker-compose up -d

# View logs
docker-compose logs -f app

# Stop services
docker-compose down

# Rebuild and restart
docker-compose up -d --build
```

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/smartpos/
│   │   ├── auth/          # Authentication controllers
│   │   ├── config/        # Configuration classes
│   │   ├── exception/     # Global exception handling
│   │   ├── inventory/     # Inventory management
│   │   ├── products/      # Product management
│   │   ├── reports/       # Sales reporting
│   │   ├── sales/         # Sales processing
│   │   ├── security/      # JWT and security
│   │   └── users/         # User management
│   └── resources/
│       ├── db/migration/  # Flyway migrations
│       └── application.yml
└── test/                  # Unit tests
```

## 🔒 Security Features

- JWT-based authentication
- Role-based access control
- Password encryption with BCrypt
- CSRF protection disabled for API
- Stateless session management

## 📈 Database Schema

- **users**: User accounts and roles
- **products**: Product catalog
- **inventory_items**: Stock levels and thresholds
- **sales**: Sales transactions
- **sale_items**: Individual items in sales

## 🚨 Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Ensure PostgreSQL is running
   - Check database credentials in application.yml
   - Verify database exists

2. **JWT Token Invalid**
   - Check token expiration
   - Ensure proper Bearer token format
   - Verify JWT secret configuration

3. **Port Already in Use**
   - Change port in application.yml
   - Check for other running applications

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License.

## 🆘 Support

For support and questions:
- Create an issue in the repository
- Check the API documentation at `/swagger-ui.html`
- Review the application logs for error details 