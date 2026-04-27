# PetMind Web

这是一个宠物社区与问诊类项目的前端仓库，前端基于 `Vue 3 + TypeScript + Vite`，仓库内同时包含一个 `petmind-server` Spring Boot 后端示例。

这份文档只保留和当前代码仓库实际对应的信息，重点说明如何在本地运行、如何构建，以及如何部署。

当前线上站点地址：

- `https://va-11hall-a.top`

## 项目结构

```text
petmind-web/
├── src/                      # 前端源码
├── public/                   # 静态资源
├── deploy/                   # 部署相关示例文件
├── petmind-server/           # Spring Boot 后端
├── package.json              # 前端依赖与脚本
└── vite.config.ts            # Vite 配置
```

## 技术栈

- 前端：`Vue 3`、`TypeScript`、`Vite`、`Pinia`、`Tailwind CSS`
- 后端：`Spring Boot 3`、`Java 17`、`MyBatis-Plus`
- 数据库：`PostgreSQL`
- 缓存：`Redis`

## 环境要求

建议使用以下版本或更高版本：

- `Node.js 18+`
- `npm 9+`
- `Java 17+`
- `Maven 3.8+`
- `PostgreSQL 14+`
- `Redis 6+`

## 本地开发

### 1. 启动后端

后端目录在 [petmind-server](/home/magin/petmind-web/petmind-server)。

先准备数据库和 Redis：

```bash
createdb petmind
redis-server
```

然后启动后端：

```bash
cd petmind-server
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

默认情况下：

- 后端端口是 `8080`
- API 上下文路径是 `/api`
- 完整地址是 `http://localhost:8080/api`

数据库表会根据 [schema.sql](/home/magin/petmind-web/petmind-server/src/main/resources/db/schema.sql) 自动初始化。

### 2. 启动前端

回到仓库根目录执行：

```bash
npm install
npm run dev
```

前端开发服务器默认端口是 `3000`。

当前开发配置里，Vite 会把 `/api` 请求代理到 `http://localhost:8080`，对应配置见 [vite.config.ts](/home/magin/petmind-web/vite.config.ts)。

## 前端构建

生产构建命令：

```bash
npm install
npm run build
```

构建产物输出到 [dist](/home/magin/petmind-web/dist)。

本地预览：

```bash
npm run preview
```

## 部署方式一：只部署前端静态文件

如果后端已经单独部署，只需要给前端指定线上 API 地址。

这个项目的前端 API 基地址读取自 [src/api/index.ts](/home/magin/petmind-web/src/api/index.ts)：

- 优先使用环境变量 `VITE_API_BASE_URL`
- 未设置时默认使用 `/api`

### 1. 构建前端

在仓库根目录创建 `.env.production`：

```bash
echo 'VITE_API_BASE_URL=https://va-11hall-a.top/api' > .env.production
```

然后执行：

```bash
npm install
npm run build
```

### 2. 用 Nginx 托管 `dist`

示例配置：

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

把 `dist` 目录内容上传到 `/var/www/petmind-web/dist` 后重载 Nginx：

```bash
sudo nginx -t
sudo systemctl reload nginx
```

## 部署方式二：前后端一起部署

适合单台 Linux 服务器直接部署完整服务。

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

### 3. 配置后端环境变量

后端主配置见 [application.yml](/home/magin/petmind-web/petmind-server/src/main/resources/application.yml) 和 [application-prod.yml](/home/magin/petmind-web/petmind-server/src/main/resources/application-prod.yml)。

生产环境至少应设置这些变量：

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
```

如果你不需要对象存储或部分 AI 能力，也可以按实际代码使用情况补充或裁剪对应变量。

### 4. 构建并启动后端

```bash
cd petmind-server
mvn clean package -DskipTests
java -jar target/petmind-server-1.0.0.jar --spring.profiles.active=prod
```

后端启动后默认监听：

- `http://127.0.0.1:8080/api`

### 5. 用 systemd 托管后端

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

然后执行：

```bash
sudo systemctl daemon-reload
sudo systemctl enable --now petmind-server
sudo systemctl status petmind-server
```

### 6. 构建前端

在仓库根目录写入生产 API 地址：

```bash
echo 'VITE_API_BASE_URL=/api' > .env.production
npm install
npm run build
```

### 7. 用 Nginx 同时代理前端和后端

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

如果站点放在 Cloudflare 后面，可以参考 [cloudflare-origin-allowlist.conf.example](/home/magin/petmind-web/deploy/nginx/cloudflare-origin-allowlist.conf.example) 处理真实访客 IP。

## 常用命令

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

## 部署前必须检查的事项

- 把所有默认密码、JWT 密钥、第三方 API Key 改成你自己的值。
- 不要直接使用仓库里配置文件中的示例密钥或示例账号。
- 生产环境建议通过环境变量或密钥管理系统注入敏感信息，不要把真实密钥提交回仓库。
- 确认 PostgreSQL、Redis、后端服务、Nginx 的监听地址和防火墙规则一致。
- 前端如果部署在二级路径而不是根路径，还需要额外调整 Vite `base` 配置。

## 补充说明

- 仓库中的 [deploy/petmind-20260412-092146.sql](/home/magin/petmind-web/deploy/petmind-20260412-092146.sql) 更像是数据库导出文件，不是前端部署必需文件。
- 当前文档不再保留原 README 中的占位仓库地址、虚构联系邮箱、维护者署名和营销性质描述。
