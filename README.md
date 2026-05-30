# DocKit

轻量级自托管文档管理系统，基于 Spring Boot 构建。支持 Markdown 编辑、团队协作与多知识库管理。

## 快速开始（零依赖单机模式）

下载 JAR，一行命令启动，无需安装 MySQL 或 Redis：

```bash
java -jar dockit-1.0.0.jar
```

首次启动会自动在当前目录下创建 `data/dockit.db`（SQLite 数据库）并写入初始数据。

浏览器访问 **http://localhost:8182**，使用默认账号登录：

| 账号 | 密码 |
|------|------|
| admin | 123456 |

> **建议**：生产部署请及时修改默认密码。

## Docker 部署

### 单机模式（SQLite，一行启动）

```bash
docker run -d \
  --name dockit \
  -p 8182:8182 \
  -v dockit-data:/app/data \
  -v dockit-uploads:/app/uploads \
  ghcr.io/xing4j/dockit:latest
```

### 生产模式（MySQL + Redis）

```bash
# 1. 下载配置文件
curl -O https://raw.githubusercontent.com/xing4j/DocKit/main/docker-compose.yml
curl -O https://raw.githubusercontent.com/xing4j/DocKit/main/.env.example
cp .env.example .env
# 2. 编辑 .env，修改数据库密码等敏感配置
# 3. 启动
docker compose up -d
```

## 手动部署（JAR + MySQL + Redis）

```bash
java -jar dockit-1.0.0.jar --spring.profiles.active=prod \
  --DB_HOST=your-mysql-host \
  --DB_NAME=dockit \
  --DB_USER=dockit \
  --DB_PASS=your-password \
  --REDIS_HOST=your-redis-host
```

或使用 `application-prod.yml` 配置文件，再以 `--spring.profiles.active=prod` 启动。

## 技术栈

- **后端**：Java 17 + Spring Boot 3 + MyBatis-Plus + Spring Security
- **前端**：Thymeleaf + Bootstrap 3 + jQuery + editor.md + Cherry Markdown
- **数据库**：SQLite（lite 单机模式）/ MySQL 5.7+（生产模式）
- **缓存/会话**：Caffeine（lite）/ Redis（生产）

## 主要功能

- 多知识库管理，支持公开 / 私有权限控制
- Markdown 编辑器（editor.md）与所见即所得编辑器（Cherry Markdown）双模式
- 文档树拖拽排序、历史版本、密码保护
- 团队成员管理（Owner / Admin / Editor / Viewer 四级权限）
- 博客模块（个人文章发布）
- 管理后台（用户、知识库、评论、标签、附件、站点配置）

## 开发环境搭建

```bash
# 需要本地 MySQL + Redis
git clone https://github.com/your-org/dockit.git
cd dockit

# 启动开发服务（MySQL + Redis 模式）
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

## License

Apache License 2.0
