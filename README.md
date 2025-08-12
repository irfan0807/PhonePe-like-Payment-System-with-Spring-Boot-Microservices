# PhonePe-like Payment System

A comprehensive microservices-based payment system built with Spring Boot, demonstrating enterprise-level architecture patterns and technologies.

## Architecture Overview

This system implements a PhonePe-like payment platform with the following microservices:

- **API Gateway**: Entry point for all client requests with authentication and routing
- **User Service**: User management, authentication, and profile operations
- **Wallet Service**: Digital wallet operations with balance management
- **Payment Service**: Payment processing and transaction orchestration
- **Transaction Service**: Transaction history and reporting
- **Notification Service**: Multi-channel notification delivery
- **Merchant Service**: Merchant onboarding and management
- **Config Server**: Centralized configuration management
- **Eureka Server**: Service discovery and registration

## Technology Stack

### Core Technologies
- **Spring Boot 3.2.0**: Application framework
- **Spring Cloud 2023.0.0**: Microservices ecosystem
- **Java 17**: Programming language
- **Maven**: Build tool

### Communication
- **gRPC**: High-performance inter-service communication
- **Apache Kafka**: Event streaming and messaging
- **RabbitMQ**: Message queuing for notifications
- **REST APIs**: External client communication

### Data Storage
- **PostgreSQL**: Primary database for all services
- **Redis**: Caching and session management

### Service Discovery & Configuration
- **Netflix Eureka**: Service registry
- **Spring Cloud Config**: Configuration management
- **Spring Cloud Gateway**: API gateway with load balancing

### Security
- **JWT**: Token-based authentication
- **Spring Security**: Security framework
- **BCrypt**: Password hashing

## System Features

### User Management
- User registration and authentication
- Phone number and email verification
- KYC (Know Your Customer) management
- User profile management
- Account status management

### Wallet Operations
- Digital wallet creation
- Balance management (available, frozen, total)
- Credit and debit operations
- Amount freezing/unfreezing for transactions
- Transaction history
- Optimistic locking for concurrent operations

### Payment Processing
- Peer-to-peer (P2P) transfers
- Merchant payments
- Bill payments and recharges
- Payment status tracking
- Refund processing
- Transaction orchestration with saga pattern

### Transaction Management
- Comprehensive transaction logging
- Transaction status tracking
- Transaction history and reporting
- Audit trails
- Reconciliation support

### Notification System
- Multi-channel notifications (Push, SMS, Email, In-App)
- Event-driven notification triggers
- Template-based messaging
- Notification preferences management
- Delivery status tracking

### Merchant Services
- Merchant onboarding
- Payment acceptance
- Settlement management
- Merchant analytics
- API key management

## Database Schema

Each service has its own dedicated database following the database-per-service pattern:

- `user_service_db`: User profiles, authentication data
- `wallet_service_db`: Wallet balances, wallet transactions
- `payment_service_db`: Payment records, payment status
- `transaction_service_db`: Transaction logs, audit trails
- `notification_service_db`: Notification logs, preferences
- `merchant_service_db`: Merchant profiles, settlements

## Event-Driven Architecture

The system uses Kafka for event streaming with the following topics:

- `user-events`: User registration, profile updates
- `wallet-events`: Balance changes, wallet operations
- `payment-events`: Payment lifecycle events
- `transaction-events`: Transaction state changes
- `notification-events`: Notification triggers

## gRPC Services

Inter-service communication uses gRPC for high performance:

- **UserService**: User validation and profile retrieval
- **WalletService**: Balance operations and wallet management
- **PaymentService**: Payment processing and status checks

## Security Implementation

### Authentication Flow
1. User registers/logs in via User Service
2. JWT token generated and returned
3. API Gateway validates JWT for all requests
4. User ID extracted and passed to downstream services

### Authorization
- Role-based access control
- Service-to-service authentication
- API rate limiting
- Request/response encryption

## Caching Strategy

Redis is used for:
- User session management
- Wallet balance caching
- Frequently accessed user profiles
- API response caching
- Rate limiting counters

## Monitoring and Observability

- Spring Boot Actuator endpoints
- Health checks for all services
- Metrics collection
- Distributed tracing support
- Centralized logging

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.6+
- Docker and Docker Compose
- PostgreSQL 15+
- Redis 7+
- Apache Kafka 2.8+
- RabbitMQ 3.12+

### Running with Docker Compose

1. Clone the repository
2. Build all services:
   ```bash
   mvn clean package -DskipTests
   ```

3. Start the infrastructure and services:
   ```bash
   docker-compose up -d
   ```

4. Services will be available at:
   - API Gateway: http://localhost:8080
   - Eureka Server: http://localhost:8761
   - RabbitMQ Management: http://localhost:15672 (admin/admin123)

### API Endpoints

#### User Service (via API Gateway)
- `POST /api/users/register` - User registration
- `POST /api/users/login` - User login
- `GET /api/users/profile` - Get user profile

#### Wallet Service (via API Gateway)
- `POST /api/wallet/create` - Create wallet
- `GET /api/wallet/balance` - Get wallet balance
- `POST /api/wallet/credit` - Credit amount
- `POST /api/wallet/debit` - Debit amount

#### Payment Service (via API Gateway)
- `POST /api/payments/process` - Process payment
- `GET /api/payments/{paymentId}` - Get payment status
- `POST /api/payments/{paymentId}/refund` - Refund payment

### Sample API Calls

#### User Registration
```bash
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "phoneNumber": "9876543210",
    "email": "user@example.com",
    "fullName": "John Doe",
    "password": "password123",
    "pin": "1234"
  }'
```

#### User Login
```bash
curl -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "phoneNumber": "9876543210",
    "password": "password123"
  }'
```

#### Get Wallet Balance
```bash
curl -X GET http://localhost:8080/api/wallet/balance \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

## Development Guidelines

### Code Structure
- Each service follows clean architecture principles
- Separation of concerns with distinct layers
- Comprehensive error handling
- Input validation and sanitization
- Proper logging and monitoring

### Testing Strategy
- Unit tests for business logic
- Integration tests for database operations
- Contract tests for gRPC services
- End-to-end tests for critical flows

### Deployment Strategy
- Containerized deployment with Docker
- Kubernetes support for orchestration
- Blue-green deployment for zero downtime
- Auto-scaling based on metrics

## Contributing

1. Fork the repository
2. Create a feature branch
3. Implement changes with tests
4. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For questions and support, please create an issue in the repository or contact the development team.