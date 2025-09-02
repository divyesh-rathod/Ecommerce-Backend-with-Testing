# E-Commerce Spring Boot Application

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15+-blue.svg)](https://www.postgresql.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## 🚀 Executive Summary

Spring Boot application built with Java 21, implementing JUnit unit testing and Cucumber BDD testing practices. Features PostgreSQL database integration, file upload capabilities, and proper configuration management. Demonstrates understanding of modern Java development with Spring Boot framework and test-driven development approaches.

## 📋 Table of Contents

- [Technology Stack](#technology-stack)
- [Application Configuration](#application-configuration)
- [Environment Setup](#environment-setup)
- [Build & Deployment](#build--deployment)
- [Testing Implementation](#testing-implementation)
- [File Upload Features](#file-upload-features)
- [Development Practices](#development-practices)

## 🛠️ Technology Stack

### Core Framework & Runtime

```yaml
Java: OpenJDK 21 (LTS)
Oracle SDK: Version 23
Spring Boot: 3.x with auto-configuration
Spring Data JPA: Repository pattern implementation
Lombok: Annotation-based code generation
```

### Database & Persistence

```yaml
PostgreSQL: Production RDBMS
Hibernate: JPA implementation with DDL auto-update
Connection Pool: Default HikariCP configuration
Database Name: e-com (required)
```

### Testing Framework

```yaml
JUnit: Unit testing framework
Cucumber: Behavior-driven development (BDD)
Spring Boot Test: Integration testing support
```

### Build & Dependency Management

```yaml
Build Tool: Maven with Spring Boot plugin
Dependency Injection: Spring IoC Container
Code Generation: Lombok annotations
Static Resources: File serving configuration
```

## 🔧 Application Configuration

### Server Configuration

```properties
# Application runs on port 9090
server.port=9090
spring.application.name=coding
```

### Database Configuration

```properties
# PostgreSQL connection (requires e-com database)
spring.datasource.url=jdbc:postgresql://localhost:5432/e-com
spring.datasource.username=postgres
spring.datasource.password=postgres

# Hibernate configuration
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.globally_quoted_identifiers=true
spring.jpa.properties.hibernate.globally_quoted_identifiers_skip_column_definitions=true
```

### File Upload Configuration

```properties
# File upload limits
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB
spring.servlet.multipart.enabled=true
spring.servlet.multipart.resolve-lazily=false
```

### Static Resource Serving

```properties
# Serves files from classpath and external uploads directory
spring.web.resources.static-locations=classpath:/static/,file:./uploads/
spring.mvc.static-path-pattern=/uploads/**
```

### JSON Serialization

```properties
# Jackson configuration
spring.jackson.serialization.fail-on-empty-beans=false
```

## ⚙️ Environment Setup

### Prerequisites

```bash
# Required Software
JDK 21+ (OpenJDK recommended)
Oracle SDK 23
PostgreSQL (any recent version)
Maven 3.8+ (or IDE with embedded Maven)
```

### Database Setup

```sql
-- Create required database
CREATE DATABASE "e-com";
-- Default credentials: postgres/postgres (configurable)
```

### Project Setup

```bash
# Extract and import project into IDE
# Ensure PostgreSQL is running
# Verify e-com database exists
```

## 🚀 Build & Deployment

### Maven Commands

```bash
# Clean and build project
mvn clean install

# Run application
mvn spring-boot:run

# Run tests
mvn test
```

### Gradle Commands (Alternative)

```bash
# Build project
./gradlew build

# Run application
./gradlew bootRun

# Run tests
./gradlew test
```

### Application Access

```
Local URL: http://localhost:9090
Upload Directory: ./uploads/ (auto-created)
```

## 🧪 Testing Implementation

This project uses JUnit 5 and Cucumber BDD for comprehensive testing:

### Unit Testing

- **JUnit 5** with **Mockito** for service layer testing
- All service classes have corresponding unit tests in `src/test/java/servicetest/`
- Tests use mocking to isolate business logic from dependencies
- Examples: `UserRegistrationTest`, `ProductManagementTest`, `CartManagementTest`, etc.

### Behavior-Driven Development (BDD)

- **Cucumber** framework with Gherkin feature files
- Feature files in `src/test/resources/feature/` (User Registration, Login, Product, Cart, Order, Admin)
- Step definitions in `src/test/java/Java/ecom/coding/stepDefinitions/`
- Tests cover positive and negative scenarios for all major workflows

### Test Structure

```
src/test/java/servicetest/                  # JUnit 5 unit tests with Mockito
src/test/java/Java/ecom/coding/stepDefinitions/  # Cucumber step definitions
src/test/resources/feature/                  # Cucumber BDD feature files
```

### Running Tests

```bash
mvn test  # Run all tests (unit + BDD)
```

## 📁 File Upload Features

### Upload Configuration

- **Maximum File Size**: 10MB per file
- **Maximum Request Size**: 10MB total
- **Upload Directory**: `./uploads/` (relative to application root)
- **Static Access**: Files accessible via `/uploads/**` URL pattern

### File Serving

- **Static Resources**: Served from both classpath and external directory
- **URL Mapping**: `/uploads/**` pattern for uploaded files
- **Directory Creation**: Upload directory created automatically if not exists

## 🔧 Development Practices

- **SOLID Principles**: Clean separation between controllers, services, and repositories
- **Service/Repository Pattern**: Business logic in services, data access in repositories
- **DTOs**: Data Transfer Objects for API boundaries
- **Dependency Injection**: Spring IoC container for loose coupling
- **Lombok**: Reduces boilerplate code with annotations
- **Configuration Management**: Externalized properties for different environments

## 📊 Production Considerations

### Database Configuration

- **Connection Pooling**: HikariCP for efficient database connections
- **DDL Management**: Hibernate auto-update for development
- **PostgreSQL Dialect**: Optimized for PostgreSQL database

### File Management

- **Upload Limits**: Configurable file size restrictions (10MB)
- **Storage**: External directory for uploaded files
- **Static Resources**: Dual location serving (classpath + external)

## 🏆 Key Technologies Used

- ✅ **Java 21**: Modern Java LTS version
- ✅ **Spring Boot 3.x**: Latest framework with auto-configuration
- ✅ **PostgreSQL**: Production-grade database
- ✅ **JUnit 5 + Mockito**: Comprehensive unit testing
- ✅ **Cucumber BDD**: Business-readable test scenarios
- ✅ **Maven**: Build and dependency management
- ✅ **Lombok**: Code generation and boilerplate reduction

## 📁 File Upload Features

### Upload Configuration

- **Maximum File Size**: 10MB per file
- **Maximum Request Size**: 10MB total
- **Upload Directory**: `./uploads/` (relative to application root)
- **Static Access**: Files accessible via `/uploads/**` URL pattern

### File Serving

- **Static Resources**: Served from both classpath and external directory
- **URL Mapping**: `/uploads/**` pattern for uploaded files
- **Directory Creation**: Upload directory created automatically if not exists

## 🧑‍� Code Quality & OOP Practices

- **SOLID Principles**: All services and models are designed for maintainability and extensibility.
- **Layered Architecture**: Clear separation between controller, service, repository, and model layers.
- **Service/Repository Pattern**: All business logic is in services, persistence in repositories.
- **DTOs**: Data Transfer Objects are used for API and service boundaries.
- **Mocking & Dependency Injection**: All tests and services use dependency injection and mocking for isolation.
- **Lombok**: Used to reduce boilerplate and improve readability.
- **Consistent Naming & Structure**: All files and classes follow clear, descriptive naming and package conventions.

---

## 📊 Production Considerations

### Database Configuration

- **Connection Pooling**: Default HikariCP configuration
- **DDL Management**: Auto-update mode (consider migrations for production)
- **Dialect Configuration**: PostgreSQL-specific optimizations

### File Management

- **Upload Limits**: Configurable file size restrictions
- **Storage Location**: External directory for uploaded files
- **Static Resource Access**: Dual location serving (classpath + external)

### Environment Configuration

```bash
# Production deployment considerations
export DATABASE_URL=jdbc:postgresql://prod-server:5432/e-com
export DATABASE_USERNAME=prod-user
export DATABASE_PASSWORD=secure-password
export SERVER_PORT=9090
```

## 🏆 Demonstrated Competencies

### Technical Skills

- ✅ **Java 21 Development**: Modern Java features and syntax
- ✅ **Spring Boot Proficiency**: Framework configuration and setup
- ✅ **Database Integration**: PostgreSQL with JPA/Hibernate
- ✅ **Testing Knowledge**: JUnit and Cucumber BDD frameworks
- ✅ **File Handling**: Upload and static resource management
- ✅ **Configuration Management**: Externalized properties and profiles
- ✅ **Build Tools**: Maven/Gradle project management

### Development Practices

- ✅ **Test-Driven Development**: JUnit unit testing implementation
- ✅ **Behavior-Driven Development**: Cucumber BDD framework setup
- ✅ **Code Organization**: Proper project structure and separation of concerns
- ✅ **Configuration Management**: Environment-specific settings
- ✅ **Modern Java**: Java 21 and Oracle SDK 23 utilization
- ✅ **Framework Proficiency**: Spring Boot best practices

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

**Note**: This Spring Boot application demonstrates practical knowledge of Java development with Spring Boot, including database integration, file handling, and comprehensive testing with JUnit and Cucumber BDD.
