# OrderFlow - E-commerce Backend Services

A robust e-commerce microservices system for managing product inventory and order processing with batch tracking and expiry date management.

## Architecture Overview

This project consists of two Spring Boot microservices:

- **Inventory Service** (Port 8081): Manages product inventory with batch tracking and expiry dates
- **Order Service** (Port 8082): Processes orders and communicates with Inventory Service

## Key Features

- **Expiry-Based Allocation**: Extensible inventory handling with business-focused design
- **FIFO Inventory Management**: Orders fulfilled using batches with earliest expiry dates
- **Inter-Service Communication**: WebClient for reliable service-to-service calls
- **Database Integration**: H2 in-memory databases with Liquibase migrations
- **Comprehensive Testing**: Unit and integration tests with high coverage
- **API Documentation**: Swagger/OpenAPI integration

## Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **H2 Database**
- **Liquibase**
- **WebClient**
- **JUnit 5 & Mockito**
- **Swagger/OpenAPI**
- **Lombok**

## Project Structure

```
korber-pharma-services/
├── inventory-service/
│   ├── src/main/java/com/korberpharma/inventory/
│   │   ├── controller/          # REST controllers
│   │   ├── service/             # Business logic and batch processing
│   │   ├── repository/          # Data access layer
│   │   ├── entity/              # JPA entities
│   │   └── dto/                 # Data transfer objects
│   ├── src/main/resources/
│   │   ├── db/changelog/        # Liquibase migrations
│   │   └── data/                # CSV data files
│   └── src/test/                # Unit and integration tests
└── order-service/
    ├── src/main/java/com/korberpharma/order/
    │   ├── controller/          # REST controllers
    │   ├── service/             # Business logic
    │   ├── repository/          # Data access layer
    │   ├── entity/              # JPA entities
    │   ├── dto/                 # Data transfer objects
    │   └── client/              # External service clients
    ├── src/main/resources/
    │   ├── db/changelog/        # Liquibase migrations
    │   └── data/                # CSV data files
    └── src/test/                # Unit and integration tests
```

## Setup Instructions

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Git

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/pratishkatiyar/korber-pharma-services
   cd korber-pharma-services
   ```

2. **Build both services**
   ```bash
   # Build Inventory Service
   cd inventory-service
   mvn clean install
   
   # Build Order Service
   cd ../order-service
   mvn clean install
   ```

3. **Run the services**

   **Terminal 1 - Start Inventory Service:**
   ```bash
   cd inventory-service
   mvn spring-boot:run
   ```
   Service will start on http://localhost:8081

   **Terminal 2 - Start Order Service:**
   ```bash
   cd order-service
   mvn spring-boot:run
   ```
   Service will start on http://localhost:8082

4. **Verify services are running**
   - Inventory Service: http://localhost:8081/swagger-ui.html
   - Order Service: http://localhost:8082/swagger-ui.html
   - H2 Console (Inventory): http://localhost:8081/h2-console
   - H2 Console (Order): http://localhost:8082/h2-console

## API Documentation

### Inventory Service APIs

#### GET /inventory/{productId}
Returns inventory batches for a product, sorted by expiry date (FIFO).

**Request:**
```
GET /inventory/1001
```

**Response:**
```json
{
  "productId": 1001,
  "productName": "Laptop",
  "batches": [
    {
      "batchId": 1,
      "quantity": 68,
      "expiryDate": "2026-06-25"
    }
  ]
}
```

#### POST /inventory/update
Updates inventory quantities after order processing.

**Request:**
```json
{
  "productId": 1002,
  "quantity": 5,
  "batchIds": [9, 10]
}
```

**Response:**
```json
{
  "success": true,
  "message": "Inventory updated successfully"
}
```

### Order Service APIs

#### POST /order
Places a new order and reserves inventory.

**Request:**
```json
{
  "productId": 1002,
  "quantity": 3
}
```

**Response (Success):**
```json
{
  "orderId": 11,
  "productId": 1002,
  "productName": "Smartphone",
  "quantity": 3,
  "status": "PLACED",
  "reservedFromBatchIds": [9],
  "message": "Order placed. Inventory reserved."
}
```

**Error Response (Insufficient Inventory):**
```json
{
  "orderId": null,
  "productId": 1002,
  "productName": "Smartphone",
  "quantity": 150,
  "status": "FAILED",
  "reservedFromBatchIds": [],
  "message": "Insufficient inventory. Available: 112"
}
```

## Sample Data

### Products Available (Initial Inventory)
- **1001**: Laptop (68 units in 1 batch)
- **1002**: Smartphone (112 units in 2 batches - 29 + 83)
- **1003**: Tablet (56 units in 2 batches - 35 + 21)
- **1004**: Headphones (76 units in 2 batches - 20 + 56)
- **1005**: Smartwatch (131 units in 3 batches - 39 + 40 + 52)

### Testing Scenarios

1. **Successful Order**
   ```bash
   curl -X POST http://localhost:8082/order \
     -H "Content-Type: application/json" \
     -d '{"productId": 1002, "quantity": 3}'
   ```

2. **Check Inventory**
   ```bash
   curl http://localhost:8081/inventory/1002
   ```

4. **Test FIFO Ordering with Smartwatch (multiple batches)**
   ```bash
   curl -X POST http://localhost:8082/order \
     -H "Content-Type: application/json" \
     -d '{"productId": 1005, "quantity": 50}'
   ```
   
5. **Verify FIFO allocation (should use earliest expiry dates first)**
   ```bash
   curl http://localhost:8081/inventory/1005
   ```

## Testing Instructions

### Running Unit Tests

**Inventory Service:**
```bash
cd inventory-service
mvn test
```

**Order Service:**
```bash
cd order-service
mvn test
```

### Running Integration Tests

**All Tests:**
```bash
# Inventory Service
cd inventory-service
mvn verify

# Order Service
cd order-service
mvn verify
```

### Test Coverage

The test suite includes:

- **Unit Tests**: Service layer logic with Mockito
- **Integration Tests**: Full application context with H2 database
- **Controller Tests**: REST endpoint validation
- **Batch Processing Tests**: Extensibility verification

### Key Test Scenarios

1. **Inventory Management**
   - Retrieve inventory by product ID
   - Update inventory after orders
   - Handle non-existent products

2. **Order Processing**
   - Successful order placement
   - Inventory reservation (FIFO)
   - Insufficient inventory handling
   - Product not found scenarios

3. **Inter-Service Communication**
   - WebClient integration
   - Service failure handling
   - Timeout scenarios

## Design Patterns

### Batch Processing Implementation

The Inventory Service uses a business-focused design for extensible inventory allocation:

```java
public interface BatchProcessor {
    List<InventoryBatch> getAvailableBatches(Long productId);
    boolean allocateFromBatches(Long productId, Integer quantityNeeded, List<Long> batchIds);
}

@Component
public class BatchProcessorProvider {
    public BatchProcessor getProcessor(String allocationMethod) {
        switch (allocationMethod.toLowerCase()) {
            case "expiry":
            case "default":
                return new ExpiryBasedProcessor(repository);
            default:
                return new ExpiryBasedProcessor(repository);
        }
    }
}
```

This design allows easy extension for different inventory allocation methods without modifying existing code.

## Database Schema

### Inventory Service Tables

**inventory_batches**
- batch_id (PK)
- product_id
- product_name
- quantity
- expiry_date

### Order Service Tables

**orders**
- order_id (PK, Auto-increment)
- product_id
- product_name
- quantity
- status (PLACED, SHIPPED, DELIVERED)
- order_date

## Configuration

### Application Properties

**Inventory Service (application.properties):**
- Server Port: 8081
- Database: H2 in-memory (inventorydb)
- Liquibase: Enabled with automatic migrations

**Order Service (application.properties):**
- Server Port: 8082
- Database: H2 in-memory (orderdb)
- Inventory Service URL: http://localhost:8081

## Monitoring and Debugging

### H2 Console Access

**Inventory Service:**
- URL: http://localhost:8081/h2-console
- JDBC URL: jdbc:h2:mem:inventorydb
- Username: sa
- Password: (empty)

**Order Service:**
- URL: http://localhost:8082/h2-console
- JDBC URL: jdbc:h2:mem:orderdb
- Username: sa
- Password: (empty)

### API Documentation

- **Inventory Service Swagger**: http://localhost:8081/swagger-ui.html
- **Order Service Swagger**: http://localhost:8082/swagger-ui.html
