# gRPC Demo: Spring Boot + Rust Integration

This project demonstrates a microservices architecture where a Spring Boot REST API communicates with a Rust gRPC server to provide fibonacci calculation and greeting services.

## Architecture Overview

```
┌─────────────────┐    HTTP/REST    ┌─────────────────┐    gRPC    ┌─────────────────┐
│   Spring Boot   │ ──────────────► │   Spring Boot   │ ─────────► │   Rust gRPC     │
│   Client        │                 │   REST API      │            │   Server        │
│   (Browser)     │                 │   (Port 8080)   │            │   (Port 50051)  │
└─────────────────┘                 └─────────────────┘            └─────────────────┘
```

## Project Structure

```
grpc-demo/
├── proto/                          # Shared Protocol Buffer definitions
│   └── service.proto
├── springboot-client/              # Spring Boot REST API
│   ├── pom.xml
│   └── src/main/java/com/example/grpcdemoclient/
│       ├── controller/             # REST Controllers
│       ├── service/               # gRPC Client Service
│       ├── config/                # Configuration classes
│       └── dto/                   # Data Transfer Objects
└── rust-grpc-server/              # Rust gRPC Server
    ├── Cargo.toml
    ├── build.rs
    └── src/main.rs
```

## Prerequisites

- **Java 17+** - For Spring Boot application
- **Maven 3.6+** - For Java dependency management
- **Rust 1.70+** - For gRPC server
- **Cargo** - Rust package manager (comes with Rust)

## Quick Start

### Docker Compose (Recommended)

```bash
docker compose up --build
```

The Spring Boot REST API will be available at `http://localhost:8080`, and the Rust gRPC
server will listen on `localhost:50051`.

### 1. Start the Rust gRPC Server

```bash
# Navigate to the Rust server directory
cd rust-grpc-server

# Build and run the server
cargo run
```

The server will start on `localhost:50051` and display:
```
DemoService gRPC server listening on [::1]:50051
```

### 2. Start the Spring Boot Application

```bash
# Navigate to the Spring Boot client directory
cd springboot-client

# Build and run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080` and display:
```
Started GrpcDemoClientApplication in X.XXX seconds
```

### 3. Access Swagger UI

Open your browser and navigate to:
```
http://localhost:8080/swagger-ui.html
```

## API Endpoints

### 1. Hello Endpoint

**GET** `/api/hello/{name}`

Returns a personalized greeting message.

**Example:**
```bash
curl http://localhost:8080/api/hello/John
```

**Response:**
```json
{
  "success": true,
  "message": "Success",
  "data": {
    "message": "Hello, John!"
  }
}
```

### 2. Fibonacci Endpoint

**GET** `/api/fibonacci?digits=10`

Returns the first N numbers of the Fibonacci sequence.

**Parameters:**
- `digits` (required): Number of Fibonacci numbers to calculate (0-93)

**Example:**
```bash
curl "http://localhost:8080/api/fibonacci?digits=10"
```

**Response:**
```json
{
  "success": true,
  "message": "Success",
  "data": {
    "numbers": [0, 1, 1, 2, 3, 5, 8, 13, 21, 34],
    "count": 10
  }
}
```

## Development

### Building the Projects

#### Rust gRPC Server
```bash
cd rust-grpc-server
cargo build
cargo test
```

#### Spring Boot Application
```bash
cd springboot-client
mvn clean compile
mvn test
mvn package
```

### Running Tests

#### Rust Server Tests
```bash
cd rust-grpc-server
cargo test
```

#### Spring Boot Tests
```bash
cd springboot-client
mvn test
```

## Configuration

### Spring Boot Configuration

The application uses the following configuration in `application.properties`:

```properties
# Server Configuration
server.port=8080

# gRPC Client Configuration
grpc.client.demo-service.address=static://localhost:50051
grpc.client.demo-service.enableKeepAlive=true
grpc.client.demo-service.keepAliveWithoutCalls=true
grpc.client.demo-service.maxInboundMessageSize=4194304

# Swagger/OpenAPI Configuration
springdoc.api-docs.path=/api-docs
springdoc.swagger-ui.path=/swagger-ui.html
springdoc.swagger-ui.operationsSorter=method
springdoc.swagger-ui.tagsSorter=alpha
```

### Rust Server Configuration

The Rust server is configured in `src/main.rs`:
- **Port**: 50051
- **Address**: `[::]:50051` (all interfaces)

## Protocol Buffer Definitions

The shared service definition in `proto/service.proto`:

```protobuf
syntax = "proto3";

package demo;

service DemoService {
  rpc SayHello (HelloRequest) returns (HelloResponse);
  rpc GetFibonacci (FibonacciRequest) returns (FibonacciResponse);
}

message HelloRequest {
  string name = 1;
}

message HelloResponse {
  string message = 1;
}

message FibonacciRequest {
  int32 digits = 1;
}

message FibonacciResponse {
  repeated int64 numbers = 1;
}
```

## Technology Stack

### Spring Boot Application
- **Java 17** - Programming language
- **Spring Boot 3.2.0** - Application framework
- **Spring Web** - REST API framework
- **gRPC Spring Boot Starter 2.15.0** - gRPC client integration
- **SpringDoc OpenAPI 2.2.0** - Swagger UI documentation
- **Maven** - Build tool and dependency management

### Rust gRPC Server
- **Rust 1.70+** - Programming language
- **Tonic 0.11** - gRPC framework for Rust
- **Tokio 1.35** - Async runtime
- **Prost 0.12** - Protocol Buffer support
- **Cargo** - Package manager and build tool

## Error Handling

### Input Validation
- **Fibonacci digits**: Must be between 0 and 93 (to prevent integer overflow)
- **Name parameter**: Required for hello endpoint

### Error Responses
All endpoints return standardized error responses:

```json
{
  "success": false,
  "message": "Error description",
  "data": null
}
```

## Monitoring and Logging

### Spring Boot
- Application logs are available in the console
- Health check endpoint: `http://localhost:8080/actuator/health` (if actuator is enabled)

### Rust Server
- Server logs are displayed in the console
- gRPC request/response logging is included

## Troubleshooting

### Common Issues

1. **Port Already in Use**
   - Spring Boot (8080): Change `server.port` in `application.properties`
   - Rust server (50051): Modify the address in `src/main.rs`

2. **gRPC Connection Failed**
   - Ensure the Rust server is running before starting Spring Boot
   - Check that both applications are using the correct ports

3. **Protobuf Generation Issues**
   - Run `mvn clean compile` to regenerate protobuf classes
   - Ensure the `proto` directory is accessible from the Spring Boot project

4. **Build Failures**
   - **Java**: Ensure Java 17+ is installed and `JAVA_HOME` is set
   - **Rust**: Run `rustup update` to ensure latest Rust version
   - **Maven**: Clear Maven cache with `mvn clean`

### Logs and Debugging

Enable debug logging by adding to `application.properties`:
```properties
logging.level.com.example.grpcdemoclient=DEBUG
logging.level.io.grpc=DEBUG
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Ensure all tests pass
6. Submit a pull request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For questions or issues:
1. Check the troubleshooting section above
2. Review the logs for error messages
3. Ensure all prerequisites are installed
4. Verify both services are running on the correct ports
