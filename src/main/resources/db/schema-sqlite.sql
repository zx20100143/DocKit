-- DocKit SQLite Schema
-- 供 lite（单机零依赖）模式自动初始化，所有语句均为幂等（CREATE TABLE IF NOT EXISTS）

CREATE TABLE IF NOT EXISTS md_attachment (
    attachment_id INTEGER PRIMARY KEY,
    book_id       INTEGER NOT NULL DEFAULT 0,
    document_id   INTEGER,
    file_name     TEXT    NOT NULL DEFAULT '',
    file_path     TEXT    NOT NULL DEFAULT '',
    file_size     REAL    NOT NULL DEFAULT 0,
    http_path     TEXT    NOT NULL DEFAULT '',
    file_ext      TEXT    NOT NULL DEFAULT '',
    create_time   TEXT    NOT NULL,
    create_at     INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS md_blogs (
    blog_id       INTEGER PRIMARY KEY,
    blog_title    TEXT    NOT NULL DEFAULT '',
    blog_identify TEXT    NOT NULL DEFAULT '',
    order_index   INTEGER NOT NULL DEFAULT 0,
    member_id     INTEGER NOT NULL DEFAULT 0,
    blog_type     INTEGER NOT NULL DEFAULT 0,
    document_id   INTEGER NOT NULL DEFAULT 0,
    blog_excerpt  TEXT    NOT NULL DEFAULT '',
    blog_content  TEXT,
    blog_release  TEXT,
    blog_status   TEXT    NOT NULL DEFAULT 'publish',
    password      TEXT    NOT NULL DEFAULT '',
    modify_time   TEXT    NOT NULL,
    modify_at     INTEGER NOT NULL DEFAULT 0,
    create_time   TEXT    NOT NULL,
    version       INTEGER NOT NULL DEFAULT 0,
    UNIQUE (blog_identify)
);

CREATE TABLE IF NOT EXISTS md_books (
    book_id               INTEGER PRIMARY KEY,
    book_name             TEXT    NOT NULL DEFAULT '',
    item_id               INTEGER NOT NULL DEFAULT 1,
    identify              TEXT    NOT NULL DEFAULT '',
    auto_release          INTEGER NOT NULL DEFAULT 0,
    is_download           INTEGER NOT NULL DEFAULT 0,
    order_index           INTEGER NOT NULL DEFAULT 0,
    description           TEXT    NOT NULL DEFAULT '',
    publisher             TEXT    NOT NULL DEFAULT '',
    label                 TEXT    NOT NULL DEFAULT '',
    privately_owned       INTEGER NOT NULL DEFAULT 0,
    private_token         TEXT,
    book_password         TEXT,
    status                INTEGER NOT NULL DEFAULT 0,
    editor                TEXT    NOT NULL DEFAULT '',
    doc_count             INTEGER NOT NULL DEFAULT 0,
    comment_status        TEXT    NOT NULL DEFAULT 'open',
    comment_count         INTEGER NOT NULL DEFAULT 0,
    cover                 TEXT    NOT NULL DEFAULT '',
    theme                 TEXT    NOT NULL DEFAULT 'default',
    create_time           TEXT    NOT NULL,
    history_count         INTEGER NOT NULL DEFAULT 0,
    is_enable_share       INTEGER NOT NULL DEFAULT 0,
    member_id             INTEGER NOT NULL DEFAULT 0,
    modify_time           TEXT,
    version               INTEGER NOT NULL DEFAULT 0,
    is_use_first_document INTEGER NOT NULL DEFAULT 0,
    auto_save             INTEGER NOT NULL DEFAULT 0,
    print_state           INTEGER NOT NULL DEFAULT 1,
    UNIQUE (identify)
);

CREATE TABLE IF NOT EXISTS md_comments (
    comment_id    INTEGER PRIMARY KEY,
    floor         INTEGER NOT NULL DEFAULT 0,
    book_id       INTEGER NOT NULL DEFAULT 0,
    document_id   INTEGER NOT NULL DEFAULT 0,
    author        TEXT    NOT NULL DEFAULT '',
    member_id     INTEGER NOT NULL DEFAULT 0,
    ip_address    TEXT    NOT NULL DEFAULT '',
    comment_date  TEXT    NOT NULL,
    content       TEXT    NOT NULL DEFAULT '',
    approved      INTEGER NOT NULL DEFAULT 0,
    user_agent    TEXT    NOT NULL DEFAULT '',
    parent_id     INTEGER NOT NULL DEFAULT 0,
    agree_count   INTEGER NOT NULL DEFAULT 0,
    against_count INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS md_dingtalk_accounts (
    member_id        INTEGER NOT NULL DEFAULT -1,
    user_db_id       INTEGER PRIMARY KEY,
    dingtalk_user_id TEXT    NOT NULL DEFAULT '',
    create_time      TEXT    NOT NULL,
    create_at        INTEGER NOT NULL DEFAULT 0,
    last_login_time  TEXT,
    UNIQUE (dingtalk_user_id)
);

CREATE TABLE IF NOT EXISTS md_document_history (
    history_id    INTEGER PRIMARY KEY,
    action        TEXT    NOT NULL DEFAULT '',
    action_name   TEXT    NOT NULL DEFAULT '',
    document_id   INTEGER NOT NULL DEFAULT 0,
    document_name TEXT    NOT NULL DEFAULT '',
    parent_id     INTEGER NOT NULL DEFAULT 0,
    markdown      TEXT,
    content       TEXT,
    member_id     INTEGER NOT NULL DEFAULT 0,
    modify_time   TEXT    NOT NULL,
    modify_at     INTEGER NOT NULL DEFAULT 0,
    version       INTEGER NOT NULL DEFAULT 0,
    is_open       INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS md_documents (
    document_id    INTEGER PRIMARY KEY,
    document_name  TEXT    NOT NULL DEFAULT '',
    identify       TEXT    DEFAULT 'null',
    book_id        INTEGER NOT NULL DEFAULT 0,
    parent_id      INTEGER NOT NULL DEFAULT 0,
    order_sort     INTEGER NOT NULL DEFAULT 0,
    markdown       TEXT,
    markdown_theme TEXT    NOT NULL DEFAULT 'theme__light',
    release        TEXT,
    content        TEXT,
    create_time    TEXT    NOT NULL,
    member_id      INTEGER NOT NULL DEFAULT 0,
    modify_time    TEXT    NOT NULL,
    modify_at      INTEGER NOT NULL DEFAULT 0,
    version        INTEGER NOT NULL DEFAULT 0,
    is_open        INTEGER NOT NULL DEFAULT 0,
    view_count     INTEGER NOT NULL DEFAULT 0,
    UNIQUE (book_id, identify)
);

CREATE TABLE IF NOT EXISTS md_itemsets (
    item_id     INTEGER PRIMARY KEY,
    item_name   TEXT    NOT NULL DEFAULT '',
    item_key    TEXT    NOT NULL DEFAULT '',
    description TEXT,
    member_id   INTEGER NOT NULL DEFAULT 0,
    create_time TEXT    NOT NULL,
    modify_time TEXT,
    modify_at   INTEGER NOT NULL DEFAULT 0,
    UNIQUE (item_key)
);

CREATE TABLE IF NOT EXISTS md_label (
    label_id    INTEGER PRIMARY KEY,
    label_name  TEXT    NOT NULL DEFAULT '',
    book_number INTEGER NOT NULL DEFAULT 0,
    UNIQUE (label_name)
);

CREATE TABLE IF NOT EXISTS md_logs (
    log_id        INTEGER PRIMARY KEY,
    member_id     INTEGER NOT NULL DEFAULT 0,
    category      TEXT    NOT NULL DEFAULT 'operate',
    content       TEXT    NOT NULL,
    original_data TEXT    NOT NULL,
    present_data  TEXT    NOT NULL,
    create_time   TEXT    NOT NULL,
    user_agent    TEXT    NOT NULL DEFAULT '',
    ip_address    TEXT    NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS md_member_token (
    token_id  INTEGER PRIMARY KEY,
    member_id INTEGER NOT NULL DEFAULT 0,
    token     TEXT    NOT NULL DEFAULT '',
    email     TEXT    NOT NULL DEFAULT '',
    is_valid  INTEGER NOT NULL DEFAULT 0,
    valid_time TEXT,
    send_time  TEXT   NOT NULL
);

CREATE TABLE IF NOT EXISTS md_members (
    member_id       INTEGER PRIMARY KEY,
    account         TEXT    NOT NULL DEFAULT '',
    real_name       TEXT    NOT NULL DEFAULT '',
    password        TEXT    NOT NULL DEFAULT '',
    auth_method     TEXT    NOT NULL DEFAULT 'local',
    description     TEXT    NOT NULL DEFAULT '',
    email           TEXT    NOT NULL DEFAULT '',
    phone           TEXT,
    avatar          TEXT    NOT NULL DEFAULT '',
    role            INTEGER NOT NULL DEFAULT 1,
    status          INTEGER NOT NULL DEFAULT 0,
    create_time     TEXT    NOT NULL,
    create_at       INTEGER NOT NULL DEFAULT 0,
    last_login_time TEXT,
    UNIQUE (account),
    UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS md_migrations (
    migration_id INTEGER PRIMARY KEY,
    name         TEXT    NOT NULL DEFAULT '',
    statements   TEXT,
    status       TEXT    NOT NULL DEFAULT 'update',
    create_time  TEXT    NOT NULL,
    version      INTEGER NOT NULL DEFAULT 0,
    UNIQUE (version)
);

CREATE TABLE IF NOT EXISTS md_options (
    option_id    INTEGER PRIMARY KEY,
    option_title TEXT    NOT NULL DEFAULT '',
    option_name  TEXT    NOT NULL DEFAULT '',
    option_value TEXT,
    remark       TEXT,
    UNIQUE (option_name)
);

CREATE TABLE IF NOT EXISTS md_relationship (
    relationship_id INTEGER PRIMARY KEY,
    member_id       INTEGER NOT NULL DEFAULT 0,
    book_id         INTEGER NOT NULL DEFAULT 0,
    role_id         INTEGER NOT NULL DEFAULT 0,
    UNIQUE (member_id, book_id)
);

CREATE TABLE IF NOT EXISTS md_team_member (
    team_member_id INTEGER PRIMARY KEY,
    team_id        INTEGER NOT NULL DEFAULT 0,
    member_id      INTEGER NOT NULL DEFAULT 0,
    role_id        INTEGER NOT NULL DEFAULT 0,
    UNIQUE (team_id, member_id)
);

CREATE TABLE IF NOT EXISTS md_team_relationship (
    team_relationship_id INTEGER PRIMARY KEY,
    book_id              INTEGER NOT NULL DEFAULT 0,
    team_id              INTEGER NOT NULL DEFAULT 0,
    create_time          TEXT    NOT NULL,
    UNIQUE (team_id, book_id)
);

CREATE TABLE IF NOT EXISTS md_teams (
    team_id     INTEGER PRIMARY KEY,
    team_name   TEXT    NOT NULL DEFAULT '',
    member_id   INTEGER NOT NULL DEFAULT 0,
    is_delete   INTEGER NOT NULL DEFAULT 0,
    create_time TEXT    NOT NULL
);

CREATE TABLE IF NOT EXISTS md_templates (
    template_id      INTEGER PRIMARY KEY,
    template_name    TEXT    NOT NULL DEFAULT '',
    member_id        INTEGER NOT NULL DEFAULT 0,
    book_id          INTEGER NOT NULL DEFAULT 0,
    is_global        INTEGER NOT NULL DEFAULT 0,
    template_content TEXT,
    create_time      TEXT    NOT NULL,
    modify_time      TEXT    NOT NULL,
    modify_at        INTEGER NOT NULL DEFAULT 0,
    version          INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS md_workweixin_accounts (
    member_id          INTEGER NOT NULL DEFAULT -1,
    user_db_id         INTEGER PRIMARY KEY,
    workweixin_user_id TEXT    NOT NULL DEFAULT '',
    create_time        TEXT    NOT NULL,
    create_at          INTEGER NOT NULL DEFAULT 0,
    last_login_time    TEXT,
    UNIQUE (workweixin_user_id)
);

-- 普通索引
CREATE INDEX IF NOT EXISTS idx_doc_history_doc_id    ON md_document_history (document_id);
CREATE INDEX IF NOT EXISTS idx_doc_history_parent_id ON md_document_history (parent_id);
CREATE INDEX IF NOT EXISTS idx_docs_identify         ON md_documents (identify);
CREATE INDEX IF NOT EXISTS idx_docs_book_id          ON md_documents (book_id);
CREATE INDEX IF NOT EXISTS idx_docs_parent_id        ON md_documents (parent_id);
CREATE INDEX IF NOT EXISTS idx_docs_order_sort       ON md_documents (order_sort);
CREATE INDEX IF NOT EXISTS idx_members_role          ON md_members (role);
CREATE INDEX IF NOT EXISTS idx_member_token_token    ON md_member_token (token);
CREATE INDEX IF NOT EXISTS idx_blogs_member_id       ON md_blogs (member_id);
CREATE INDEX IF NOT EXISTS idx_templates_member_id   ON md_templates (member_id);
CREATE INDEX IF NOT EXISTS idx_templates_book_id     ON md_templates (book_id);
CREATE INDEX IF NOT EXISTS idx_dingtalk_member_id    ON md_dingtalk_accounts (member_id);
CREATE INDEX IF NOT EXISTS idx_workweixin_member_id  ON md_workweixin_accounts (member_id);
