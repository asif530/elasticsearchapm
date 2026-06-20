# Elasticsearch APM Spring Boot Application

A Spring Boot application demonstrating REST API development with Elasticsearch as the data store and Elastic APM for application performance monitoring and distributed tracing.

## Table of Contents

- [Project Goal](#project-goal)
- [What Was Accomplished](#what-was-accomplished)
- [Understanding Elastic APM](#understanding-elastic-apm)
  - [What is Application Performance Monitoring?](#what-is-application-performance-monitoring)
  - [Elastic APM Architecture](#elastic-apm-architecture)
  - [APM Server](#apm-server)
  - [APM Agents](#apm-agents)
  - [Key Concepts: Traces, Transactions, and Spans](#key-concepts-traces-transactions-and-spans)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [API Endpoints](#api-endpoints)
- [Viewing APM Data in Kibana](#viewing-apm-data-in-kibana)
- [Resources](#resources)

---

## Project Goal

The primary goal of this project is to build a **REST API application** that:

1. **Connects to Elasticsearch** - Uses Elasticsearch as the primary data store for storing and querying product data
2. **Implements APM Tracing** - Integrates Elastic APM to monitor application performance, track request traces, and gain observability into the application's behavior
3. **Provides a Complete Observability Setup** - Demonstrates how to set up a full observability stack with Elasticsearch, Kibana, and APM Server using Docker

---

## What Was Accomplished

### Infrastructure Setup
- Configured **Docker Compose** with Elasticsearch 8.17.0, Kibana 8.17.0, and APM Server 8.17.0
- Replaced complex Fleet Server setup with standalone APM Server for simplicity
- All services run on a shared Docker network for seamless communication

### Application Development
- Built a complete **Spring Boot 3.5.10** application with **Java 21**
- Implemented a **Product** entity with Elasticsearch document mapping
- Created **Spring Data Elasticsearch** repository with custom query methods
- Developed **RESTful API** endpoints for CRUD operations and search functionality
- Integrated **Elastic APM Java Agent** using programmatic attachment
- Implemented **automatic data seeding** on application startup (10 sample products)

### Monitoring & Observability
- Configured APM agent to capture all HTTP requests, database queries, and method executions
- Enabled request/response body capture for debugging
- Set up health endpoints via Spring Boot Actuator

---

## Understanding Elastic APM

### What is Application Performance Monitoring?

**Application Performance Monitoring (APM)** is the practice of tracking and analyzing the performance of software applications. It helps developers and operations teams:

- **Identify bottlenecks** - Find slow database queries, inefficient code paths, or external service delays
- **Debug issues** - Trace the exact path a request takes through your system
- **Monitor health** - Track error rates, response times, and throughput
- **Optimize performance** - Make data-driven decisions about where to improve

In modern microservices architectures, a single user request might travel through dozens of services. Without APM, understanding what happened when something goes wrong becomes nearly impossible.

---

### Elastic APM Architecture

Elastic APM is a free and open application performance monitoring system built on the Elastic Stack (Elasticsearch, Kibana). It consists of four main components:

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│  Your Spring    │     │                 │     │                 │
│  Boot App       │────▶│   APM Server    │────▶│  Elasticsearch  │
│  + APM Agent    │     │   (Port 8200)   │     │  (Port 9200)    │
└─────────────────┘     └─────────────────┘     └─────────────────┘
                                                        │
                                                        ▼
                                                ┌─────────────────┐
                                                │     Kibana      │
                                                │   (Port 5601)   │
                                                │   APM UI        │
                                                └─────────────────┘
```

1. **APM Agents** - Libraries installed in your application that collect performance data
2. **APM Server** - Receives data from agents, processes it, and sends to Elasticsearch
3. **Elasticsearch** - Stores and indexes the APM data
4. **Kibana** - Visualizes the data through the APM UI

---

### APM Server

The **APM Server** is a standalone application written in Go that acts as the central collection point for all APM data.

#### What It Does

- **Receives data** from APM agents via a JSON HTTP API (default port 8200)
- **Validates and processes** incoming events (transactions, spans, errors)
- **Transforms data** into Elasticsearch documents
- **Stores data** in appropriate Elasticsearch indices
- **Handles backpressure** when Elasticsearch is slow or unavailable

#### Why a Separate Server?

You might wonder: "Why not send data directly from the agent to Elasticsearch?" The APM Server exists for several important reasons:

1. **Keeps agents lightweight** - Agents focus on instrumentation, not data processing
2. **Security** - Applications don't need direct Elasticsearch credentials
3. **Data processing** - Server handles batching, validation, and transformation
4. **Compatibility** - Decouples agent versions from Elasticsearch versions
5. **Reliability** - Server can buffer data during Elasticsearch outages

#### Configuration in This Project

```yaml
apm-server:
  image: docker.elastic.co/apm/apm-server:8.17.0
  command: >
    apm-server -e
      -E apm-server.host=0.0.0.0:8200
      -E output.elasticsearch.hosts=["http://elasticsearch:9200"]
```

---

### APM Agents

**APM Agents** are open-source libraries written in the same language as your application. They instrument your code to collect performance data at runtime.

#### How Agents Work

1. **Automatic Instrumentation** - Agents automatically detect and instrument common frameworks, libraries, and APIs
2. **Bytecode Manipulation** (Java) - The Java agent uses JVM capabilities to modify class bytecode at load time
3. **Data Collection** - Captures timing data, errors, metadata, and context
4. **Batching & Sending** - Buffers data briefly, then sends to APM Server

#### Java Agent Specifics

The Elastic APM Java Agent:

- **Auto-instruments** Spring Web MVC, Spring Data, JDBC, HTTP clients, and more
- **Captures** incoming HTTP requests as transactions
- **Records** database queries, external HTTP calls, and method executions as spans
- **Collects** error stack traces and exception details
- **Propagates** trace context across service boundaries

#### Two Ways to Attach the Java Agent

**1. JVM Argument (Traditional)**
```bash
java -javaagent:/path/to/elastic-apm-agent.jar \
     -Delastic.apm.service_name=my-app \
     -Delastic.apm.server_urls=http://localhost:8200 \
     -jar my-application.jar
```

**2. Programmatic Attachment (Used in This Project)**
```java
// Add dependency: co.elastic.apm:apm-agent-attach
import co.elastic.apm.attach.ElasticApmAttacher;

@PostConstruct
public void init() {
    Map<String, String> config = new HashMap<>();
    config.put("server_url", "http://localhost:8200");
    config.put("service_name", "elasticsearchapm");
    ElasticApmAttacher.attach(config);
}
```

The programmatic approach is preferred for Spring Boot because:
- No need to modify JVM arguments
- Configuration can come from `application.yml`
- Easier to enable/disable via properties

---

### Key Concepts: Traces, Transactions, and Spans

Understanding these concepts is crucial for effectively using APM.

#### Traces

A **trace** represents the complete journey of a single request through your entire system. It's the "big picture" view.

```
Trace: User clicks "Buy Now"
├── Frontend: Button click handler
├── API Gateway: Route request
├── Order Service: Create order
│   ├── Database: Insert order record
│   └── Inventory Service: Reserve items
├── Payment Service: Process payment
│   └── External API: Stripe charge
└── Notification Service: Send confirmation email
```

Every trace has a unique **Trace ID** that follows the request across all services.

#### Transactions

A **transaction** is the entry point into a service—typically an incoming HTTP request, a message consumed from a queue, or a scheduled job execution.

- Each service in a trace has one transaction
- Transactions have a **type** (e.g., "request", "message", "scheduled")
- They capture the overall response time and result

#### Spans

A **span** represents a single unit of work within a transaction. Spans are the building blocks that show what actually happened.

Examples of spans:
- Database query: `SELECT * FROM products WHERE id = ?`
- HTTP client call: `GET https://api.stripe.com/charges`
- Method execution: `ProductService.calculateDiscount()`
- Cache lookup: `Redis GET user:123:cart`

#### Parent-Child Relationships

Spans form a tree structure:

```
Transaction: POST /api/orders (500ms total)
├── Span: ProductService.validateOrder() (50ms)
├── Span: SELECT * FROM products (30ms)
├── Span: POST http://payment-service/charge (300ms)  ← Child spans in payment service
│   ├── Span: Validate credit card (20ms)
│   ├── Span: INSERT INTO transactions (15ms)
│   └── Span: POST https://api.stripe.com (250ms)
└── Span: INSERT INTO orders (40ms)
```

#### Context Propagation

For distributed tracing to work across services, trace context must be propagated. This happens via HTTP headers:

```
traceparent: 00-0af7651916cd43dd8448eb211c80319c-b7ad6b7169203331-01
             │  │                                │                  │
             │  │                                │                  └─ Flags
             │  │                                └─ Parent Span ID
             │  └─ Trace ID
             └─ Version
```

When Service A calls Service B, the agent automatically:
1. Adds the `traceparent` header to outgoing requests
2. Service B's agent reads the header and continues the trace
3. All spans share the same Trace ID

---

## Technology Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| Runtime | Java | 21 (LTS) |
| Framework | Spring Boot | 3.5.10 |
| Data Store | Elasticsearch | 8.17.0 |
| APM | Elastic APM Server | 8.17.0 |
| APM Agent | Elastic APM Java Agent | 1.52.0 |
| Visualization | Kibana | 8.17.0 |
| Build Tool | Maven | 3.x |
| Containerization | Docker Compose | 3.x |

---

## Project Structure

```
elasticsearchapm/
├── src/main/java/com/example/elasticsearchapm/
│   ├── ElasticsearchapmApplication.java    # Main application entry
│   ├── config/
│   │   ├── ApmConfig.java                  # APM agent configuration
│   │   └── DataSeeder.java                 # Seeds sample data on startup
│   ├── controller/
│   │   └── ProductController.java          # REST API endpoints
│   ├── model/
│   │   └── Product.java                    # Elasticsearch document entity
│   ├── repository/
│   │   └── ProductRepository.java          # Spring Data ES repository
│   └── service/
│       └── ProductService.java             # Business logic layer
├── src/main/resources/
│   └── application.yml                     # Application configuration
├── docker-compose.yml                      # Infrastructure setup
├── pom.xml                                 # Maven dependencies
├── changelog.md                            # Change history
└── README.md                               # This file
```

---

## Getting Started

### Prerequisites

- **Docker** and **Docker Compose** installed
- **Java 21** or higher
- **Maven 3.x**

### 1. Start the Infrastructure

```bash
# Start Elasticsearch, Kibana, and APM Server
docker-compose up -d

# Verify all services are running
docker-compose ps

# Check logs if needed
docker-compose logs -f
```

Wait for all services to be healthy (this may take 1-2 minutes on first run).

### 2. Verify Services

| Service | URL | Expected Response |
|---------|-----|-------------------|
| Elasticsearch | http://localhost:9200 | JSON with cluster info |
| Kibana | http://localhost:5601 | Kibana UI |
| APM Server | http://localhost:8200 | `{"ok":{"...}}` |

### 3. Run the Application

```bash
# Using Maven
./mvnw spring-boot:run

# Or build and run JAR
./mvnw clean package
java -jar target/elasticsearchapm-0.0.1-SNAPSHOT.jar
```

The application will:
1. Connect to Elasticsearch
2. Attach the APM agent
3. Seed 10 sample products (if database is empty)
4. Start listening on port 8080

### 4. Test the API

```bash
# Get all products
curl http://localhost:8080/api/products

# Search by name
curl "http://localhost:8080/api/products/search?name=MacBook"

# Get by category
curl http://localhost:8080/api/products/category/Electronics

# Create a product
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"New Product","description":"Test","price":99.99,"category":"Test","quantity":10}'
```

---

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/products` | Get all products |
| `GET` | `/api/products/{id}` | Get product by ID |
| `GET` | `/api/products/search?name={name}` | Search products by name |
| `GET` | `/api/products/category/{category}` | Get products by category |
| `GET` | `/api/products/price?min={min}&max={max}` | Get products in price range |
| `POST` | `/api/products` | Create a new product |
| `PUT` | `/api/products/{id}` | Update a product |
| `DELETE` | `/api/products/{id}` | Delete a product |

---

## Viewing APM Data in Kibana

After making some API requests, you can view the traces in Kibana:

1. Open **Kibana** at http://localhost:5601
2. Navigate to **Observability** → **APM** (or search for "APM" in the search bar)
3. Select the **elasticsearchapm** service
4. Explore:
   - **Overview** - Service health, throughput, latency
   - **Transactions** - All tracked transactions with timing
   - **Dependencies** - Service map showing Elasticsearch connections
   - **Errors** - Any captured exceptions
   - **Metrics** - JVM metrics, CPU, memory usage

### What You'll See

For each API request, APM captures:
- **Transaction** - The HTTP request (e.g., `GET /api/products`)
- **Spans** - Elasticsearch queries executed
- **Timing** - Total duration and breakdown by span
- **Metadata** - HTTP headers, response codes, user agent

---

## Resources

### Official Elastic Documentation
- [Elastic APM Overview](https://www.elastic.co/docs/solutions/observability/apm) - Main APM documentation
- [APM Agents Reference](https://www.elastic.co/guide/en/apm/agent/index.html) - All supported language agents
- [Java Agent Setup (Programmatic API)](https://www.elastic.co/guide/en/apm/agent/java/current/setup-attach-api.html) - Self-attach method used in this project
- [Distributed Tracing Guide](https://www.elastic.co/guide/en/observability/8.19/apm-data-model-traces.html) - Traces, transactions, and spans explained

### Tutorials & Guides
- [Monitoring Java Applications with Elastic APM](https://www.elastic.co/blog/monitoring-java-applications-and-getting-started-with-the-elastic-apm-java-agent) - Official Elastic blog tutorial
- [Monitor Spring Boot Apps with Elastic APM](https://learn.microsoft.com/en-us/azure/spring-apps/basic-standard/how-to-elastic-apm-java-agent-monitor) - Microsoft Learn guide
- [Spring Boot Elastic APM Integration (Medium)](https://medium.com/@sece.cosmin/monitor-spring-boot-application-performance-with-elastic-apm-elasticsearch-and-kibana-8d4299cad2be) - Community tutorial

### Distributed Tracing Concepts
- [What is Distributed Tracing? - AWS](https://aws.amazon.com/what-is/distributed-tracing/) - Comprehensive overview
- [Distributed Tracing - Datadog](https://www.datadoghq.com/knowledge-center/distributed-tracing/) - How it works and use cases
- [Traces vs Spans Explained](https://logit.io/blog/post/traces-vs-spans/) - Key differences
- [Spans in Distributed Tracing](https://signoz.io/blog/distributed-tracing-span/) - Deep dive into spans
- [Microservices Pattern: Distributed Tracing](https://microservices.io/patterns/observability/distributed-tracing.html) - Pattern explanation

### Source Code & Examples
- [Elastic APM Java Agent - GitHub](https://github.com/elastic/apm-agent-java) - Official agent repository
- [Spring Boot Elastic APM Example](https://github.com/sandokandias/spring-boot-elastic-apm) - Community example project

---

## License

This project is for educational purposes.

Key Resources Included

- https://www.elastic.co/docs/solutions/observability/apm
- https://www.elastic.co/guide/en/apm/agent/java/current/setup-attach-api.html
- https://www.elastic.co/blog/monitoring-java-applications-and-getting-started-with-the-elastic-apm-java-agent
- https://aws.amazon.com/what-is/distributed-tracing/
- https://www.datadoghq.com/knowledge-center/distributed-tracing/
- https://microservices.io/patterns/observability/distributed-tracing.html         
