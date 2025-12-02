# Technology Stack

## Core Technologies

- Java 17
- Spring Boot 3.1.5
- Spring WebFlux (reactive web framework)
- MyBatis-Plus 3.5.7 (persistence layer with enhanced CRUD operations)
- MySQL (database)
- Flyway (database migrations)
- Lombok (code generation)
- Maven (build system)

## Key Libraries

- `spring-boot-starter-webflux` - Reactive web support
- `mybatis-plus-boot-starter` - MyBatis-Plus integration (includes MyBatis)
- `mysql-connector-j` - MySQL driver
- `flyway-core` & `flyway-mysql` - Database versioning
- `reactor-core` - Reactive streams (Mono/Flux)

## Build System

Maven is used for dependency management and building.

### Common Commands

Build the project:

```
mvn clean install
```

Run the application:

```
mvn spring-boot:run
```

Run tests:

```
mvn test
```

Package as JAR:

```
mvn package
```

## Configuration

- Server runs on port 8000
- API base path: `/api`
- Database migrations managed by Flyway in `src/main/resources/db/migration`
- Application config in `src/main/resources/application.yml`
