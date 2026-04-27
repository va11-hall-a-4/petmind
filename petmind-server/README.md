# PetMind·宠心 后端服务

## 项目简介

基于 Spring Boot 3 开发的智能宠物助手后端服务。

## 技术栈

- **框架**：Spring Boot 3.2.4
- **JDK**：Java 21
- **数据库**：PostgreSQL + MyBatis-Plus
- **缓存**：Redis
- **安全**：Spring Security + JWT
- **AI**：OpenAI API
- **对象存储**：阿里云OSS / 腾讯云COS

## 项目结构

```
petmind-server/
├── src/main/java/com/petmind/
│   ├── config/          # 配置类
│   ├── controller/      # 控制器层
│   ├── service/         # 业务逻辑层
│   ├── mapper/          # 数据访问层
│   ├── entity/          # 实体类
│   ├── dto/             # 数据传输对象
│   ├── vo/              # 视图对象
│   ├── common/          # 通用组件
│   ├── security/        # 安全组件
│   └── utils/           # 工具类
├── src/main/resources/
│   ├── db/              # 数据库脚本
│   └── mapper/          # MyBatis映射文件
└── pom.xml
```

## 快速开始

```bash
# 编译打包
mvn clean package

# 运行开发环境
export DB_URL=jdbc:postgresql://localhost:5432/petmind
export DB_USERNAME=your_db_user
export DB_PASSWORD=your_db_password
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 运行生产环境
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

## 数据库初始化

```bash
# 创建数据库
psql -U postgres -c "CREATE DATABASE petmind;"

# 执行初始化脚本
psql -U postgres -d petmind -f src/main/resources/db/schema.sql
```

## 环境变量配置

| 变量名 | 说明 | 默认值 |
|-------|------|-------|
| DB_URL | 数据库连接串 | jdbc:postgresql://localhost:5432/petmind |
| DB_USERNAME | 数据库用户名 | petmind |
| DB_PASSWORD | 数据库密码 | petmind123 |
| REDIS_HOST | Redis主机 | localhost |
| REDIS_PORT | Redis端口 | 6379 |
| JWT_SECRET | JWT密钥 | dev-secret-key... |
| OPENAI_API_KEY | OpenAI API密钥 | - |
