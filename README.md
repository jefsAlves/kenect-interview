# Kenect Interview - Contact API Aggregator

A Spring Boot REST API service that aggregates contact information from the Kenect Labs external API. The service handles pagination automatically and provides a unified endpoint to retrieve all contacts.

## Overview

This application acts as an API aggregator that:
- Connects to the Kenect Labs external API
- Automatically paginate through all available contact pages
- Transforms the data into a standardized format
- Exposes a single `/contacts` endpoint returning all contacts

The service retrieves **40 contacts** across 2 pages (20 contacts per page) from the external API.

## Technology Stack

- **Java 17**
- **Spring Boot 3.5.9**
- **Spring WebFlux** - Reactive WebClient for external API calls
- **SpringDoc OpenAPI 3** - API documentation
- **Maven** - Dependency management
- **JUnit 5** - Testing framework
- **Spotless** - Code formatting

## Requirements

- Java 17 or higher
- Maven 3.6+ (or use included Maven wrapper)

## Quick Start

### 1. Run the Application

```bash
./mvnw spring-boot:run
```

On Windows:
```bash
mvnw.cmd spring-boot:run
```

The application will start on **http://localhost:8088**

### 2. Access the API

Get all contacts:
```bash
curl http://localhost:8088/contacts
```

### 3. View API Documentation

Open your browser and navigate to:
- **Swagger UI**: http://localhost:8088/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8088/v3/api-docs

## API Endpoints

### GET /contacts

Returns all contacts aggregated from the Kenect Labs API.

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "name": "Mrs. Willian Bradtke",
    "email": "jerold@example.net",
    "source": "KENECT_LABS",
    "createdAt": "2020-06-24T19:37:16.688Z",
    "updatedAt": "2020-06-24T19:37:16.688Z"
  },
  ...
]
```

**Total Records**: 40 contacts

## Configuration

Application settings can be found in `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8088

# Kenect Labs API Configuration
kenect.api.base-url=https://candidate-challenge-api-489237493095.us-central1.run.app
kenect.api.token=J7ybt6jv6pdJ4gyQP9gNonsY

# Connection Timeouts (in milliseconds)
kenect.api.timeout.connection=5000
kenect.api.timeout.read=30000
kenect.api.timeout.write=5000
```

## Project Structure

```
src/main/java/org/example/kenectinterview/
├── api/                    # OpenAPI interface definitions
│   └── ContactApi.java
├── client/                 # External API clients
│   └── KenectLabsClient.java
├── config/                 # Configuration classes
│   └── WebClientConfig.java
├── controller/             # REST controllers
│   ├── ContactController.java
│   └── GlobalExceptionHandler.java
├── exception/              # Custom exceptions
│   ├── ExternalApiException.java
│   └── PaginationException.java
├── model/                  # Domain models
│   ├── Contact.java
│   └── PageResult.java
├── response/               # External API response DTOs
│   └── KenectContactResponse.java
├── service/                # Business logic
│   ├── ContactService.java
│   └── impl/
│       └── ContactServiceImpl.java
└── Application.java        # Main application class
```

## Building the Application

Build the project and run tests:
```bash
./mvnw clean package
```

The executable JAR will be created at: `target/kenect-interview-0.0.1-SNAPSHOT.jar`

Run the JAR:
```bash
java -jar target/kenect-interview-0.0.1-SNAPSHOT.jar
```

## Running Tests

Run all tests:
```bash
./mvnw test
```

Run tests with coverage:
```bash
./mvnw clean test
```

**Test Coverage:**
- Controller layer tests (MockMvc)
- Service layer tests (unit tests)
- Model/utility tests
- Exception handling tests

**Total Tests**: 17 tests across all layers

## Code Formatting

This project uses Spotless with Google Java Format (AOSP style).

Check code formatting:
```bash
./mvnw spotless:check
```

Apply code formatting:
```bash
./mvnw spotless:apply
```

## Development

### Key Features

1. **Automatic Pagination**: Handles RFC 8288 pagination headers automatically
2. **Error Handling**: Global exception handler for API errors
3. **Timeouts**: Configurable connection and read timeouts
4. **Logging**: Structured logging for monitoring pagination progress
5. **API Documentation**: Interactive Swagger UI for testing

### Architecture Highlights

- **Layered Architecture**: Controller → Service → Client separation
- **Dependency Injection**: Constructor-based injection
- **Immutable Models**: Java records for domain objects
- **Reactive HTTP Client**: WebClient with Netty for external API calls
- **SOLID Principles**: Clean code following best practices

## External API Integration

The service integrates with:
- **API**: https://candidate-challenge-api-489237493095.us-central1.run.app/api/v1/contacts
- **Authentication**: Bearer token authentication
- **Pagination**: RFC 8288 Link headers
- **Page Size**: 20 contacts per page
- **Total Pages**: 2 pages

### External API issues
Check logs for detailed error messages. The application logs pagination progress and any API errors.
