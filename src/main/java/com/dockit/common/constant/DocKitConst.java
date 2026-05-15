package com.dockit.common.constant;

/**
 * 系统常量 - 对应 Go conf/enumerate.go 中的常量定义
 */
public final class DocKitConst {

    private DocKitConst() {}

    // ==================== 系统配置 Key ====================
    public static final String OPT_SITE_NAME        = "site_name";
    public static final String OPT_SITE_DESCRIPTION = "site_description";
    public static final String OPT_SITE_KEYWORDS    = "site_keywords";
    public static final String OPT_ENABLE_REGISTER  = "enable_register";
    public static final String OPT_ENABLE_ANONYMOUS = "enable_anonymous";
    public static final String OPT_ENABLE_COMMENT   = "enable_comment";
    public static final String OPT_UPLOAD_MAX_SIZE  = "upload_max_size";
    public static final String OPT_UPLOAD_ALLOW_EXT = "upload_allow_ext";
    public static final String OPT_MARKDOWN_THEME   = "markdown_theme";

    // ==================== 缓存 Key 前缀 ====================
    public static final String CACHE_BOOK_DETAIL    = "book:detail:";
    public static final String CACHE_BOOK_TREE      = "book:tree:";
    public static final String CACHE_MEMBER_INFO    = "member:info:";
    public static final String CACHE_OPTION         = "option:";

    // ==================== Session Key ====================
    public static final String SESSION_MEMBER_ID    = "member_id";
    public static final String SESSION_CAPTCHA      = "captcha_code";

    // ==================== 文件上传 ====================
    public static final long   DEFAULT_MAX_FILE_SIZE      = 52428800L;   // 50MB
    public static final String DEFAULT_ALLOW_FILE_EXTS    =
            ".jpg,.jpeg,.png,.gif,.pdf,.docx,.xlsx,.pptx,.zip,.7z,.md,.txt";
    public static final String AVATAR_UPLOAD_DIR          = "uploads/avatars/";
    public static final String ATTACHMENT_UPLOAD_DIR      = "uploads/docs/";

    // ==================== 角色常量 (冗余保留，便于 SQL/MyBatis 直接使用) ====================
    public static final int ROLE_SUPER_ADMIN    = 0;
    public static final int ROLE_ADMIN          = 1;
    public static final int ROLE_GENERAL        = 2;
    public static final int ROLE_READONLY       = 3;

    public static final int BOOK_ROLE_FOUNDER   = 0;
    public static final int BOOK_ROLE_ADMIN     = 1;
    public static final int BOOK_ROLE_EDITOR    = 2;
    public static final int BOOK_ROLE_OBSERVER  = 3;

    // ==================== 评论状态 ====================
    public static final int COMMENT_PENDING     = 0;
    public static final int COMMENT_APPROVED    = 1;
    public static final int COMMENT_REJECTED    = 2;

    // ==================== 博客状态 ====================
    public static final int BLOG_DRAFT          = 0;
    public static final int BLOG_PUBLISHED      = 1;
    public static final int BLOG_PASSWORD       = 2;

    // ==================== 知识库访问权限 ====================
    public static final int BOOK_PUBLIC         = 0;
    public static final int BOOK_PRIVATE        = 1;

    // ==================== 分页默认值 ====================
    public static final int DEFAULT_PAGE_SIZE   = 20;
    public static final int MAX_PAGE_SIZE       = 100;

    // ==================== 验证码 ====================
    public static final int CAPTCHA_LENGTH      = 4;
    public static final int CAPTCHA_EXPIRE_MIN  = 5;

    // ==================== 密码找回令牌有效期 ====================
    public static final int PASSWORD_RESET_EXPIRE_HOURS = 24;
}
