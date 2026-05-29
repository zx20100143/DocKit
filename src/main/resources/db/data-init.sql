-- DocKit 初始数据（lite 模式首次启动自动写入）
-- 所有语句使用 INSERT OR IGNORE，保证多次启动幂等

-- 默认管理员账号：admin / 123456
INSERT OR IGNORE INTO md_members VALUES (1,'admin','','$2a$12$I77U4k.dXkrMsM87nfSnN.NPd7W/86HLurx14ACX9Cl.nhUr07YUe','local','','admin@iminho.me',NULL,'/static/images/headimgurl.jpg',0,0,'2026-05-14 11:01:37',0,'2026-05-14 11:01:37');

-- 默认项目空间
INSERT OR IGNORE INTO md_itemsets VALUES (1,'默认项目空间','f6ie7R8DK3JnCYRj','',1,'2026-05-14 11:01:37','2026-05-14 11:01:37',0);

-- 默认演示知识库
INSERT OR IGNORE INTO md_books VALUES (1,'DocKit演示项目',1,'dockit',0,0,0,'这是一个DocKit演示项目，该项目是由系统初始化时自动创建。','','',0,'','',0,'markdown',1,'closed',0,'/static/images/book.jpg','default','2026-05-14 11:01:37',0,0,1,'2026-05-14 11:01:37',1778727696,0,0,0);

-- 默认文档
INSERT OR IGNORE INTO md_documents VALUES (1,'空白文档','dockit-1hbqfda9gd7b0',1,0,1,'','','','','2026-05-14 11:01:37',1,'2026-05-14 11:01:37',0,1778727696,0,0);

-- admin 是演示知识库的创始人
INSERT OR IGNORE INTO md_relationship VALUES (1,1,1,0);

-- 站点系统配置
INSERT OR IGNORE INTO md_options VALUES (1,'是否启用注册','ENABLED_REGISTER','false','');
INSERT OR IGNORE INTO md_options VALUES (2,'是否启用文档历史','ENABLE_DOCUMENT_HISTORY','true','');
INSERT OR IGNORE INTO md_options VALUES (3,'是否启用验证码','ENABLED_CAPTCHA','false','');
INSERT OR IGNORE INTO md_options VALUES (4,'启用匿名访问','ENABLE_ANONYMOUS','false','');
INSERT OR IGNORE INTO md_options VALUES (5,'站点名称','SITE_NAME','DocKit文档管理系统','');
INSERT OR IGNORE INTO md_options VALUES (6,'站点描述','site_description','DocKit 是一款针对IT团队开发的简单好用的文档管理系统，可以用来储存日常接口文档，数据库字典，手册说明等文档。内置项目管理，用户管理，权限管理等功能，支持Markdown和富文本两种编辑器，能够满足大部分中小团队的文档管理需求。','');
INSERT OR IGNORE INTO md_options VALUES (7,'域名备案','site_beian','','');
INSERT OR IGNORE INTO md_options VALUES (8,'站点语言','language','zh-cn','');
