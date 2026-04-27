# Coding Conventions

**Analysis Date:** 2026-04-07

## Frontend (Vue 3 + TypeScript)

### Naming Patterns

**Files:**
- Vue components: PascalCase (e.g., `AppHeader.vue`, `DefaultLayout.vue`)
- TypeScript files: camelCase (e.g., `chat.ts`, `user.ts`)
- Route files: camelCase matching feature (e.g., `auth.ts`, `home.ts`)
- Store modules: camelCase (e.g., `chat.ts`, `user.ts`)

**Components:**
- Component names: PascalCase (e.g., `AppHeader`, `DefaultLayout`)
- Layout components: Suffix with `Layout` (e.g., `DefaultLayout`, `ChatLayout`)
- View components: Stored in `views/{feature}/Index.vue` or descriptive name

**Variables & Functions:**
- Local variables: camelCase (e.g., `inputMessage`, `currentMode`)
- Reactive refs: camelCase with descriptive names (e.g., `const inputMessage = ref('')`)
- Functions: camelCase, action verbs (e.g., `switchMode`, `sendMessage`, `handleLogin`)
- Store composables: Prefix with `use` (e.g., `useChatStore`, `useUserStore`)

**Types:**
- Interfaces: PascalCase (e.g., `ChatMessage`, `UserInfo`, `Pet`)
- Type aliases: PascalCase (e.g., `ChatMode`)
- Enum-like unions: PascalCase for type, single quotes for values (e.g., `type ChatMode = 'medical' | 'casual'`)

### Code Style

**Formatting:**
- Tool: Prettier (configured via ESLint)
- Indent: 2 spaces
- Single quotes for strings
- Semicolons: required
- Trailing commas: used

**Linting:**
- ESLint with TypeScript support (`@typescript-eslint`)
- Vue-specific rules (`eslint-plugin-vue`)
- Prettier integration (`eslint-plugin-prettier`, `eslint-config-prettier`)
- Run via: `npm run lint` (auto-fix enabled)

**Vue-specific Conventions:**
- Always use `<script setup lang="ts">` syntax
- Template: 2-space indentation
- Component imports: Explicit in `<script setup>` (not auto-imported for layouts)
- Props/Emits: Define with TypeScript interfaces where applicable

### Import Organization

**Order:**
1. Vue core imports (`vue`, `vue-router`, `pinia`)
2. Third-party libraries (`axios`, `dayjs`, etc.)
3. Internal aliases (`@/stores/*`, `@/types/*`, `@/api`)
4. Relative imports (avoid where possible)

**Path Aliases:**
- `@/*` maps to `src/*`
- `~/*` maps to `src/*` (alternative alias)

**Auto-imports:**
- Vue Composition API functions auto-imported via `unplugin-auto-import`
- Components auto-imported via `unplugin-vue-components`
- TypeScript declarations generated to `auto-imports.d.ts` and `components.d.ts`

### Error Handling

**Patterns:**
- API errors handled in axios interceptors (`/home/magin/petmind-web/src/api/index.ts`)
- 401 responses trigger logout and redirect to login
- Use `Promise.reject(error)` for error propagation
- Console logging for development (TODO comments mark incomplete error handling)

**Example from `/home/magin/petmind-web/src/api/index.ts`:**
```typescript
api.interceptors.response.use(
  (response) => response.data,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)
```

### State Management

**Pattern:** Pinia with Composition API style

**Store Structure:**
```typescript
export const useXxxStore = defineStore('xxx', () => {
  // State - use ref()
  const currentMode = ref<ChatMode>('medical')
  
  // Getters - use computed()
  const isLoggedIn = computed(() => !!token.value)
  
  // Actions - plain functions
  const setMode = (mode: ChatMode) => {
    currentMode.value = mode
  }
  
  return { currentMode, isLoggedIn, setMode }
})
```

**File Location:** `/home/magin/petmind-web/src/stores/modules/{feature}.ts`

### Styling Conventions

**CSS Framework:** Tailwind CSS with custom configuration

**Organization:**
- Utility classes preferred over custom CSS
- Custom components defined in `@layer components` in `/home/magin/petmind-web/src/assets/css/tailwind.css`
- SCSS variables in `/home/magin/petmind-web/src/assets/css/vars.scss`
- Animation keyframes in `/home/magin/petmind-web/src/assets/css/animations.scss`

**Naming:**
- Custom utility classes: kebab-case (e.g., `btn-primary`, `input-field`, `card-hover`)
- Color names: semantic (e.g., `primary`, `dark-gray`, `medium-gray`)

**Common Component Classes:**
- `.btn-primary` - Primary action button
- `.btn-secondary` - Secondary action button
- `.card` - Card container
- `.card-hover` - Card with hover lift effect
- `.input-field` - Form input styling
- `.page-container` - Page wrapper

### Comments

**Language:** Chinese (Simplified) for all comments

**Patterns:**
- TODO comments mark incomplete implementation
- Section headers for template organization (e.g., `<!-- 顶部栏 -->`)
- Minimal inline comments - prefer self-documenting code

### Function Design

**Size:** Small, focused functions (typically under 20 lines)

**Parameters:**
- Destructure objects when multiple parameters
- Use TypeScript interfaces for parameter objects

**Return Values:**
- Explicit return types on exported functions
- Void returns for actions/mutations

### Module Design

**Exports:**
- Named exports for stores and utilities
- Barrel files for type aggregation (`/home/magin/petmind-web/src/types/index.ts`)

**File Structure per Feature:**
```
src/
  views/{feature}/Index.vue    # Main view
  stores/modules/{feature}.ts  # State management
  types/{feature}.ts           # TypeScript definitions
  router/routes/{feature}.ts   # Route definitions
```

---

## Backend (Spring Boot 3 + Java 21)

### Naming Patterns

**Files:**
- Java classes: PascalCase matching purpose (e.g., `AuthController`, `UserService`)
- Package structure: `com.petmind.{layer}`

**Classes:**
- Controllers: Suffix with `Controller` (e.g., `AuthController`)
- Services: Suffix with `Service` (e.g., `AuthService`)
- Entities: Plain noun (e.g., `User`, `Pet`)
- DTOs: Suffix with `Dto` (e.g., `LoginDto`, `RegisterDto`)
- VOs: Suffix with `Vo` (e.g., `UserVo`)
- Mappers: Suffix with `Mapper` (e.g., `UserMapper`)

**Variables & Methods:**
- camelCase for all variables and methods
- Private fields: camelCase (Lombok generates getters/setters)
- Method names: verb-noun pattern (e.g., `register`, `login`, `getCurrentUser`)

### Code Style

**Formatting:**
- 4-space indentation
- Opening brace on same line
- Lombok annotations for boilerplate reduction (`@Data`, `@RequiredArgsConstructor`)

**Imports:**
- Static imports for common utilities
- Organized by: Java core, Spring, third-party, project internal

### Architecture Patterns

**Layer Structure:**
```
com.petmind/
  controller/    # REST endpoints
  service/       # Business logic
  mapper/        # Data access (MyBatis-Plus)
  entity/        # Database entities
  dto/           # Request/response DTOs
  vo/            # View objects
  common/        # Shared utilities (Result, etc.)
  config/        # Configuration classes
  security/      # Security components
```

**Dependency Injection:**
- Constructor injection via Lombok `@RequiredArgsConstructor`
- Final fields for dependencies

### Error Handling

**Pattern:** Unified response wrapper (`/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/common/Result.java`)

**Result Structure:**
```java
{
  "code": 200,
  "message": "success",
  "data": { ... },
  "timestamp": 1234567890
}
```

**Usage:**
- Success: `Result.success(data)` or `Result.success()`
- Error: `Result.error(code, message)` or `Result.error(message)` (defaults to 500)

**Validation:**
- Jakarta Bean Validation on DTOs (`@NotBlank`, `@Pattern`)
- Validation annotations with Chinese error messages

### API Conventions

**REST Endpoints:**
- Base path: `/api` (configured in proxy)
- Auth endpoints: `/auth/*`
- HTTP methods: POST for actions, GET for retrieval

**Request/Response:**
- JSON content type
- Request body validated with `@Valid`
- Token-based authentication (JWT planned)

### Comments

**Language:** Chinese (Simplified) for TODOs and business logic

---

## Cross-Cutting Conventions

### TODO Markers

**Pattern:** `// TODO: 描述` for incomplete implementation

**Locations with TODOs:**
- `/home/magin/petmind-web/src/views/chat/Index.vue:98` - Send message logic
- `/home/magin/petmind-web/src/views/auth/Login.vue:57` - Login implementation
- `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/service/AuthService.java:37-38` - JWT token generation
- `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/service/AuthService.java:41-43` - Current user retrieval

### Environment Configuration

**Frontend:**
- Environment variables prefixed with `VITE_`
- Default API base URL: `/api` (proxied to localhost:8080 in dev)

**Backend:**
- Standard Spring Boot application.properties/yaml
- Database: PostgreSQL
- Redis for caching/sessions

---

*Convention analysis: 2026-04-07*
