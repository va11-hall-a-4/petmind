# Testing Patterns

**Analysis Date:** 2026-04-07

## Overview

**Current State:** No tests implemented in either frontend or backend.

**Test Infrastructure Present:**
- Frontend: Testing dependencies not installed
- Backend: Spring Boot Test starter included in `pom.xml` but no test files exist

---

## Frontend Testing (Vue 3 + TypeScript)

### Current State

**Test Files:** None found

**Test Framework Status:** Not configured

**Missing Dependencies:**
- Vitest or Jest (test runner)
- Vue Test Utils (component testing)
- @vue/test-utils
- jsdom or happy-dom (DOM environment)
- @testing-library/vue (optional, for user-centric testing)

### Recommended Setup

**Install Dependencies:**
```bash
npm install -D vitest @vue/test-utils jsdom @testing-library/vue
```

**Configuration (`vite.config.ts` additions):**
```typescript
/// <reference types="vitest" />
import { defineConfig } from 'vite'

export default defineConfig({
  // ... existing config
  test: {
    environment: 'jsdom',
    globals: true,
    include: ['src/**/*.test.ts', 'src/**/*.spec.ts'],
    coverage: {
      provider: 'v8',
      reporter: ['text', 'json', 'html'],
      exclude: ['node_modules/', 'src/**/*.d.ts'],
    },
  },
})
```

**Scripts to add to `package.json`:**
```json
{
  "scripts": {
    "test": "vitest",
    "test:ui": "vitest --ui",
    "test:coverage": "vitest run --coverage"
  }
}
```

### Recommended Test Structure

**File Organization:**
```
src/
  components/
    layout/
      AppHeader.vue
      AppHeader.spec.ts        # Co-located test
  stores/
    modules/
      chat.ts
      chat.spec.ts             # Co-located test
  views/
    auth/
      Login.vue
      Login.spec.ts            # Co-located test
```

**Naming:**
- Component tests: `{ComponentName}.spec.ts`
- Unit tests: `{module}.spec.ts` or `{function}.test.ts`
- Store tests: `{storeName}.spec.ts`

### Testing Patterns (Recommended)

**Component Testing Pattern:**
```typescript
// AppHeader.spec.ts
import { describe, it, expect, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import AppHeader from './AppHeader.vue'

describe('AppHeader', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('renders login button when not authenticated', () => {
    const wrapper = mount(AppHeader)
    expect(wrapper.find('a[href="/login"]').exists()).toBe(true)
  })

  it('renders user info when authenticated', () => {
    // Mock authenticated state
    const wrapper = mount(AppHeader)
    // Test implementation
  })
})
```

**Store Testing Pattern:**
```typescript
// chat.spec.ts
import { describe, it, expect, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useChatStore } from './chat'

describe('Chat Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('sets mode correctly', () => {
    const store = useChatStore()
    store.setMode('casual')
    expect(store.currentMode).toBe('casual')
  })

  it('clears messages and session', () => {
    const store = useChatStore()
    store.addMessage({ id: '1', role: 'user', content: 'test', timestamp: '' })
    store.clearMessages()
    expect(store.messages).toHaveLength(0)
    expect(store.currentSessionId).toBeNull()
  })
})
```

**API Testing Pattern:**
```typescript
// api.spec.ts
import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import api from './index'

describe('API Client', () => {
  beforeEach(() => {
    localStorage.clear()
  })

  it('adds auth token to requests when available', () => {
    localStorage.setItem('token', 'test-token')
    // Test interceptor behavior
  })

  it('redirects to login on 401 response', () => {
    // Test error interceptor
  })
})
```

### Mocking Guidelines

**What to Mock:**
- API calls (axios)
- LocalStorage
- Router navigation
- External libraries (dayjs, marked, etc.)

**What NOT to Mock:**
- Component props and emits
- Pinia store state (use actual store with test pinia)
- Internal utility functions (test them directly)

**Mock Example:**
```typescript
import { vi } from 'vitest'

// Mock axios
vi.mock('axios', () => ({
  default: {
    create: vi.fn(() => ({
      interceptors: { request: { use: vi.fn() }, response: { use: vi.fn() } },
      get: vi.fn(),
      post: vi.fn(),
    })),
  },
}))

// Mock localStorage
const localStorageMock = {
  getItem: vi.fn(),
  setItem: vi.fn(),
  removeItem: vi.fn(),
}
Object.defineProperty(window, 'localStorage', { value: localStorageMock })
```

### Coverage Targets (Recommended)

**Minimum Thresholds:**
- Statements: 70%
- Branches: 60%
- Functions: 70%
- Lines: 70%

**Priority Areas:**
1. Stores (business logic)
2. API layer (error handling)
3. Utility functions
4. Complex components

---

## Backend Testing (Spring Boot 3 + Java 21)

### Current State

**Test Files:** None found in `/home/magin/petmind-web/petmind-server/src/test`

**Test Dependencies Present:**
- `spring-boot-starter-test` (in pom.xml)
- `spring-security-test` (in pom.xml)

### Test Framework

**Runner:** JUnit 5 (via Spring Boot Test)

**Included Libraries:**
- JUnit Jupiter (JUnit 5)
- Mockito (mocking)
- AssertJ (assertions)
- Spring Boot Test (integration testing)
- Spring Security Test (security testing)

### Recommended Test Structure

**Directory Layout:**
```
src/test/
  java/com/petmind/
    controller/
      AuthControllerTest.java
    service/
      AuthServiceTest.java
    mapper/
      UserMapperTest.java
  resources/
    application-test.yml    # Test configuration
```

**Naming:**
- Unit tests: `{ClassName}Test.java`
- Integration tests: `{ClassName}IntegrationTest.java` or `{ClassName}IT.java`

### Testing Patterns (Recommended)

**Controller Testing Pattern:**
```java
@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Test
    void register_shouldReturnUserVo() throws Exception {
        // Given
        RegisterDto dto = new RegisterDto();
        dto.setPhone("13800138000");
        dto.setPassword("password123");
        dto.setNickname("TestUser");

        UserVo userVo = new UserVo();
        userVo.setPhone("13800138000");
        userVo.setNickname("TestUser");

        when(authService.register(any(RegisterDto.class))).thenReturn(userVo);

        // When & Then
        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.phone").value("13800138000"));
    }
}
```

**Service Testing Pattern:**
```java
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void register_shouldEncodePasswordAndSaveUser() {
        // Given
        RegisterDto dto = new RegisterDto();
        dto.setPhone("13800138000");
        dto.setPassword("password123");
        dto.setNickname("TestUser");

        when(passwordEncoder.encode(any())).thenReturn("encodedPassword");

        // When
        UserVo result = authService.register(dto);

        // Then
        verify(userMapper).insert(any(User.class));
        assertThat(result.getPhone()).isEqualTo("13800138000");
    }
}
```

**Integration Testing Pattern:**
```java
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class AuthIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    void fullRegistrationFlow() throws Exception {
        // Test complete flow from controller to database
    }
}
```

### Mocking Guidelines

**What to Mock:**
- Mappers/Repositories (data layer)
- External services (AI APIs, SMS services)
- Security context

**What NOT to Mock:**
- DTOs and VOs (use real objects)
- Utility classes (test them directly)
- Configuration properties

**Mockito Example:**
```java
@Mock
private UserMapper userMapper;

@BeforeEach
void setUp() {
    when(userMapper.selectById(anyLong())).thenReturn(new User());
}
```

### Test Configuration

**Test Properties (`application-test.yml`):**
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
  
logging:
  level:
    com.petmind: DEBUG
```

### Run Commands

**Maven:**
```bash
# Run all tests
./mvnw test

# Run specific test
./mvnw test -Dtest=AuthControllerTest

# Run with coverage
./mvnw jacoco:report

# Skip tests during build
./mvnw package -DskipTests
```

---

## Testing Gaps & Priorities

### Critical Gaps

1. **No Unit Tests:** Neither frontend nor backend has any unit tests
2. **No Integration Tests:** API contract testing not implemented
3. **No E2E Tests:** No end-to-end user flow testing
4. **No Security Tests:** Authentication/authorization not tested

### Priority Order for Implementation

**Phase 1 - Backend Foundation:**
1. Unit tests for `AuthService` (critical business logic)
2. Unit tests for `Result` class (common response wrapper)
3. Controller tests for `AuthController` (API contracts)

**Phase 2 - Frontend Foundation:**
1. Store tests for `useUserStore` (authentication state)
2. Store tests for `useChatStore` (chat state management)
3. API layer tests for error handling

**Phase 3 - Integration:**
1. Backend integration tests with test database
2. Frontend component tests for critical paths
3. Authentication flow E2E tests

**Phase 4 - Coverage:**
1. Remaining service layer tests
2. Edge case handling
3. Performance/scalability tests

### Test Data Management

**Backend:**
- Use `@Sql` annotations for database setup
- Testcontainers for integration tests
- Factory methods for entity creation

**Frontend:**
- Factory functions for mock data
- MSW (Mock Service Worker) for API mocking
- Fixture files for complex data structures

---

*Testing analysis: 2026-04-07*
