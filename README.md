# PetMind Web 🐾

<p align="center">
  <img src="./public/logo.png" alt="PetMind logo" width="180" />
</p>

<p align="center">
  一个面向宠物社区、宠物识别和 AI 问诊场景的全栈项目。
</p>

<p align="center">
  <a href="https://va-11hall-a.top">在线预览</a> ·
  <a href="#-快速开始">快速开始</a> ·
  <a href="#-部署指南">部署指南</a> ·
  <a href="#️-deploy-目录说明">deploy 目录说明</a>
</p>

前端使用 `Vue 3 + TypeScript + Vite`，仓库内同时包含一个可独立运行的 `Spring Boot` 后端示例，适合本地联调、单机部署和静态站点部署。

## ✨ 项目概览

- 前端站点：宠物社区、登录注册、识别、聊天、个人中心
- 后端服务：认证、社区、问诊、识别、文件上传等 API
- 数据层：`PostgreSQL`
- 缓存层：`Redis`
- 线上地址：`https://va-11hall-a.top`

## 🎯 功能亮点

- `宠物社区`：发布帖子、查看详情、评论互动、管理我的帖子
- `宠物识别`：上传图片识别宠物品种，并保存识别记录
- `AI 问诊`：发起宠物健康问答，支持历史对话继续追问
- `账号系统`：注册、登录、找回密码、个人资料与宠物管理
- `全栈联调`：前端和后端在同一仓库，适合快速开发和单机部署

## 🧭 页面导航

- `/`：首页
- `/login`：登录
- `/register`：注册
- `/forgot-password`：找回密码
- `/community`：社区广场
- `/community/create`：发布帖子
- `/recognition`：宠物识别
- `/chat`：AI 问诊
- `/user`：个人中心
- `/user/pets`：我的宠物
- `/user/chat-history`：问诊历史
- `/user/recognition-history`：识别历史

## ⚡ 快速开始

如果你只是想最快把项目跑起来，按这几步就够了：

```bash
# 1. 启动 PostgreSQL 和 Redis
createdb petmind
redis-server

# 2. 启动后端
cd petmind-server
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 3. 新开一个终端，启动前端
cd ..
npm install
npm run dev
```

启动后可直接访问：

- 前端：`http://localhost:3000`
- 后端：`http://localhost:8080/api`

## 📁 仓库结构

```text
petmind-web/
├── src/                              # 前端源码
├── public/                           # 静态资源
├── deploy/                           # 部署资料、SQL 导出、Nginx 配置示例
│   ├── nginx/
│   └── petmind-20260412-092146.sql
├── petmind-server/                   # Spring Boot 后端
├── package.json                      # 前端依赖与脚本
└── vite.config.ts                    # Vite 配置
```

## 🧱 技术栈

- 前端：`Vue 3`、`TypeScript`、`Vite`、`Pinia`、`Tailwind CSS`
- 后端：`Spring Boot 3.2`、`Java 17`、`MyBatis-Plus`、`Spring Security`
- 数据库：`PostgreSQL`
- 缓存：`Redis`
- AI / 对象存储：火山引擎 Ark、阿里云 OSS、腾讯云 COS

## ✅ 环境要求

建议使用以下版本或更高版本：

- `Node.js 18+`
- `npm 9+`
- `Java 17+`
- `Maven 3.8+`
- `PostgreSQL 14+`
- `Redis 6+`
- `Nginx 1.20+`

## 🚀 本地开发

### 1. 启动 PostgreSQL 和 Redis

```bash
createdb petmind
redis-server
```

如果你使用 systemd，也可以按自己的系统方式启动数据库和 Redis。

### 2. 启动后端

后端目录在 [petmind-server](/home/magin/petmind-web/petmind-server)。

```bash
cd petmind-server
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

默认情况下：

- 后端端口：`8080`
- API 上下文路径：`/api`
- 完整地址：`http://localhost:8080/api`

开发环境会根据 [schema.sql](/home/magin/petmind-web/petmind-server/src/main/resources/db/schema.sql) 初始化基础表结构。

### 3. 启动前端

回到仓库根目录：

```bash
npm install
npm run dev
```

默认前端地址：

- `http://localhost:3000`

当前开发配置下，Vite 会把 `/api` 请求代理到 `http://localhost:8080`，配置见 [vite.config.ts](/home/magin/petmind-web/vite.config.ts)。

## 🛠️ 前端构建

```bash
npm install
npm run build
```

构建产物输出到 [dist](/home/magin/petmind-web/dist)。

本地预览：

```bash
npm run preview
```

## 🗂️ deploy 目录说明

这次把 `deploy/` 补回来了，因为它确实不是“无关文件”，而是部署时能直接用上的参考资料。

- [deploy/nginx/cloudflare-origin-allowlist.conf.example](/home/magin/petmind-web/deploy/nginx/cloudflare-origin-allowlist.conf.example)
  Cloudflare 回源场景下的 Nginx 真实 IP 恢复示例。适合你把站点挂在 Cloudflare 后面时使用。
- [deploy/petmind-20260412-092146.sql](/home/magin/petmind-web/deploy/petmind-20260412-092146.sql)
  一份 PostgreSQL 导出脚本，适合回填演示库、恢复某次数据库快照，或快速核对线上表结构。

如果你只需要初始化空库，优先使用 [schema.sql](/home/magin/petmind-web/petmind-server/src/main/resources/db/schema.sql)；如果你要恢复一份更完整的历史数据，再考虑使用 `deploy/` 里的 SQL 导出。

## 🚚 部署指南

这个仓库有两种典型部署方式：

- `只部署前端静态文件`：后端已经有现成服务，Nginx 只负责托管 `dist`
- `前后端一起部署`：单台 Linux 服务器同时跑前端、后端、数据库和 Redis

下面分别说明。

## 🌐 部署方式一：只部署前端静态文件

适合后端已经单独部署好的场景。

### 1. 指定线上 API 地址

在仓库根目录创建 `.env.production`：

```bash
echo 'VITE_API_BASE_URL=https://va-11hall-a.top/api' > .env.production
```

### 2. 构建前端

```bash
npm install
npm run build
```

### 3. 用 Nginx 托管 `dist`

```nginx
server {
    listen 80;
    server_name va-11hall-a.top;

    root /var/www/petmind-web/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }
}
```

上传 `dist` 后执行：

```bash
sudo nginx -t
sudo systemctl reload nginx
```

## 🖥️ 部署方式二：前后端一起部署

适合单台 Linux 服务器部署完整服务。

### 1. 安装基础软件

确保服务器已安装：

- `nginx`
- `node`
- `npm`
- `java 17`
- `maven`
- `postgresql`
- `redis`

### 2. 准备数据库

```bash
sudo -u postgres psql
```

执行：

```sql
CREATE DATABASE petmind;
CREATE USER petmind WITH PASSWORD '请替换成强密码';
GRANT ALL PRIVILEGES ON DATABASE petmind TO petmind;
```

### 3. 导入数据库

按你的目标选择一种方式：

空库初始化：

```bash
psql -U petmind -d petmind -f petmind-server/src/main/resources/db/schema.sql
```

恢复一份导出快照：

```bash
psql -U petmind -d petmind -f deploy/petmind-20260412-092146.sql
```

### 4. 配置后端环境变量

主配置文件见：

- [application.yml](/home/magin/petmind-web/petmind-server/src/main/resources/application.yml)
- [application-prod.yml](/home/magin/petmind-web/petmind-server/src/main/resources/application-prod.yml)

生产环境至少应设置：

```bash
export DB_HOST=127.0.0.1
export DB_URL=jdbc:postgresql://127.0.0.1:5432/petmind
export DB_USERNAME=petmind
export DB_PASSWORD=请替换成强密码
export REDIS_HOST=127.0.0.1
export REDIS_PASSWORD=
export JWT_SECRET=请替换成至少32位随机字符串
export VOLC_VISION_API_KEY=请替换成真实值
export VOLC_MEDICAL_API_KEY=请替换成真实值
export ALIYUN_ACCESS_KEY_ID=
export ALIYUN_ACCESS_KEY_SECRET=
```

生产环境不要把真实密钥写回仓库，统一通过环境变量或密钥管理系统注入。

### 5. 构建并启动后端

```bash
cd petmind-server
mvn clean package -DskipTests
java -jar target/petmind-server-1.0.0.jar --spring.profiles.active=prod
```

后端默认监听：

- `http://127.0.0.1:8080/api`

### 6. 用 systemd 托管后端

建议创建 `/etc/systemd/system/petmind-server.service`：

```ini
[Unit]
Description=PetMind Spring Boot Server
After=network.target postgresql.service redis.service

[Service]
User=www-data
WorkingDirectory=/opt/petmind/petmind-web/petmind-server
Environment=SPRING_PROFILES_ACTIVE=prod
Environment=DB_URL=jdbc:postgresql://127.0.0.1:5432/petmind
Environment=DB_USERNAME=petmind
Environment=DB_PASSWORD=请替换成强密码
Environment=REDIS_HOST=127.0.0.1
Environment=JWT_SECRET=请替换成至少32位随机字符串
Environment=VOLC_VISION_API_KEY=请替换成真实值
Environment=VOLC_MEDICAL_API_KEY=请替换成真实值
ExecStart=/usr/bin/java -jar /opt/petmind/petmind-web/petmind-server/target/petmind-server-1.0.0.jar --spring.profiles.active=prod
SuccessExitStatus=143
Restart=always
RestartSec=5

[Install]
WantedBy=multi-user.target
```

启用服务：

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now petmind-server
sudo systemctl status petmind-server
```

### 7. 构建前端

```bash
echo 'VITE_API_BASE_URL=/api' > .env.production
npm install
npm run build
```

### 8. 用 Nginx 同时代理前端和后端

```nginx
server {
    listen 80;
    server_name va-11hall-a.top;

    root /var/www/petmind-web/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8080/api/;
        proxy_http_version 1.1;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

如果站点接在 Cloudflare 后面，可以把 [cloudflare-origin-allowlist.conf.example](/home/magin/petmind-web/deploy/nginx/cloudflare-origin-allowlist.conf.example) 中的内容拆到你的 `server` 或 `http` 配置里，用来恢复真实访客 IP。

## 📌 常用命令

```bash
# 前端开发
npm run dev

# 前端构建
npm run build

# 前端预览
npm run preview

# 前端 lint
npm run lint

# 后端开发环境启动
cd petmind-server
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 后端生产包构建
mvn clean package -DskipTests
```

## 📦 项目产物说明

- `dist/`：前端生产构建产物，给 Nginx 或静态服务器使用
- `petmind-server/target/`：后端 Maven 构建产物，包含可运行 jar
- `deploy/*.sql`：数据库初始化或恢复脚本
- `deploy/nginx/*.example`：Nginx 示例配置，不会自动生效

## 🔐 部署前必须检查

- 把默认密码、JWT 密钥、第三方 API Key 全部替换成你自己的值。
- 不要把真实密钥提交回 Git 仓库。
- 确认 PostgreSQL、Redis、后端服务、Nginx 的监听地址和防火墙规则一致。
- 如果前端部署在二级路径而不是根路径，需要额外调整 Vite 的 `base` 配置。
- 如果你使用 Cloudflare，真实 IP 获取和源站访问控制要分开处理。

## 📝 补充说明

- `schema.sql` 适合初始化空库。
- `deploy/petmind-20260412-092146.sql` 适合恢复历史导出库。
- `deploy/nginx/cloudflare-origin-allowlist.conf.example` 只负责真实 IP 识别，不负责源站防火墙策略。
