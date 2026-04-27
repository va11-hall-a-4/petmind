# External Integrations

**Analysis Date:** 2026-04-07

## APIs & External Services

**AI/LLM Services:**
- OpenAI GPT-3.5-turbo - Chat completion for pet health Q&A
  - SDK: `com.theokanning.openai-gpt3-java:service` 0.18.2
  - Config: `petmind.openai.api-key` (env: `OPENAI_API_KEY`)
  - Timeout: 30 seconds
  - Max tokens: 2000
  - Temperature: 0.7

**Object Storage:**
- Alibaba Cloud OSS (Primary)
  - SDK: `com.aliyun.oss:aliyun-sdk-oss` 3.17.4
  - Config: `petmind.aliyun.oss.*`
  - Env vars: `OSS_ENDPOINT`, `OSS_ACCESS_KEY_ID`, `OSS_ACCESS_KEY_SECRET`, `OSS_BUCKET`
  - Default endpoint: `oss-cn-hangzhou.aliyuncs.com`

- Tencent Cloud COS (Alternative/Backup)
  - SDK: `com.qcloud:cos_api` 5.6.213
  - Config: `petmind.tencent.cos.*`
  - Env vars: `COS_REGION`, `COS_SECRET_ID`, `COS_SECRET_KEY`, `COS_BUCKET`
  - Default region: `ap-guangzhou`

**Pet Recognition API:**
- Baidu AI (Configured as primary)
  - Config: `petmind.recognition.baidu.*`
  - Env vars: `BAIDU_API_KEY`, `BAIDU_SECRET_KEY`
- Tencent AI (Alternative)
  - Config: `petmind.recognition.tencent.*`
  - Env vars: `TENCENT_SECRET_ID`, `TENCENT_SECRET_KEY`

## Data Storage

**Primary Database:**
- PostgreSQL 14+
  - Driver: `org.postgresql:postgresql`
  - ORM: MyBatis-Plus 3.5.5
  - Connection pool: HikariCP (max: 20, min: 5)
  - Timeout: 30 seconds
  - Default DB: `petmind` (dev: `petmind_dev`)
  - Schema file: `petmind-server/src/main/resources/db/schema.sql`

**Caching:**
- Redis 6+
  - Client: Lettuce (via Spring Data Redis)
  - Pool config: max-active 10, max-idle 8, min-idle 2
  - Default: localhost:6379, database 0

**File Storage:**
- Local filesystem (temporary uploads)
- Cloud object storage (persistent: OSS or COS)
- Max file size: 10MB per file
- Max request size: 100MB

## Authentication & Identity

**Auth Provider:**
- Custom JWT-based authentication (not OAuth2/Social)
- Implementation: Spring Security + JJWT
- Token storage: localStorage (frontend)

**JWT Configuration:**
- Library: `io.jsonwebtoken:jjwt-*` 0.12.5
- Access token expiration: 7 days (604800000ms)
- Refresh token expiration: 30 days (2592000000ms)
- Algorithm: HS256 (implied by secret key)
- Secret: Environment variable `JWT_SECRET` (min 32 chars)

**Password Security:**
- Algorithm: BCrypt with strength 12
- Implementation: `BCryptPasswordEncoder`

**Authorization:**
- Role-based access control via Spring Security
- Stateless session (JWT tokens)
- CORS configured for `http://localhost:3000`

## Monitoring & Observability

**Health Checks:**
- Spring Boot Actuator endpoints available
- Configured in `pom.xml`

**Logging:**
- SLF4J/Logback (Spring Boot default)
- Log levels configurable per environment
- Debug logging enabled for `com.petmind` and Spring Security in dev

**Error Tracking:**
- Not detected (no Sentry, Bugsnag, etc.)

## Rate Limiting

**Custom Rate Limiting:**
- Config namespace: `petmind.rate-limit`
- Anonymous limit: 10 requests
- Authenticated user limit: 100 requests
- Post creation interval: 60 seconds

## CI/CD & Deployment

**Hosting:**
- Not configured (no Dockerfile, docker-compose, or CI config detected)

**Build Tools:**
- Maven for backend packaging
- Vite for frontend bundling

## Environment Configuration

**Required Environment Variables:**

**Database:**
- `DB_USERNAME` - PostgreSQL username (default: `petmind`)
- `DB_PASSWORD` - PostgreSQL password (default: `petmind123`)

**Redis:**
- `REDIS_HOST` - Redis server host (default: `localhost`)
- `REDIS_PORT` - Redis server port (default: `6379`)
- `REDIS_PASSWORD` - Redis password (default: empty)

**Security:**
- `JWT_SECRET` - JWT signing secret (default: dev-only key)

**AI:**
- `OPENAI_API_KEY` - OpenAI API key (default: placeholder)

**Object Storage (Aliyun OSS):**
- `OSS_ENDPOINT` - OSS endpoint
- `OSS_ACCESS_KEY_ID` - Aliyun access key
- `OSS_ACCESS_KEY_SECRET` - Aliyun secret key
- `OSS_BUCKET` - Bucket name

**Object Storage (Tencent COS):**
- `COS_REGION` - COS region
- `COS_SECRET_ID` - Tencent secret ID
- `COS_SECRET_KEY` - Tencent secret key
- `COS_BUCKET` - Bucket name

**Recognition API:**
- `BAIDU_API_KEY` / `BAIDU_SECRET_KEY` - Baidu AI credentials
- `TENCENT_SECRET_ID` / `TENCENT_SECRET_KEY` - Tencent AI credentials

**Secrets Location:**
- Environment variables (production)
- `application-dev.yml` (development only - contains test secrets)
- `.env` files (frontend, gitignored)

## Webhooks & Callbacks

**Incoming:**
- None detected

**Outgoing:**
- None detected

## Frontend External Resources

**CDN Dependencies:**
- Font Awesome 6.5.1 - Icons (`https://cdnjs.cloudflare.com`)
- Google Fonts - Noto Sans SC font family

**API Communication:**
- Axios base URL: `import.meta.env.VITE_API_BASE_URL` or `/api`
- Proxy: Vite dev server proxies `/api` to `http://localhost:8080`
- Timeout: 30 seconds

---

*Integration audit: 2026-04-07*
