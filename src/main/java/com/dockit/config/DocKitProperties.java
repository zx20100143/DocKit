package com.dockit.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * DocKit 自定义配置属性 - 对应 Go conf/app.conf
 */
@Data
@Component
@ConfigurationProperties(prefix = "dockit")
public class DocKitProperties {

    private String siteName = "DocKit";
    private String siteUrl = "http://localhost:8181";

    private boolean enableAnonymous = true;
    private boolean enableComment = true;
    private boolean enableRegister = true;

    private Upload upload = new Upload();
    private String markdownTheme = "default";
    private String wkhtmltopdfPath = "wkhtmltopdf";

    @Data
    public static class Upload {
        private String savePath = "uploads/";
        private String allowExts = ".jpg,.jpeg,.png,.gif,.pdf,.docx,.xlsx,.pptx,.zip,.7z,.md,.txt";
        private long maxSize = 52428800L;
    }
}
