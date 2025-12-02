# Design Document: MyBatis to MyBatis-Plus Migration

## Overview

This design document outlines the technical approach for migrating the Spring WebFlux Demo application from MyBatis to MyBatis-Plus. The migration will replace manual SQL annotations with MyBatis-Plus's BaseMapper interface, which provides built-in CRUD operations and query builders. The reactive wrapper pattern using Mono.defer() and Schedulers.boundedElastic() will be maintained to ensure compatibility with Spring WebFlux.

The migration is designed to be minimally invasive, preserving the existing layered architecture (Controller → Service → Mapper → Entity) while simplifying the data access layer. All existing API endpoints will continue to function without changes.

## Architecture

The application maintains its existing layered architecture with reactive wrappers:

```
Controller Layer (Reactive)
    ↓
Service Layer (Reactive Wrapper)
    ↓
Mapper Layer (MyBatis-Plus BaseMapper - Blocking)
    ↓
Database (MySQL)
```

Key architectural decisions:

1. **Dependency Update**: Replace `mybatis-spring-boot-starter` with `mybatis-plus-boot-starter` in pom.xml
2. **Mapper Simplification**: UserMapper extends BaseMapper<User> instead of using @Select annotations
3. **Service Layer Unchanged**: Reactive wrapper pattern remains the same, only mapper method calls are updated
4. **Entity Enhancement**: Add MyBatis-Plus annotations (@TableName, @TableId) to User entity - no @TableField needed for camelCase fields
5. **Configuration**: Add MyBatis-Plus configuration in application.yml for field mapping and logging

## Components and Interfaces

### 1. Dependency Configuration (pom.xml)

**Changes:**

- Remove: `mybatis-spring-boot-starter` (version 3.0.3)
- Add: `mybatis-plus-boot-starter` (version 3.5.5)

MyBatis-Plus includes MyBatis as a transitive dependency, so no additional MyBatis dependency is needed.

### 2. Application Configuration (application.yml)

**New MyBatis-Plus Configuration:**

```yaml
mybatis-plus:
  mapper-locations: classpath:mapper/**/*.xml
  type-aliases-package: com.example.springwebfluxdemo.entity
  configuration:
    map-underscore-to-camel-case: true
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: auto
      table-prefix: ""
```

### 3. User Entity

**Current Implementation:**

```java
@Data
public class User {
    private Long id;
    private String username;
    // ... other fields
}
```

**Migrated Implementation:**

```java
@Data
@TableName("user")
public class User {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String username;
    private String password;
    private String email;
    private String phone;
    private String nickname;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**Annotations:**

- `@TableName("user")`: Maps entity to database table
- `@TableId(value = "id", type = IdType.AUTO)`: Specifies auto-increment primary key with auto-generation strategy
- **No @TableField needed**: MyBatis-Plus automatically converts camelCase field names to snake_case column names (e.g., `createdAt` → `created_at`) when `map-underscore-to-camel-case: true` is configured

### 4. UserMapper Interface

**Current Implementation:**

```java
@Mapper
public interface UserMapper {
    @Select("SELECT * FROM user WHERE id = #{id}")
    User selectById(Long id);

    @Select("SELECT * FROM user")
    List<User> selectAll();

    // ... other @Select methods
}
```

**Migrated Implementation:**

```java
@Mapper
public interface UserMapper extends BaseMapper<User> {
    // BaseMapper provides:
    // - selectById(Serializable id)
    // - selectList(Wrapper<User> queryWrapper)
    // - insert(User entity)
    // - updateById(User entity)
    // - deleteById(Serializable id)
    // ... and many more

    // Custom queries using default methods:
    default User selectByUsername(String username) {
        return selectOne(new QueryWrapper<User>().eq("username", username));
    }

    default User selectByEmail(String email) {
        return selectOne(new QueryWrapper<User>().eq("email", email));
    }

    default User selectByPhone(String phone) {
        return selectOne(new QueryWrapper<User>().eq("phone", phone));
    }
}
```

**Key Changes:**

- Extends `BaseMapper<User>` to inherit CRUD methods
- Remove all @Select annotations
- Use QueryWrapper for custom queries (username, email, phone lookups)
- selectAll() becomes selectList(null) or selectList(new QueryWrapper<>())

### 5. UserService Implementation

**Service Layer Changes:**

The service layer maintains its reactive wrapper pattern but updates mapper method calls:

```java
@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public Mono<User> getUserById(Long id) {
        return Mono.defer(() -> {
            try {
                User user = userMapper.selectById(id); // BaseMapper method
                return Mono.justOrEmpty(user);
            } catch (Exception e) {
                log.error("Error getting user by id: {}", id, e);
                return Mono.error(e);
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Override
    public Flux<User> getAllUsers() {
        return Mono.defer(() -> {
            try {
                List<User> users = userMapper.selectList(null); // BaseMapper method
                return Mono.just(users);
            } catch (Exception e) {
                log.error("Error getting all users", e);
                return Mono.error(e);
            }
        }).flatMapMany(Flux::fromIterable)
          .subscribeOn(Schedulers.boundedElastic());
    }

    // Custom query methods use QueryWrapper
    @Override
    public Mono<User> getUserByUsername(String username) {
        return Mono.defer(() -> {
            try {
                User user = userMapper.selectByUsername(username);
                return Mono.justOrEmpty(user);
            } catch (Exception e) {
                log.error("Error getting user by username: {}", username, e);
                return Mono.error(e);
            }
        }).subscribeOn(Schedulers.boundedElastic());
    }
}
```

**Key Points:**

- Mapper method calls updated to use BaseMapper methods
- Reactive wrapper pattern unchanged
- Error handling remains the same
- Thread management via Schedulers.boundedElastic() preserved

## Data Models

### User Entity Structure

```java
@Data
@TableName("user")
public class User {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String username;
    private String password;
    private String email;
    private String phone;
    private String nickname;
    private String avatar;
    private Integer gender;
    private LocalDate birthday;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

**Field Mappings:**

- All fields map to snake_case database columns automatically
- MyBatis-Plus converts camelCase to snake_case when `map-underscore-to-camel-case: true` is configured
- No @TableField annotations needed for standard camelCase fields
- Only @TableName and @TableId annotations are required

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: Field name mapping consistency

*For any* camelCase field name in the User entity, MyBatis-Plus should map it to the corresponding snake_case database column name (e.g., `createdAt` → `created_at`, `updatedAt` → `updated_at`)
**Validates: Requirements 2.1**

### Property 2: Mapper method return type preservation

*For any* mapper method, the return type after migration should match the return type of the original MyBatis implementation
**Validates: Requirements 4.4**

### Property 3: Service reactive type preservation

*For any* service method, the return type should be either Mono or Flux after migration
**Validates: Requirements 5.1**

### Property 4: Service reactive wrapper pattern

*For any* service method that calls a mapper, the blocking call should be wrapped using Mono.defer() and executed on Schedulers.boundedElastic()
**Validates: Requirements 5.2**

### Property 5: Service error handling consistency

*For any* exception thrown by a mapper method, the service should log the exception and return Mono.error()
**Validates: Requirements 5.3**

### Property 6: API endpoint preservation

*For any* REST endpoint that existed before migration, it should remain accessible with the same HTTP method and path
**Validates: Requirements 6.1**

### Property 7: API response structure consistency

*For any* API endpoint with given input parameters, the response structure (JSON schema) should match the original implementation
**Validates: Requirements 6.2**

### Property 8: Data retrieval correctness

*For any* database query, the results returned after migration should match the results that would be returned by the original MyBatis implementation
**Validates: Requirements 6.4**

### Property 9: Entity serialization round-trip

*For any* User object, saving it to the database and then retrieving it should preserve all field values
**Validates: Requirements 3.4**

## Error Handling

The migration maintains the existing error handling strategy:

1. **Mapper Layer**: MyBatis-Plus throws standard exceptions (e.g., `DataAccessException`) for database errors
2. **Service Layer**: Catches all exceptions, logs them using SLF4J, and converts to `Mono.error()` for reactive error propagation
3. **Controller Layer**: Spring WebFlux handles reactive errors and returns appropriate HTTP status codes

**Error Scenarios:**

- Database connection failures → 500 Internal Server Error
- Invalid query parameters → Logged and propagated as Mono.error
- Entity not found → Returns empty Mono (Mono.empty())
- Constraint violations → Logged and propagated as Mono.error

## Testing Strategy

### Unit Testing

Unit tests will verify:

- Entity annotations are correctly applied (@TableName, @TableId)
- Mapper extends BaseMapper<User> interface
- Service methods maintain reactive wrappers
- Custom query methods use QueryWrapper correctly

**Test Framework**: JUnit 5 with Spring Boot Test

**Example Unit Test:**

```java
@SpringBootTest
class UserMapperTest {

    @Autowired
    private UserMapper userMapper;

    @Test
    void testSelectById() {
        User user = userMapper.selectById(1L);
        assertNotNull(user);
        assertEquals(1L, user.getId());
    }

    @Test
    void testSelectByUsername() {
        User user = userMapper.selectByUsername("testuser");
        assertNotNull(user);
        assertEquals("testuser", user.getUsername());
    }
}
```

### Integration Testing

Integration tests will verify:

- Application starts successfully with MyBatis-Plus configuration
- Database migrations work with MyBatis-Plus
- All REST endpoints return correct responses
- Reactive behavior is maintained

**Test Framework**: Spring Boot Test with WebTestClient

**Example Integration Test:**

```java
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class UserControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void testGetUserById() {
        webTestClient.get()
            .uri("/api/users/1")
            .exchange()
            .expectStatus().isOk()
            .expectBody(User.class)
            .value(user -> {
                assertEquals(1L, user.getId());
                assertNotNull(user.getUsername());
            });
    }
}
```

### Property-Based Testing

Property-based tests will verify universal properties using a PBT library.

**Test Framework**: jqwik (Java property-based testing library)

**Example Property Test:**

```java
@Property
void fieldNameMappingConsistency(@ForAll @AlphaChars @StringLength(min = 5, max = 20) String camelCaseField) {
    // Property 1: Verify camelCase to snake_case conversion
    String snakeCase = convertToSnakeCase(camelCaseField);
    assertTrue(snakeCase.matches("^[a-z][a-z0-9_]*$"));
}

@Property
void entityRoundTripPreservesData(@ForAll("validUsers") User user) {
    // Property 9: Save and retrieve should preserve all fields
    userMapper.insert(user);
    User retrieved = userMapper.selectById(user.getId());
    assertEquals(user, retrieved);
}
```

**Property Test Configuration:**

- Minimum 100 iterations per property test
- Each property test tagged with comment referencing design document property number
- Custom generators for User entities with valid data

## Migration Checklist

1. ✓ Update pom.xml dependencies
2. ✓ Add MyBatis-Plus configuration to application.yml
3. ✓ Update User entity with @TableName and @TableId annotations
4. ✓ Migrate UserMapper to extend BaseMapper<User>
5. ✓ Update UserService to use new mapper methods
6. ✓ Verify all tests pass
7. ✓ Update documentation (tech.md, structure.md)
8. ✓ Test all API endpoints manually
9. ✓ Verify application starts without errors
10. ✓ Confirm database queries return correct results

## Rollback Plan

If issues arise during migration:

1. **Immediate Rollback**: Revert pom.xml to use mybatis-spring-boot-starter
2. **Code Rollback**: Restore original UserMapper with @Select annotations
3. **Entity Rollback**: Remove MyBatis-Plus annotations from User entity
4. **Configuration Rollback**: Remove mybatis-plus configuration from application.yml

The migration is designed to be reversible at any stage without data loss, as database schema remains unchanged.
