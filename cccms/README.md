# CCCMS (Cargo Consignment & Courier Management System)

A Spring Boot-based web application for managing cargo consignments, couriers, employees, trucks, payroll, finance, and reporting. This project is designed to streamline logistics operations for courier and cargo companies.

## Features
- User authentication and authorization
- Consignment and dispatch management
- Employee and payroll management
- Truck and branch management
- Finance and reporting modules
- RESTful API endpoints
- Dockerized PostgreSQL database support
- Postman collection for API testing

## Tech Stack
- Java 17+
- Spring Boot
- Spring Security
- JPA/Hibernate
- PostgreSQL
- Docker
- Maven
- HTML, CSS, JavaScript (for static frontend)

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven
- Docker (for running PostgreSQL)

### Setup
1. **Clone the repository:**
   ```bash
   git clone <repository-url>
   cd <repository-folder>
   ```
2. **Start PostgreSQL using Docker:**
   ```bash
   cd cccms
   docker-compose up -d
   ```
3. **Build and run the application:**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```
4. **Access the application:**
   - API: `http://localhost:8080/api/...`
   - Frontend: `http://localhost:8080/`

### Configuration
- Edit `src/main/resources/application.yml` or `application-postgres.yml` for custom settings.
- Database initialization script: `init-postgres.sql`

### API Testing
- Use the provided Postman collection: `CCCMS_API_Tests.postman_collection.json`

## Project Structure
```
cccms/
├── src/
│   ├── main/
│   │   ├── java/com/cccms/...
│   │   └── resources/
│   │       ├── application.yml
│   │       └── static/
│   └── test/java/com/cccms/...
├── docker-compose.yml
├── init-postgres.sql
├── pom.xml
└── ...
```

## License
This project is licensed under the MIT License.

## Author
Prateek
