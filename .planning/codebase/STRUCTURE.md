# Codebase Structure

**Analysis Date:** 2026-04-07

## Directory Layout

```
/home/magin/petmind-web/
├── src/                          # Frontend source code
│   ├── api/                      # API client configuration
│   │   └── index.ts              # Axios instance with interceptors
│   ├── assets/                   # Static assets
│   │   └── css/                  # Global styles
│   │       ├── animations.scss   # Animation keyframes
│   │       ├── tailwind.css      # Tailwind directives + components
│   │       └── vars.scss         # SCSS variables
│   ├── components/               # Vue components
│   │   └── layout/               # Layout components
│   │       ├── AppFooter.vue     # Footer component
│   │       ├── AppHeader.vue     # Header with navigation
│   │       └── MobileNav.vue     # Mobile bottom navigation
│   ├── layouts/                  # Page layout templates
│   │   ├── AuthLayout.vue        # Login/register layout
│   │   ├── BlankLayout.vue       # Minimal layout
│   │   ├── ChatLayout.vue        # Immersive chat layout
│   │   └── DefaultLayout.vue     # Standard layout with header/footer
│   ├── router/                   # Vue Router configuration
│   │   ├── index.ts              # Router instance + guards
│   │   └── routes/               # Route definitions by feature
│   │       ├── auth.ts           # Auth routes (login/register)
│   │       ├── chat.ts           # Chat routes
│   │       ├── community.ts      # Community routes
│   │       ├── home.ts           # Home route
│   │       ├── index.ts          # Route aggregation
│   │       ├── recognition.ts    # Recognition routes
│   │       └── user.ts           # User profile routes
│   ├── stores/                   # Pinia state management
│   │   ├── index.ts              # Pinia instance export
│   │   └── modules/              # Store modules
│   │       ├── chat.ts           # Chat state (messages, sessions)
│   │       └── user.ts           # User state (token, profile)
│   ├── types/                    # TypeScript type definitions
│   │   ├── chat.ts               # Chat-related types
│   │   ├── community.ts          # Community/post types
│   │   ├── index.ts              # Type exports barrel
│   │   ├── recognition.ts        # Recognition types
│   │   └── user.ts               # User/pet types
│   ├── views/                    # Page components
│   │   ├── auth/                 # Auth pages
│   │   │   ├── Login.vue         # Login page
│   │   │   └── Register.vue      # Registration page
│   │   ├── chat/                 # Chat pages
│   │   │   └── Index.vue         # Main chat interface
│   │   ├── community/            # Community pages
│   │   │   ├── Create.vue        # Create post page
│   │   │   ├── Detail.vue        # Post detail page
│   │   │   └── Index.vue         # Community feed
│   │   ├── error/                # Error pages
│   │   │   └── 404.vue           # Not found page
│   │   ├── home/                 # Home page
│   │   │   └── Index.vue         # Landing page
│   │   ├── recognition/          # Recognition pages
│   │   │   └── Index.vue         # Pet recognition interface
│   │   └── user/                 # User profile pages
│   │       ├── ChatHistory.vue   # Chat history list
│   │       ├── MyPosts.vue       # User's posts
│   │       ├── Pets.vue          # Pet management
│   │       ├── RecognitionHistory.vue  # Recognition history
│   │       └── Settings.vue      # Account settings
│   ├── App.vue                   # Root component with dynamic layout
│   └── main.ts                   # Application entry point
├── petmind-server/               # Backend source code (Spring Boot)
│   └── src/main/java/com/petmind/
│       ├── PetMindApplication.java    # Spring Boot entry
│       ├── common/               # Common utilities
│       │   └── Result.java       # Unified API response wrapper
│       ├── config/               # Configuration classes
│       │   └── SecurityConfig.java   # Spring Security config
│       ├── controller/           # REST controllers
│       │   └── AuthController.java   # Authentication endpoints
│       ├── dto/                  # Data Transfer Objects (input)
│       │   └── auth/
│       │       ├── LoginDto.java     # Login request
│       │       └── RegisterDto.java  # Register request
│       ├── entity/               # Database entities
│       │   ├── BaseEntity.java   # Base entity with audit fields
│       │   ├── Pet.java          # Pet entity
│       │   └── User.java         # User entity
│       ├── mapper/               # MyBatis-Plus mappers
│       │   └── UserMapper.java   # User database operations
│       ├── security/             # Security components
│       │   └── UserDetailsServiceImpl.java  # UserDetails service
│       ├── service/              # Business logic services
│       │   └── AuthService.java  # Authentication service
│       └── vo/                   # Value Objects (output)
│           └── auth/
│               └── UserVo.java   # User response data
├── petmind-server/src/main/resources/
│   ├── application.yml           # Main Spring configuration
│   ├── application-dev.yml       # Development profile
│   ├── application-prod.yml      # Production profile
│   └── db/
│       └── schema.sql            # Database schema
├── petmind-server/pom.xml        # Maven dependencies
├── index.html                    # HTML entry point
├── package.json                  # NPM dependencies
├── vite.config.ts                # Vite configuration
├── tsconfig.json                 # TypeScript configuration
├── tailwind.config.js            # Tailwind CSS configuration
└── postcss.config.js             # PostCSS configuration
```

## Directory Purposes

**`src/api/`:**
- Purpose: HTTP client configuration
- Contains: Axios instance, interceptors
- Key files: `/home/magin/petmind-web/src/api/index.ts`

**`src/assets/css/`:**
- Purpose: Global styles and design tokens
- Contains: Tailwind directives, SCSS variables, animations
- Key files: `tailwind.css`, `vars.scss`, `animations.scss`

**`src/components/`:**
- Purpose: Reusable Vue components
- Contains: Layout components (header, footer, nav)
- Key files: `AppHeader.vue`, `AppFooter.vue`, `MobileNav.vue`

**`src/layouts/`:**
- Purpose: Page layout templates
- Contains: Layout components for different page types
- Key files: `DefaultLayout.vue`, `ChatLayout.vue`, `AuthLayout.vue`

**`src/router/`:**
- Purpose: Routing configuration
- Contains: Router instance, route definitions
- Key files: `index.ts`, `routes/*.ts`

**`src/router/routes/`:**
- Purpose: Feature-based route modules
- Contains: Route arrays per feature domain
- Pattern: Each file exports routes for one feature

**`src/stores/`:**
- Purpose: State management with Pinia
- Contains: Store modules organized by domain
- Key files: `modules/user.ts`, `modules/chat.ts`

**`src/types/`:**
- Purpose: TypeScript type definitions
- Contains: Interfaces and types by domain
- Pattern: Barrel export via `index.ts`

**`src/views/`:**
- Purpose: Page-level components
- Contains: Vue files organized by feature
- Pattern: Feature directories with Index.vue as main page

**`petmind-server/src/main/java/com/petmind/`:**
- Purpose: Java backend source
- Contains: Layered architecture (controller, service, mapper, entity)
- Pattern: Package by layer, not by feature

## Key File Locations

**Entry Points:**
- Frontend: `/home/magin/petmind-web/src/main.ts`
- Backend: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/PetMindApplication.java`
- HTML: `/home/magin/petmind-web/index.html`

**Configuration:**
- Vite: `/home/magin/petmind-web/vite.config.ts`
- TypeScript: `/home/magin/petmind-web/tsconfig.json`
- Tailwind: `/home/magin/petmind-web/tailwind.config.js`
- Spring Boot: `/home/magin/petmind-web/petmind-server/src/main/resources/application.yml`
- Maven: `/home/magin/petmind-web/petmind-server/pom.xml`

**Core Logic:**
- API Client: `/home/magin/petmind-web/src/api/index.ts`
- Router: `/home/magin/petmind-web/src/router/index.ts`
- Auth Controller: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/controller/AuthController.java`
- Auth Service: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/service/AuthService.java`

**Types:**
- User Types: `/home/magin/petmind-web/src/types/user.ts`
- Chat Types: `/home/magin/petmind-web/src/types/chat.ts`
- Entity Types: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/entity/*.java`

## Naming Conventions

**Files:**
- Vue components: PascalCase (e.g., `AppHeader.vue`, `Login.vue`)
- TypeScript files: camelCase (e.g., `index.ts`, `chat.ts`)
- Java classes: PascalCase (e.g., `AuthController.java`, `UserService.java`)
- Route files: camelCase matching feature name (e.g., `auth.ts`, `chat.ts`)

**Directories:**
- Feature directories: camelCase (e.g., `chat/`, `community/`, `user/`)
- Layer directories: lowercase (e.g., `api/`, `stores/`, `service/`)

**Components:**
- Layout components: `*Layout.vue` (e.g., `DefaultLayout.vue`)
- Page components: `Index.vue` for main page, descriptive for others
- Layout components in `components/layout/`: `App*.vue` (e.g., `AppHeader.vue`)

**Java Classes:**
- Controllers: `*Controller.java`
- Services: `*Service.java`
- Mappers: `*Mapper.java`
- Entities: PascalCase noun (e.g., `User.java`, `Pet.java`)
- DTOs: `*Dto.java`
- VOs: `*Vo.java`

## Where to Add New Code

**New Feature (Frontend):**
- Routes: `/home/magin/petmind-web/src/router/routes/{feature}.ts`
- Views: `/home/magin/petmind-web/src/views/{feature}/`
- Types: `/home/magin/petmind-web/src/types/{feature}.ts`
- Store (if needed): `/home/magin/petmind-web/src/stores/modules/{feature}.ts`

**New API Endpoint (Backend):**
- Controller: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/controller/{Feature}Controller.java`
- Service: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/service/{Feature}Service.java`
- Mapper: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/mapper/{Feature}Mapper.java`
- Entity: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/entity/{Entity}.java`
- DTO: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/dto/{package}/{Action}Dto.java`
- VO: `/home/magin/petmind-web/petmind-server/src/main/java/com/petmind/vo/{package}/{Entity}Vo.java`

**New Component:**
- Layout components: `/home/magin/petmind-web/src/components/layout/{Name}.vue`
- Feature components: `/home/magin/petmind-web/src/components/{feature}/{Name}.vue`

**New Layout:**
- Layout file: `/home/magin/petmind-web/src/layouts/{Name}Layout.vue`
- Registration: Add to layout map in `/home/magin/petmind-web/src/App.vue`

**Utilities:**
- Shared helpers: Create `/home/magin/petmind-web/src/utils/` directory
- Date formatting: Use `dayjs` (already in dependencies)
- Lodash utilities: Import from `lodash-es`

## Special Directories

**`.planning/codebase/`:**
- Purpose: Architecture documentation and codebase analysis
- Generated: No (manual)
- Committed: Yes

**`auto-imports.d.ts` / `components.d.ts`:**
- Purpose: Type declarations for auto-imported dependencies
- Generated: Yes (by unplugin-auto-import and unplugin-vue-components)
- Committed: Should be in .gitignore (check status)

**`petmind-server/src/main/resources/db/`:**
- Purpose: Database schema and migrations
- Contains: `schema.sql` with table definitions
- Generated: No
- Committed: Yes

---

*Structure analysis: 2026-04-07*
