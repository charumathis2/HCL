# Day 31 – API Documentation

## Project Overview
This project demonstrates API documentation using OpenAPI 3.0 and Swagger UI in a Spring Boot REST API.

## Technologies Used
- Java 21
- Spring Boot
- Springdoc OpenAPI
- Swagger UI
- Maven
- REST API
- Bean Validation

## Features
- OpenAPI 3.0 documentation.
- Interactive Swagger UI.
- API endpoint descriptions and summaries.
- Request and response schemas.
- Example request values.
- HTTP response codes and error examples.
- JSON and XML content negotiation.
- Validation error documentation.

## Swagger UI

Start the Spring Boot application and visit:

http://localhost:8080/swagger-ui/index.html

## OpenAPI Specification

JSON specification URL:

http://localhost:8080/v3/api-docs

Export command:

```powershell
Invoke-WebRequest -Uri "http://localhost:8080/v3/api-docs" -OutFile "openapi.json"
```

## Documented API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/books` | Get all books |
| GET | `/api/v1/books/{id}` | Get book by ID |
| POST | `/api/v1/books` | Create a book |
| PUT | `/api/v1/books/{id}` | Update a book |
| PATCH | `/api/v1/books/{id}` | Partially update a book |
| DELETE | `/api/v1/books/{id}` | Delete a book |
| GET | `/api/v1/books/search` | Search books |
| GET | `/api/v1/authors/{id}/books` | Get books by author |

## Validation

The generated `openapi.json` specification was checked using Swagger Editor.

## Submission Deliverables
- Swagger UI link
- `openapi.json`
- Updated API documentation
