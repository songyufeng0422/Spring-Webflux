# Project Structure

## Package Organization

Base package: `com.example.springwebfluxdemo`

```
src/main/java/com/example/springwebfluxdemo/
├── controller/          # REST controllers (reactive endpoints)
├── service/             # Service layer interfaces
│   └── impl/           # Service implementations
├── entity/             # Domain models / POJOs with MyBatis-Plus annotations
├── mapper/             # MyBatis-Plus mapper interfaces (extend BaseMapper)
└── SpringWebfluxDemoApplication.java  # Main application entry point
```

## Layer Responsibilities

### Controller Layer

- Handles HTTP requests/responses
- Returns reactive types (Mono/Flux)
- Uses `@RestController` and `@GetMapping` annotations
- Injects services via `@Autowired`

### Service Layer

- Business logic
- Interface defines contracts with reactive return types (Mono/Flux)
- Implementation wraps blocking MyBatis-Plus calls using `Mono.defer()` and `Schedulers.boundedElastic()`
- Uses `@Service` annotation and Lombok's `@Slf4j` for logging

### Mapper Layer

- Data access using MyBatis-Plus
- Annotated with `@Mapper`
- Extends `BaseMapper<T>` interface for built-in CRUD operations
- Uses `QueryWrapper` for custom dynamic queries
- Returns blocking types (POJOs, Lists)
- No SQL annotations needed for standard CRUD operations

### Entity Layer

- Domain models using Lombok's `@Data` annotation
- Uses MyBatis-Plus annotations: `@TableName` for table mapping, `@TableId` for primary key
- Automatic snake_case to camelCase field mapping (no `@TableField` needed for standard fields)
- Maps to database tables with snake_case to camelCase conversion

## Resources Structure

```
src/main/resources/
├── application.yml           # Application configuration
├── db/migration/            # Flyway migration scripts
│   ├── V1__*.sql           # Initial schema
│   └── V2__*.sql           # Data seeding
└── mapper/                  # MyBatis XML mappers (if needed)
```

## Architecture Pattern

Layered architecture with reactive wrapper pattern:

- Controllers expose reactive APIs
- Services wrap blocking database calls in reactive streams
- MyBatis-Plus mappers provide built-in CRUD operations via BaseMapper interface
- Custom queries use QueryWrapper for dynamic query construction
- Thread management via `Schedulers.boundedElastic()` prevents blocking event loop

## Naming Conventions

- Classes: PascalCase
- Methods: camelCase
- Packages: lowercase
- Database tables: snake_case
- Java fields: camelCase (auto-mapped from snake_case)
