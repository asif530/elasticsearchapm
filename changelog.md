# Changelog

## [0.0.1-SNAPSHOT] - 2026-01-25

### Analysis Findings

#### pom.xml Issues
- Java version set to 25 (non-LTS, uncommon) - changed to 21 (LTS)
- Missing Elastic APM agent dependency for request tracing
- Missing actuator for health checks

#### docker-compose.yml Issues
- Fleet Server approach for APM is complex and requires additional Fleet/Kibana configuration
- APM Server not properly exposed - Fleet Server needs explicit APM integration setup
- Replaced with standalone APM Server for simplicity and reliability

#### Missing Components
- No `application.yml` configuration file
- No Elasticsearch connection configuration
- No APM agent configuration
- No REST controllers, entities, or repositories
- No data seeding mechanism

### Changes Made

#### pom.xml
- Changed Java version from 25 to 21 (LTS)
- Added `co.elastic.apm:apm-agent-attach:1.52.0` for APM tracing
- Added `spring-boot-starter-actuator` for health endpoints

#### docker-compose.yml
- Removed Fleet Server (complex setup for dev environment)
- Added standalone APM Server (docker.elastic.co/apm/apm-server:8.17.0)
- Configured APM Server to connect to Elasticsearch

#### New Files Created
- `src/main/resources/application.yml` - Elasticsearch and APM configuration
- `src/main/java/com/example/elasticsearchapm/model/Product.java` - Elasticsearch document entity
- `src/main/java/com/example/elasticsearchapm/repository/ProductRepository.java` - Spring Data Elasticsearch repository
- `src/main/java/com/example/elasticsearchapm/service/ProductService.java` - Business logic layer
- `src/main/java/com/example/elasticsearchapm/controller/ProductController.java` - REST endpoints
- `src/main/java/com/example/elasticsearchapm/config/ApmConfig.java` - APM agent attachment configuration
- `src/main/java/com/example/elasticsearchapm/config/DataSeeder.java` - Seeds sample data on application startup

#### REST Endpoints
- `GET /api/products` - Get all products
- `GET /api/products/{id}` - Get product by ID
- `GET /api/products/search?name={name}` - Search products by name
- `POST /api/products` - Create a new product
- `PUT /api/products/{id}` - Update a product
- `DELETE /api/products/{id}` - Delete a product

### Bug Fixes

#### Elasticsearch OOM (Exit Code 137)
- **Issue**: Elasticsearch container killed due to Out of Memory
- **Cause**: Default ES heap size too large for available system memory
- **Fix**: Added memory constraints to docker-compose.yml
  - Set `ES_JAVA_OPTS=-Xms512m -Xmx512m` to limit JVM heap
  - Added `mem_limit: 1g` for Elasticsearch container
  - Added `mem_limit: 1g` for Kibana container
  - Added `mem_limit: 512m` for APM Server container
  - Added `ulimits.memlock` for Elasticsearch memory locking
  - Added healthchecks with `service_healthy` conditions for proper startup ordering
