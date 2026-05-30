# ── 第一阶段：构建 ──────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build

# 先复制 pom.xml，利用 Docker 层缓存跳过依赖重复下载
COPY pom.xml .
RUN mvn dependency:go-offline -q

# 复制源码并构建
COPY src ./src
RUN mvn clean package -DskipTests -q

# ── 第二阶段：运行（精简镜像） ──────────────────────────────────────────────────
FROM eclipse-temurin:17-jre-alpine

# 时区
ENV TZ=Asia/Shanghai
RUN apk add --no-cache tzdata && \
    cp /usr/share/zoneinfo/$TZ /etc/localtime && \
    echo $TZ > /etc/timezone && \
    apk del tzdata

WORKDIR /app

# 从构建阶段复制 JAR
COPY --from=builder /build/target/dockit-*.jar app.jar

# 数据目录：SQLite 数据库默认存放位置，挂载此目录可持久化数据
VOLUME /app/data

# 上传文件目录
VOLUME /app/uploads

EXPOSE 8182

# 默认以 lite 单机模式启动（SQLite + Caffeine，零外部依赖）
# 生产模式：docker run ... -e SPRING_PROFILES_ACTIVE=prod -e DB_HOST=... -e REDIS_HOST=...
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=70.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
