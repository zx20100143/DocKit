package com.dockit.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * lite 单机模式专属配置：
 * - 自动创建 data 目录（SQLite JDBC 不会创建父目录）
 * - 提供 SQLite DataSource（覆盖 application-lite.yml 中的自动配置）
 */
@Slf4j
@Configuration
@Profile("lite")
public class LiteConfig {

    @Value("${DOCKIT_DATA:./data}")
    private String dataDir;

    @Bean
    @Primary
    public DataSource dataSource() throws IOException {
        // 确保数据目录存在（SQLite JDBC 要求父目录已存在）
        Path dir = Paths.get(dataDir);
        Files.createDirectories(dir);
        String dbPath = dir.toAbsolutePath().toString().replace('\\', '/') + "/dockit.db";
        log.info("[lite] SQLite 数据库路径: {}", dbPath);

        HikariConfig config = new HikariConfig();
        config.setDriverClassName("org.sqlite.JDBC");
        config.setJdbcUrl("jdbc:sqlite:" + dbPath);
        // SQLite 单写者模型：连接池大小设为 1 避免写冲突
        config.setMinimumIdle(1);
        config.setMaximumPoolSize(1);
        config.setConnectionTestQuery("SELECT 1");
        return new HikariDataSource(config);
    }
}
