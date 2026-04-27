# Technology Stack

**Analysis Date:** 2026-04-07

## Languages

**Primary:**
- TypeScript 5.4.5 - Frontend application code (`src/**/*.ts`, `src/**/*.vue`)
- Java 21 - Backend Spring Boot services (`petmind-server/src/**/*.java`)
- SCSS/CSS - Styling (`src/assets/css/**/*.scss`, `src/assets/css/**/*.css`)
- SQL - Database schema (`petmind-server/src/main/resources/db/schema.sql`)

**Secondary:**
- HTML5 - Index template (`index.html`)
- XML - Maven configuration (`petmind-server/pom.xml`)
- YAML/Properties - Configuration files (`application.yml`, `application-dev.yml`)

## Runtime

**Frontend Environment:**
- Node.js (implied by Vite 5.2.8)
- Browser runtime (ES2020 target)

**Backend Environment:**
- JVM 21 (Spring Boot 3.2.4)
- Tomcat (embedded via Spring Boot Web)

**Package Managers:**
- npm (frontend) - Lockfile: `package-lock.json` (standard npm)
- Maven (backend) - `petmind-server/pom.xml`

## Frameworks

**Frontend Core:**
- Vue 3.4.21 - Progressive JavaScript framework
- Vue Router 4.3.0 - Client-side routing
- Pinia 2.1.7 - State management

**Frontend UI/Styling:**
- Tailwind CSS 3.4.3 - Utility-first CSS framework
- PostCSS 8.4.38 + Autoprefixer 10.4.19 - CSS processing
- SCSS/Sass 1.74.1 - CSS preprocessor

**Frontend Build/Dev:**
- Vite 5.2.8 - Build tool and dev server
- TypeScript 5.4.5 - Type checking
- vue-tsc 2.0.11 - Vue SFC type checking

**Frontend Utilities:**
- @vueuse/core 10.9.0 - Vue composition utilities
- axios 1.6.8 - HTTP client
- dayjs 1.11.10 - Date manipulation
- lodash-es 4.17.21 - Utility library
- marked 12.0.1 - Markdown parsing
- dompurify 3.0.11 - XSS prevention
- mitt 3.0.1 - Event emitter
- nprogress 0.2.0 - Progress bar
- vue3-lottie 3.3.0 - Lottie animations

**Backend Core:**
- Spring Boot 3.2.4 - Application framework
- Spring Web - REST API layer
- Spring WebFlux - Reactive web support
- Spring Security 6.x - Authentication/authorization
- Spring Data Redis - Redis integration
- Spring Validation - Input validation
- Spring AOP - Aspect-oriented programming
- Spring Boot Actuator - Health/metrics endpoints

**Backend Data Access:**
- MyBatis-Plus 3.5.5 - ORM framework
- PostgreSQL JDBC Driver - Database connectivity
- Lettuce (via Spring Data Redis) - Redis client

**Backend Security:**
- JJWT 0.12.5 - JWT token handling
- BCrypt (Spring Security) - Password hashing

**Backend AI/External:**
- OpenAI Java SDK 0.18.2 - GPT integration

**Backend Utilities:**
- Lombok - Boilerplate reduction
- Apache Commons Lang3/Collections4 - Utilities
- Guava 33.1.0-jre - Google utilities
- Hutool 5.8.26 - Chinese utility library
- Fastjson2 2.0.47 - JSON processing

## Key Dependencies

**Critical Frontend:**
- `vue` 3.4.21 - Core framework
- `vue-router` 4.3.0 - Routing
- `pinia` 2.1.7 - State management
- `axios` 1.6.8 - API communication
- `@vueuse/core` 10.9.0 - Composables

**Critical Backend:**
- `spring-boot-starter-web` 3.2.4 - Web layer
- `mybatis-plus-spring-boot3-starter` 3.5.5 - Data access
- `postgresql` - Database driver
- `spring-boot-starter-security` - Security
- `jjwt-api/impl/jackson` 0.12.5 - JWT tokens
- `service` (OpenAI) 0.18.2 - AI integration

**Infrastructure:**
- `aliyun-sdk-oss` 3.17.4 - Alibaba Cloud OSS
- `cos_api` 5.6.213 - Tencent Cloud COS

## Configuration

**Frontend Environment:**
- Vite env vars via `.env` files (gitignored)
- `VITE_API_BASE_URL` - API endpoint configuration
- Path aliases: `@/` and `~/` map to `src/`

**Backend Environment:**
- Profile-based: `application.yml` (base), `application-dev.yml` (dev), `application-prod.yml` (prod)
- Environment variables for secrets: `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `OPENAI_API_KEY`, etc.
- Custom config namespace: `petmind.*`

**Build Configuration:**
- `vite.config.ts` - Vite build, dev server, auto-imports
- `tsconfig.json` / `tsconfig.node.json` - TypeScript compiler options
- `tailwind.config.js` - Tailwind theme customization
- `postcss.config.js` - PostCSS plugins
- `pom.xml` - Maven dependencies and plugins

**Development Tools:**
- ESLint 8.57.0 + eslint-plugin-vue + @typescript-eslint - Linting
- Prettier 3.2.5 - Code formatting
- unplugin-auto-import 0.17.5 - Automatic imports
- unplugin-vue-components 0.26.0 - Component auto-registration

## Platform Requirements

**Development:**
- Node.js (LTS recommended for Vite 5.x)
- Java 21 JDK
- Maven 3.8+
- PostgreSQL 14+
- Redis 6+

**Production:**
- Static file server (for built frontend assets)
- JVM 21 runtime
- PostgreSQL database
- Redis instance
- Object storage (Aliyun OSS or Tencent COS)

---

*Stack analysis: 2026-04-07*
