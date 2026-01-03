# Password Manager Backend

Spring Boot REST API implementing zero-knowledge password management with SRP authentication.

## Technology Stack

- Java 17
- Spring Boot 3.2.1
- Spring Data JPA
- PostgreSQL 16
- Redis 7
- JWT Authentication
- Bouncy Castle Cryptography

## Project Structure

```
src/main/java/com/passwordmanager/
├── config/              # Configuration classes
│   ├── SecurityConfig.java
│   └── RedisConfig.java
├── controller/          # REST controllers
│   └── AuthController.java
├── dto/                # Data Transfer Objects
├── model/              # JPA entities
│   ├── User.java
│   ├── Keyset.java
│   ├── Vault.java
│   ├── VaultAccess.java
│   └── AuditLog.java
├── repository/         # Spring Data repositories
├── service/           # Business logic
│   ├── SRPService.java
│   ├── JWTService.java
│   ├── UserService.java
│   ├── KeysetService.java
│   ├── VaultService.java
│   └── AuditService.java
└── PasswordManagerApplication.java
```

## Building

```bash
# Development
./mvnw spring-boot:run

# Production build
./mvnw clean package
java -jar target/*.jar

# Docker build
docker build -t password-manager-backend .
```

## Configuration

See `src/main/resources/application.yml` for all configuration options.

## API Endpoints

- `POST /api/auth/register` - Register new user
- `POST /api/auth/login/challenge` - Get SRP challenge
- `POST /api/auth/login/verify` - Verify SRP and login
- `POST /api/auth/refresh` - Refresh access token

## Database Schema

The application uses PostgreSQL with the following tables:
- `users` - User accounts
- `keysets` - Encrypted RSA keypairs
- `vaults` - Encrypted password vaults
- `vault_access` - Vault sharing permissions
- `audit_logs` - Security event logs

## Security

- SRP protocol for authentication
- JWT tokens for session management
- Encrypted keysets with zero-knowledge
- Audit logging for all security events
- Rate limiting on authentication endpoints
