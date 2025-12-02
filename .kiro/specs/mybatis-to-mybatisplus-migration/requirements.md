# Requirements Document

## Introduction

This document outlines the requirements for migrating the Spring WebFlux Demo application from MyBatis to MyBatis-Plus. MyBatis-Plus is an enhanced version of MyBatis that provides powerful CRUD operations, code generation, and additional features while maintaining compatibility with MyBatis. The migration aims to simplify data access code, reduce boilerplate, and leverage MyBatis-Plus's built-in features for improved productivity.

## Glossary

- **MyBatis**: A persistence framework that provides custom SQL, stored procedures, and advanced mapping capabilities
- **MyBatis-Plus**: An enhancement to MyBatis that provides CRUD operations without writing SQL, pagination, code generation, and other productivity features
- **BaseMapper**: MyBatis-Plus interface that provides common CRUD methods (insert, update, delete, select) without requiring SQL annotations
- **ServiceImpl**: MyBatis-Plus base service implementation class that wraps BaseMapper operations
- **IService**: MyBatis-Plus service interface that defines standard CRUD operations
- **Reactive Wrapper**: Pattern used to wrap blocking database operations in reactive types (Mono/Flux) for WebFlux compatibility
- **Application**: The Spring WebFlux Demo application being migrated
- **User Entity**: Domain model representing user data in the database

## Requirements

### Requirement 1

**User Story:** As a developer, I want to replace MyBatis dependencies with MyBatis-Plus dependencies, so that I can use MyBatis-Plus features in the application.

#### Acceptance Criteria

1. WHEN the pom.xml is updated THEN the Application SHALL replace mybatis-spring-boot-starter with mybatis-plus-boot-starter dependency
2. WHEN the pom.xml is updated THEN the Application SHALL maintain compatibility with existing Spring Boot 3.2.0 and Java 17
3. WHEN the Application is built THEN the Application SHALL compile successfully with MyBatis-Plus dependencies
4. WHEN the Application starts THEN the Application SHALL initialize MyBatis-Plus without configuration errors

### Requirement 2

**User Story:** As a developer, I want to configure MyBatis-Plus properly, so that it works seamlessly with the existing database schema and Spring WebFlux setup.

#### Acceptance Criteria

1. WHEN MyBatis-Plus is configured THEN the Application SHALL map entity fields to database columns using camelCase to snake_case conversion
2. WHEN MyBatis-Plus is configured THEN the Application SHALL specify the correct mapper package location for component scanning
3. WHEN MyBatis-Plus is configured THEN the Application SHALL maintain compatibility with existing Flyway database migrations
4. WHEN MyBatis-Plus queries execute THEN the Application SHALL log SQL statements for debugging purposes

### Requirement 3

**User Story:** As a developer, I want to update the User entity to work with MyBatis-Plus, so that it can leverage MyBatis-Plus annotations and features.

#### Acceptance Criteria

1. WHEN the User entity is updated THEN the Application SHALL annotate the entity with @TableName to specify the database table
2. WHEN the User entity is updated THEN the Application SHALL annotate the primary key field with @TableId to specify ID generation strategy
3. WHEN the User entity has camelCase fields THEN the Application SHALL rely on automatic camelCase to snake_case conversion without @TableField annotations
4. WHEN the User entity is serialized THEN the Application SHALL maintain all existing field mappings and data types

### Requirement 4

**User Story:** As a developer, I want to migrate UserMapper from MyBatis @Select annotations to MyBatis-Plus BaseMapper, so that I can eliminate manual SQL queries and use built-in CRUD operations.

#### Acceptance Criteria

1. WHEN UserMapper is migrated THEN the Application SHALL extend BaseMapper<User> interface
2. WHEN UserMapper is migrated THEN the Application SHALL remove all @Select annotations and manual SQL queries
3. WHEN UserMapper provides query methods THEN the Application SHALL use MyBatis-Plus QueryWrapper or method naming conventions for custom queries
4. WHEN UserMapper is invoked THEN the Application SHALL return the same data types as the original MyBatis implementation

### Requirement 5

**User Story:** As a developer, I want to update UserService to work with the migrated UserMapper, so that service layer operations continue to function correctly with reactive wrappers.

#### Acceptance Criteria

1. WHEN UserService methods are updated THEN the Application SHALL maintain reactive return types (Mono and Flux)
2. WHEN UserService calls mapper methods THEN the Application SHALL wrap blocking MyBatis-Plus calls using Mono.defer and Schedulers.boundedElastic
3. WHEN UserService handles errors THEN the Application SHALL log exceptions and return Mono.error for proper reactive error handling
4. WHEN UserService queries by custom fields THEN the Application SHALL use MyBatis-Plus QueryWrapper for dynamic query construction

### Requirement 6

**User Story:** As a developer, I want to verify that all existing API endpoints work correctly after migration, so that I can ensure backward compatibility.

#### Acceptance Criteria

1. WHEN the migration is complete THEN the Application SHALL support all existing REST endpoints without API changes
2. WHEN API endpoints are called THEN the Application SHALL return the same response structure as before migration
3. WHEN the Application handles requests THEN the Application SHALL maintain the same reactive behavior and thread management
4. WHEN database queries execute THEN the Application SHALL return correct data matching the original MyBatis implementation

### Requirement 7

**User Story:** As a developer, I want to update project documentation, so that it reflects the new MyBatis-Plus implementation.

#### Acceptance Criteria

1. WHEN documentation is updated THEN the Application SHALL reflect MyBatis-Plus in the technology stack description
2. WHEN documentation describes the mapper layer THEN the Application SHALL explain BaseMapper usage instead of @Select annotations
3. WHEN documentation describes dependencies THEN the Application SHALL list mybatis-plus-boot-starter instead of mybatis-spring-boot-starter
4. WHEN documentation describes configuration THEN the Application SHALL include MyBatis-Plus specific settings
