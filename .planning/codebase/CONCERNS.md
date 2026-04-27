# Codebase Concerns

**Analysis Date:** 2026-04-07

## Tech Debt

### Incomplete Authentication Flow
- **Issue:** Backend authentication service has stub implementations
- **Files:**
  - `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/service/AuthService.java` (lines 36-44)
- **Impact:** Login and user profile endpoints return mock data instead of real JWT tokens or user data
- **Fix approach:**
  1. Implement JWT token generation using `jjwt` library (already in pom.xml)
  2. Add token validation filter to SecurityConfig
  3. Implement `getCurrentUser()` to extract user from SecurityContext

### Missing API Integration
- **Issue:** Frontend login, chat, and image recognition have no actual API calls
- **Files:**
  - `/home/magin/petmind-web/src/views/auth/Login.vue` (line 57)
  - `/home/magin/petmind-web/src/views/chat/Index.vue` (line 98)
  - `/home/magin/petmind-web/src/views/recognition/Index.vue` (line 42)
- **Impact:** Core user flows are non-functional; users cannot log in, chat, or upload images
- **Fix approach:**
  1. Implement API methods in `/home/magin/petmind-web/src/api/index.ts`
  2. Connect form submissions to API calls with loading states
  3. Add error handling and user feedback

### JWT Filter Missing from Security Chain
- **Issue:** SecurityConfig has no JWT authentication filter
- **Files:**
  - `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/config/SecurityConfig.java` (lines 44-58)
- **Impact:** Even when JWT tokens are generated, they won't be validated on requests; all authenticated endpoints will fail
- **Fix approach:**
  1. Create `JwtAuthenticationFilter` extending `OncePerRequestFilter`
  2. Add to filter chain before `UsernamePasswordAuthenticationFilter`
  3. Parse and validate JWT from Authorization header

## Known Bugs

### CORS Configuration Hardcoded to Localhost
- **Issue:** CORS only allows `http://localhost:3000`
- **Files:**
  - `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/config/SecurityConfig.java` (line 64)
- **Symptoms:** Production frontend on different domain will be blocked by CORS
- **Trigger:** Deploying frontend to any non-localhost URL
- **Workaround:** None - requires code change

### Chat Mode Switch Loses Unsaved Messages Without Confirmation
- **Issue:** Mode switch confirmation only checks `messages.length > 0` but messages are never persisted to store from input
- **Files:**
  - `/home/magin/petmind-web/src/views/chat/Index.vue` (lines 89-94)
- **Symptoms:** User may lose typed but unsent messages when switching modes
- **Trigger:** Type message without sending, then switch mode

### Missing Register.vue Component
- **Issue:** Route references Register component that does not exist
- **Files:**
  - `/home/magin/petmind-web/src/router/routes/auth.ts` (line 13)
- **Symptoms:** Navigation to `/register` will fail with component not found error

## Security Considerations

### Weak JWT Secret in Development
- **Risk:** Development JWT secret is hardcoded and weak
- **Files:**
  - `/home/magin/petmind-web/petmind-server/src/main/resources/application-dev.yml` (line 20)
- **Current value:** `dev-secret-key-for-testing-only-do-not-use-in-production`
- **Current mitigation:** Marked as development-only
- **Recommendations:**
  1. Ensure production uses strong secret from environment variable
  2. Add validation that production secret is at least 32 characters
  3. Consider using asymmetric keys (RS256) for production

### No Rate Limiting Implementation
- **Risk:** Configuration exists but no actual rate limiting code
- **Files:**
  - `/home/magin/petmind-web/petmind-server/src/main/resources/application.yml` (lines 64-67)
- **Current mitigation:** None - configuration is unused
- **Recommendations:**
  1. Implement rate limiting using Bucket4j or Spring Cloud Gateway
  2. Apply stricter limits to auth endpoints
  3. Add IP-based limiting for anonymous users

### SQL Injection Risk in MyBatis Dynamic Queries
- **Risk:** Dynamic SQL in MyBatis could be vulnerable if not parameterized
- **Files:**
  - `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/mapper/UserMapper.java`
- **Current mitigation:** Using MyBatis Plus which handles parameterization
- **Recommendations:**
  1. Avoid raw SQL in XML mappers
  2. Use LambdaQueryWrapper for all dynamic queries
  3. Add SQL injection scanning to CI pipeline

### No Input Sanitization on Chat Messages
- **Risk:** User input in chat could contain XSS payloads
- **Files:**
  - `/home/magin/petmind-web/src/views/chat/Index.vue`
- **Current mitigation:** None
- **Recommendations:**
  1. Sanitize message content before display
  2. Use DOMPurify (already in dependencies) for message rendering
  3. Escape output in message list rendering

### File Upload No Size/Type Validation on Backend
- **Risk:** Malicious files could be uploaded
- **Files:**
  - `/home/magin/petmind-web/src/views/recognition/Index.vue` (lines 38-44)
- **Current mitigation:** Frontend only validates file type
- **Recommendations:**
  1. Add backend validation for file type and size
  2. Scan uploaded images for malicious content
  3. Store files outside web root

## Performance Bottlenecks

### No Database Connection Pool Tuning for Production
- **Problem:** HikariCP uses default settings in production config
- **Files:**
  - `/home/magin/petmind-web/petmind-server/src/main/resources/application-prod.yml`
- **Cause:** Only `maximum-pool-size` is configured, other Hikari settings use defaults
- **Improvement path:**
  1. Add `connection-timeout`, `idle-timeout`, `max-lifetime`
  2. Set `leak-detection-threshold` for development
  3. Monitor connection pool metrics

### No Caching Strategy Implemented
- **Problem:** Redis is configured but unused
- **Files:**
  - `/home/magin/petmind-web/petmind-server/src/main/resources/application.yml` (lines 24-34)
- **Cause:** No cache annotations or RedisTemplate usage in code
- **Improvement path:**
  1. Add `@Cacheable` for user profiles and pet data
  2. Cache recognition results to reduce API costs
  3. Use Redis for session storage if scaling horizontally

### Chat Messages Stored Without Pagination
- **Problem:** All messages loaded into memory
- **Files:**
  - `/home/magin/petmind-web/src/stores/modules/chat.ts` (line 9)
- **Cause:** Messages array grows unbounded
- **Improvement path:**
  1. Implement virtual scrolling for message list
  2. Load messages in pages (cursor-based pagination)
  3. Limit store to recent N messages

## Fragile Areas

### Font Awesome Dependency Without Fallback
- **Files:**
  - `/home/magin/petmind-web/src/views/home/Index.vue` (line 51-56)
  - `/home/magin/petmind-web/src/components/layout/AppHeader.vue` (line 6)
- **Why fragile:** Icons referenced by class name; if Font Awesome fails to load, UI shows empty squares
- **Safe modification:** Always provide text labels or SVG fallbacks
- **Test coverage:** No visual regression tests

### Hardcoded Mock Data in Views
- **Files:**
  - `/home/magin/petmind-web/src/views/user/Pets.vue` (lines 8-16)
  - `/home/magin/petmind-web/src/views/community/Index.vue` (lines 28-44)
- **Why fragile:** Mixing mock data with real code makes migration error-prone
- **Safe modification:** Extract mock data to separate files, use feature flags
- **Test coverage:** None

### Router Guard Depends on Store Initialization Order
- **Files:**
  - `/home/magin/petmind-web/src/router/index.ts` (lines 16-35)
- **Why fragile:** `useUserStore()` called in beforeEach without ensuring store is initialized
- **Safe modification:** Add store initialization check or use pinia plugin
- **Test coverage:** No route guard tests

### MyBatis Plus Auto-Fill Not Configured
- **Files:**
  - `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/entity/BaseEntity.java` (lines 12-16)
- **Why fragile:** `@TableField(fill = ...)` annotations exist but no MetaObjectHandler is implemented
- **Safe modification:** Create `MyMetaObjectHandler` implementing `MetaObjectHandler` interface
- **Test coverage:** None

## Scaling Limits

### File Upload Size Limit
- **Current capacity:** 10MB per file, 100MB per request
- **Limit:** Large images or batch uploads will fail
- **Scaling path:**
  1. Implement chunked upload for large files
  2. Use signed URLs for direct-to-OSS upload
  3. Add image compression before upload

### WebSocket Not Implemented for Chat
- **Current capacity:** HTTP polling (not implemented)
- **Limit:** Real-time chat requires WebSocket for low latency
- **Scaling path:**
  1. Add Spring WebSocket/STOMP support
  2. Use Redis Pub/Sub for multi-instance message routing
  3. Implement message persistence with acknowledgment

### Single Database Instance
- **Current capacity:** Single PostgreSQL instance
- **Limit:** Read/write bottleneck under high load
- **Scaling path:**
  1. Add read replicas for query-heavy operations
  2. Implement database sharding by user_id
  3. Use CQRS pattern for chat messages

## Dependencies at Risk

### OpenAI Java Library Version
- **Package:** `com.theokanning.openai-gpt3-java:service:0.18.2`
- **Risk:** Version 0.18.2 may not support latest OpenAI API features
- **Impact:** Missing function calling, vision API, or newer models
- **Migration plan:**
  1. Evaluate migration to official OpenAI Java SDK
  2. Or upgrade to latest community version
  3. Abstract AI service interface for provider swapping

### MyBatis Plus 3.5.5 Compatibility
- **Package:** `mybatis-plus-spring-boot3-starter:3.5.5`
- **Risk:** Spring Boot 3.2.x compatibility issues with some MP features
- **Impact:** Potential runtime errors with complex queries
- **Migration plan:**
  1. Monitor for MP 3.5.6+ with Spring Boot 3.2 support
  2. Add integration tests for all mapper methods
  3. Consider JPA as alternative if issues arise

### Fastjson2 Security History
- **Package:** `com.alibaba.fastjson2:fastjson2:2.0.47`
- **Risk:** Fastjson has history of deserialization vulnerabilities
- **Impact:** Remote code execution if vulnerable version used
- **Migration plan:**
  1. Stay updated on security advisories
  2. Consider migrating to Jackson (already in classpath via Spring)
  3. Disable autoType if not needed

## Missing Critical Features

### No Password Reset Flow
- **Problem:** Users cannot recover forgotten passwords
- **Blocks:** User retention and support burden
- **Implementation needed:**
  1. Add email/SMS verification code service
  2. Create password reset token storage (Redis)
  3. Implement reset endpoints and UI

### No Email Verification
- **Problem:** User emails are not verified
- **Blocks:** Password reset via email, notification delivery
- **Implementation needed:**
  1. Add email service integration (SendGrid/AWS SES)
  2. Create verification token flow
  3. Add verification required middleware

### No Image Recognition Service Integration
- **Problem:** Recognition page has no backend integration
- **Blocks:** Core feature of pet breed identification
- **Implementation needed:**
  1. Integrate Baidu AI or Tencent AI API
  2. Create recognition result caching
  3. Add confidence threshold handling

### No Chat History Persistence
- **Problem:** Chat messages exist only in memory
- **Blocks:** Cross-session conversation continuity
- **Implementation needed:**
  1. Persist messages to `chat_messages` table
  2. Load history on session restore
  3. Implement message pagination

## Test Coverage Gaps

### No Unit Tests for Backend
- **What's not tested:** All service layer logic, controllers, mappers
- **Files:**
  - `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/service/AuthService.java`
  - `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/controller/AuthController.java`
- **Risk:** Logic errors in authentication, data corruption
- **Priority:** HIGH

### No Frontend Component Tests
- **What's not tested:** Vue components, store logic, API integration
- **Files:** All `.vue` files in `/home/magin/petmind-web/src/`
- **Risk:** UI regressions, broken user flows
- **Priority:** MEDIUM

### No Integration Tests for Database
- **What's not tested:** MyBatis queries, transaction boundaries
- **Files:** All mapper interfaces
- **Risk:** SQL errors in production, N+1 queries
- **Priority:** HIGH

### No API Contract Tests
- **What's not tested:** Frontend-backend API compatibility
- **Risk:** Deployment mismatches, broken integrations
- **Priority:** MEDIUM

### No Security Tests
- **What's not tested:** Authentication bypass, authorization checks, input validation
- **Risk:** Security vulnerabilities in production
- **Priority:** HIGH

---

*Concerns audit: 2026-04-07*
