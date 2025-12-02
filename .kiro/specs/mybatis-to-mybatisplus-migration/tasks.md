# Implementation Plan

- [x] 1. Update Maven dependencies in pom.xml
  - Replace mybatis-spring-boot-starter with mybatis-plus-boot-starter (version 3.5.5)
  - Verify no dependency conflicts exist
  - _Requirements: 1.1, 1.2_

- [x] 2. Add MyBatis-Plus configuration to application.yml
  - Configure mapper-locations and type-aliases-package
  - Enable map-underscore-to-camel-case for automatic field mapping
  - Configure SQL logging for debugging
  - Set id-type to AUTO for auto-increment primary keys
  - _Requirements: 2.1, 2.2, 2.4_

- [x] 3. Update User entity with MyBatis-Plus annotations
  - Add @TableName("user") annotation to User class
  - Add @TableId(value = "id", type = IdType.AUTO) to id field
  - Remove any unnecessary @TableField annotations (rely on automatic camelCase to snake_case conversion)
  - Verify all imports are correct (com.baomidou.mybatisplus.annotation.*)
  - _Requirements: 3.1, 3.2, 3.3_

- [ ]* 3.1 Write property test for entity field mapping
  - **Property 1: Field name mapping consistency**
  - **Validates: Requirements 2.1**

- [ ]* 3.2 Write property test for entity serialization round-trip
  - **Property 9: Entity serialization round-trip**
  - **Validates: Requirements 3.4**

- [x] 4. Migrate UserMapper to MyBatis-Plus BaseMapper
  - Change UserMapper to extend BaseMapper<User>
  - Remove all @Select annotations and manual SQL queries
  - Implement custom query methods (selectByUsername, selectByEmail, selectByPhone) using QueryWrapper
  - Add default methods for custom queries in the interface
  - _Requirements: 4.1, 4.2, 4.3_

- [ ]* 4.1 Write property test for mapper return types
  - **Property 2: Mapper method return type preservation**
  - **Validates: Requirements 4.4**

- [x] 5. Update UserServiceImpl to use MyBatis-Plus mapper methods
  - Update getUserById to use userMapper.selectById()
  - Update getAllUsers to use userMapper.selectList(null)
  - Update getUserByUsername to use userMapper.selectByUsername()
  - Update getUserByEmail to use userMapper.selectByEmail()
  - Update getUserByPhone to use userMapper.selectByPhone()
  - Maintain reactive wrappers (Mono.defer, Schedulers.boundedElastic)
  - Ensure error handling and logging remain consistent
  - _Requirements: 5.1, 5.2, 5.3, 5.4_

- [ ]* 5.1 Write property test for service reactive types
  - **Property 3: Service reactive type preservation**
  - **Validates: Requirements 5.1**

- [ ]* 5.2 Write property test for service reactive wrapper pattern
  - **Property 4: Service reactive wrapper pattern**
  - **Validates: Requirements 5.2**

- [ ]* 5.3 Write property test for service error handling
  - **Property 5: Service error handling consistency**
  - **Validates: Requirements 5.3**

- [x] 6. Checkpoint - Verify application builds and starts
  - Run mvn clean install to verify compilation
  - Start the application and verify MyBatis-Plus initializes without errors
  - Check logs for any configuration warnings or errors
  - Ensure all tests pass, ask the user if questions arise.
  - _Requirements: 1.3, 1.4, 2.3_

- [ ]* 7. Write integration tests for API endpoints
  - Test all existing REST endpoints return correct responses
  - Verify response structure matches original implementation
  - Test error scenarios (not found, invalid input)
  - _Requirements: 6.1, 6.2_

- [ ]* 7.1 Write property test for API endpoint preservation
  - **Property 6: API endpoint preservation**
  - **Validates: Requirements 6.1**

- [ ]* 7.2 Write property test for API response structure
  - **Property 7: API response structure consistency**
  - **Validates: Requirements 6.2**

- [ ]* 7.3 Write property test for data retrieval correctness
  - **Property 8: Data retrieval correctness**
  - **Validates: Requirements 6.4**

- [x] 8. Update project documentation
  - Update .kiro/steering/tech.md to reflect MyBatis-Plus
  - Update .kiro/steering/structure.md to describe BaseMapper usage
  - Update mapper layer description to explain QueryWrapper
  - Remove references to @Select annotations
  - _Requirements: 7.1, 7.2, 7.3, 7.4_

- [x] 9. Final checkpoint - Comprehensive verification
  - Run all tests (unit, integration, property-based)
  - Manually test all API endpoints using curl or Postman
  - Verify database queries return correct data
  - Check application logs for any warnings
  - Confirm reactive behavior is maintained
  - Ensure all tests pass, ask the user if questions arise.
  - _Requirements: 6.1, 6.2, 6.3, 6.4_
