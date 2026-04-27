# Architecture

**Analysis Date:** 2026-04-07

## Pattern Overview

**Overall:** Layered Architecture with Modular Feature Organization

**Key Characteristics:**
- Frontend: Component-based SPA with dynamic layout system
- Backend: Traditional layered architecture (Controller-Service-Mapper-Entity)
- Clear separation between presentation, business logic, and data layers
- Feature-based module organization for routes and views
- Composition API pattern for Vue 3 components

## Layers

**Presentation Layer (Frontend):**
- Purpose: UI rendering, user interaction, routing
- Location: `/home/magin/petmind-web/src/views/`, `/home/magin/petmind-web/src/components/`, `/home/magin/petmind-web/src/layouts/`
- Contains: Vue components, layouts, pages
- Depends on: Stores, API layer, Router
- Used by: Browser/client

**State Management Layer:**
- Purpose: Global state management, shared data
- Location: `/home/magin/petmind-web/src/stores/`
- Contains: Pinia stores for user, chat state
- Depends on: Types, localStorage
- Used by: Components, Views

**API Layer (Frontend):**
- Purpose: HTTP communication with backend
- Location: `/home/magin/petmind-web/src/api/`
- Contains: Axios instance with interceptors
- Depends on: Axios library
- Used by: Stores, Components

**Routing Layer:**
- Purpose: Navigation, route guards, lazy loading
- Location: `/home/magin/petmind-web/src/router/`
- Contains: Route definitions, navigation guards
- Depends on: Vue Router, Stores
- Used by: App, Browser

**Controller Layer (Backend):**
- Purpose: HTTP request handling, input validation
- Location: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/controller/`
- Contains: REST controllers (e.g., `AuthController.java`)
- Depends on: Services, DTOs
- Used by: HTTP clients

**Service Layer (Backend):**
- Purpose: Business logic, transaction management
- Location: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/service/`
- Contains: Service implementations (e.g., `AuthService.java`)
- Depends on: Mappers, Entities, DTOs, VOs
- Used by: Controllers

**Data Access Layer (Backend):**
- Purpose: Database operations
- Location: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/mapper/`
- Contains: MyBatis-Plus mappers
- Depends on: Entities
- Used by: Services

**Entity Layer (Backend):**
- Purpose: Domain models, database mapping
- Location: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/entity/`
- Contains: JPA entities with MyBatis-Plus annotations
- Depends on: MyBatis-Plus
- Used by: Mappers, Services

## Data Flow

**Authentication Flow:**
1. User submits credentials via `Login.vue` or `Register.vue`
2. `AuthController` receives request, validates DTO
3. `AuthService` processes business logic, calls `UserMapper`
4. `UserMapper` persists/retrieves from PostgreSQL
5. JWT token returned to frontend
6. Token stored in `localStorage` via `user.ts` store
7. Axios interceptor attaches token to subsequent requests

**Chat Flow:**
1. User enters message in `chat/Index.vue`
2. Message added to `chat.ts` store
3. API call to `/api/chat/send` or `/api/chat/sessions/{id}`
4. Backend processes via ChatController (not yet implemented)
5. OpenAI API integration for AI responses
6. Response stored in database, returned to frontend
7. Message list updated in store, UI re-renders

**Page Navigation Flow:**
1. User clicks navigation link
2. Vue Router processes route from `/home/magin/petmind-web/src/router/routes/`
3. Route guard checks `meta.requiresAuth` in `index.ts`
4. If authenticated or public route, lazy-loads component
5. Layout determined by `meta.layout` in `App.vue`
6. Dynamic layout component renders with page content

**State Management Flow:**
1. Component calls store action (e.g., `useUserStore().setToken()`)
2. Store updates reactive state
3. Persisted stores sync to `localStorage`
4. Computed getters provide derived state
5. Components react to state changes automatically

## Key Abstractions

**Dynamic Layout System:**
- Purpose: Flexible page layouts per route
- Examples: `/home/magin/petmind-web/src/layouts/DefaultLayout.vue`, `/home/magin/petmind-web/src/layouts/ChatLayout.vue`
- Pattern: Layout name in route meta, resolved dynamically in `App.vue`

**API Client with Interceptors:**
- Purpose: Centralized HTTP handling
- Location: `/home/magin/petmind-web/src/api/index.ts`
- Pattern: Axios instance with request/response interceptors for auth and error handling

**Unified API Response:**
- Purpose: Consistent API response format
- Location: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/common/Result.java`
- Pattern: Generic wrapper with code, message, data, timestamp

**Base Entity:**
- Purpose: Common audit fields for all entities
- Location: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/entity/BaseEntity.java`
- Pattern: Abstract base class with createTime/updateTime

**DTO/VO Separation:**
- Purpose: Clear input/output contracts
- Location: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/dto/`, `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/vo/`
- Pattern: DTOs for input (validation), VOs for output (serialization)

## Entry Points

**Frontend Application Entry:**
- Location: `/home/magin/petmind-web/src/main.ts`
- Triggers: Browser loads `index.html`
- Responsibilities: Create Vue app, mount Pinia, mount Router, mount to DOM

**Backend Application Entry:**
- Location: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/PetMindApplication.java`
- Triggers: Spring Boot startup
- Responsibilities: Component scan, auto-configuration, start embedded Tomcat

**Router Entry:**
- Location: `/home/magin/petmind-web/src/router/index.ts`
- Triggers: Navigation, initial page load
- Responsibilities: Route matching, guards, lazy loading, scroll behavior

**API Routes Entry:**
- Location: `/home/magin/petmind-web/src/router/routes/index.ts`
- Triggers: Router initialization
- Responsibilities: Aggregate all feature routes into single route array

## Error Handling

**Strategy:** Centralized with interceptors and global error boundaries

**Patterns:**
- Frontend: Axios response interceptor handles 401 redirects in `/home/magin/petmind-web/src/api/index.ts`
- Backend: `Result` wrapper for consistent error responses
- Validation: Jakarta Bean Validation on DTOs with `@Valid`
- Security: Spring Security handles unauthorized access

## Cross-Cutting Concerns

**Logging:**
- Backend: Spring Boot logging with SLF4J
- Configuration: `/home/magin/petmind-web/petmind-server/src/main/resources/application.yml`
- Levels: DEBUG for application, DEBUG for security

**Validation:**
- Backend: Jakarta Bean Validation (`@NotBlank`, `@Pattern`)
- Example: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/dto/auth/RegisterDto.java`

**Authentication:**
- Backend: Spring Security with JWT
- Configuration: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/config/SecurityConfig.java`
- Frontend: Token stored in localStorage, attached via Axios interceptor

**CORS:**
- Backend: Configured in `SecurityConfig.java`
- Allowed origins: `http://localhost:3000`

---

*Architecture analysis: 2026-04-07*
