# Assignment 09 – Logging and Monitoring

## 1. SLF4J Logging
Integrated SLF4J logging into the Spring Boot application.

| Log Level | Purpose |
|---|---|
| INFO | Application startup and successful operations |
| WARN | Validation failures and missing resources |
| ERROR | Unexpected service failures |
| DEBUG | Detailed diagnostic information |

## 2. Correlation ID
- Implemented `CorrelationIdFilter` using `OncePerRequestFilter`.
- Generates a UUID when a valid correlation ID is not supplied.
- Uses MDC to include the correlation ID in logs.
- Returns the ID in the `X-Correlation-ID` response header.
- Clears MDC after request processing.

## 3. Log Security
- No passwords or authentication tokens are logged.
- No authorization headers are recorded.
- Student names and marks are excluded from diagnostic logs.
- Logs contain only necessary operational information.

## 4. Sample Sanitized Log Extract

```text
2026-12-28 10:00:00 INFO [abc-123] Assignment08Application - Assignment 09 application started successfully
2026-12-28 10:01:12 INFO [abc-123] StudentService - Student created successfully. ID: 10
2026-12-28 10:02:15 WARN [def-456] StudentService - Student creation failed: name is missing
2026-12-28 10:03:20 WARN [ghi-789] StudentService - Student not found. ID: 99
```

## 5. Production Monitoring Checklist

### Availability
- [ ] Monitor application uptime.
- [ ] Configure health checks.
- [ ] Alert when the application becomes unavailable.

### Latency
- [ ] Monitor average API response time.
- [ ] Identify slow endpoints.
- [ ] Configure response-time alerts.

### Errors
- [ ] Monitor HTTP 4xx and 5xx responses.
- [ ] Track application exceptions.
- [ ] Monitor error rates.

### Resource Usage
- [ ] Monitor CPU usage.
- [ ] Monitor JVM heap and memory.
- [ ] Monitor database connection usage.
- [ ] Monitor disk usage.

## 6. Conclusion
Implemented SLF4J logging, appropriate log levels, request correlation IDs, sanitized diagnostic logs, and a basic production monitoring checklist.