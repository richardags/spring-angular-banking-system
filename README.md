# Bank Application

A comprehensive banking system built with Java Spring Boot (Backend) and Angular (Frontend) demonstrating modern software architecture and best practices.

## 🚀 Technical Stack

### Backend
- **Framework**: Java Spring Boot
- **Database**: Embedded Database (H2)
- **Security**: Spring Security
- **Documentation**: Swagger/OpenAPI
- **Testing**: JUnit 5, Mockito
- **Build Tool**: Maven

### Frontend
- **Framework**: Angular
- **Testing**: Jest
- **Styling**: Custom CSS (No pre-fabricated frameworks)
- **State Management**: Angular Services
- **Build Tool**: Angular CLI

## ✨ Features

### 1. Client Management
- Full CRUD operations for client profiles
- Inheritance from Person class demonstrating OOP principles
- Validation for all client fields
- Status tracking for active/inactive clients

### 2. Account Management
- Support for different account types (Savings, Current)
- Balance tracking with initial and current balance
- Account status management
- Relationship mapping with clients

### 3. Transaction Management
- Credit and Debit operations
- Real-time balance updates
- Daily withdrawal limit ($1000)
- Transaction history tracking

### 4. Reporting
- Account statements by date range
- PDF report generation
- Transaction summaries
- Balance tracking

## 🏗 Architecture & Design Patterns

1. **Backend Architecture**
   - Repository Pattern
   - MVC Architecture
   - DTO Pattern
   - Service Layer Pattern

2. **Code Quality**
   - SOLID Principles
   - Clean Code practices
   - Comprehensive error handling
   - Input validation
   - Extensive unit testing

## 🧪 Testing Coverage

### Backend Tests
```bash
cd backend
mvn test
```
- Unit Tests for Services
- Integration Tests for Controllers
- Repository Tests
- Business Logic Tests

### Frontend Tests
```bash
cd frontend
ng test
```
- Component Tests
- Service Tests
- Integration Tests

## 🚀 Running the Application

### Using Docker (Recommended)
```bash
cd backend
mvn clean package -DskipTests
cd ..
docker-compose up --build
```

Access the application:
- Frontend: http://localhost
- Backend API: http://localhost/api
- API Documentation: http://localhost/api/swagger-ui.html

### Local Development
#### Backend
```bash
cd backend
mvn spring-boot:run
```
Runs on http://localhost:8080

#### Frontend
```bash
cd frontend
npm install
ng serve
```
Runs on http://localhost:4200

## 📦 Project Structure
```
bank-app/
├── backend/                 # Spring Boot application
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/      # Java source files
│   │   │   └── resources/ # Application properties
│   │   └── test/          # Test files
│   └── pom.xml            # Maven configuration
├── frontend/              # Angular application
│   ├── src/
│   │   ├── app/          # Application logic
│   │   └── assets/       # Static files
│   └── package.json      # NPM configuration
└── docker-compose.yml    # Docker configuration
```

## 💻 Technical Highlights

1. **Backend Implementations**
   - Entity inheritance (Person -> Client)
   - Complex business rules for transactions
   - Comprehensive exception handling
   - Transaction management
   - API documentation with OpenAPI

2. **Frontend Features**
   - Custom styling without frameworks
   - Responsive design
   - Real-time validation
   - Error handling
   - PDF report generation

## 🛠 Prerequisites

- Java 17+
- Node.js 16+
- Docker and Docker Compose
- Maven 3.8+

## 📚 Documentation

- API Documentation: Available at `/api/swagger-ui.html`
- Database Schema: Available in `backend/src/main/resources/BaseDatos.sql`
- Postman Collection: Available in project root (`Bank_App.postman_collection.json`)
  - Import into Postman
  - Set the `baseUrl` variable to your server URL (default: http://localhost)
  - Contains all API endpoints with example requests
  - Organized by resource type (Clients, Accounts, Movements)
  - Includes example payloads and parameters

## 👥 Author

Richard Gonzalez
- GitHub: [My GitHub Profile](http://github.com/richardags/)
- LinkedIn: [My LinkedIn Profile](https://www.linkedin.com/in/richardags/)

## 📝 License

This project is [MIT](LICENSE) licensed.