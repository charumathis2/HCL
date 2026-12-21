
# Day 30 - Validation and Error Handling

## Objective
Implemented request validation and centralized exception handling in the Books REST API.

## Concepts Covered
- Bean Validation using @Valid
- @NotBlank, @Size and @Positive
- Custom @ValidIsbn annotation
- Custom IsbnValidator
- Separate DTO for PATCH requests
- @RestControllerAdvice
- ProblemDetail (RFC 7807)
- HTTP status code handling

## Validation Rules
- Book title is required and must contain 2–100 characters.
- Author name is required and must contain 2–100 characters.
- Category is required.
- Total copies must be greater than zero.
- ISBN must be a valid ISBN-13 number.

## Exception Handling
The GlobalExceptionHandler handles:
- Validation errors: 400 Bad Request
- Malformed JSON: 400 Bad Request
- Invalid parameters: 400 Bad Request
- Missing books: 404 Not Found
- Unexpected errors: 500 Internal Server Error

## Sample Validation Error

HTTP Status: 400 Bad Request

{
  "title": "Validation Failed",
  "status": 400,
  "detail": "One or more fields contain invalid values.",
  "fieldErrors": [
    {
      "field": "title",
      "message": "Book title is required"
    },
    {
      "field": "totalCopies",
      "message": "Total copies must be greater than zero"
    }
  ]
}

## Custom ISBN Validation
The @ValidIsbn annotation checks whether an ISBN contains 13 digits and whether its check digit is mathematically correct.

## Build
mvn clean compile
