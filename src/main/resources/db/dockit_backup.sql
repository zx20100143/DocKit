-- MySQL dump 10.13  Distrib 8.0.33, for Win64 (x86_64)
--
-- Host: localhost    Database: dockit_dev
-- ------------------------------------------------------
-- Server version	8.0.33

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `md_attachment`
--

DROP TABLE IF EXISTS `md_attachment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_attachment` (
  `attachment_id` int NOT NULL AUTO_INCREMENT,
  `book_id` int NOT NULL DEFAULT '0' COMMENT '所属book id',
  `document_id` int DEFAULT NULL COMMENT '所属文档id',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '文件名称',
  `file_path` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '文件路径',
  `file_size` double NOT NULL DEFAULT '0' COMMENT '文件大小 字节',
  `http_path` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '文件路径',
  `file_ext` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '文件后缀',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `create_at` int NOT NULL DEFAULT '0' COMMENT '创建人id',
  PRIMARY KEY (`attachment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_attachment`
--

LOCK TABLES `md_attachment` WRITE;
/*!40000 ALTER TABLE `md_attachment` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_attachment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_blogs`
--

DROP TABLE IF EXISTS `md_blogs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_blogs` (
  `blog_id` int NOT NULL AUTO_INCREMENT,
  `blog_title` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '文章标题',
  `blog_identify` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '文章标识',
  `order_index` int NOT NULL DEFAULT '0' COMMENT '排序序号',
  `member_id` int NOT NULL DEFAULT '0' COMMENT '所属用户',
  `blog_type` int NOT NULL DEFAULT '0' COMMENT '文章类型: 0普通文章/1 链接文章',
  `document_id` int NOT NULL DEFAULT '0' COMMENT '链接到的项目中的文档ID',
  `blog_excerpt` varchar(1500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '文章摘要',
  `blog_content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '文章内容',
  `blog_release` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '发布后的文章内容',
  `blog_status` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'publish' COMMENT '状态：publish为已发表-默认，draft:草稿，password :私人内容-不会被公开',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '文章密码',
  `modify_time` datetime NOT NULL COMMENT '最后修改时间',
  `modify_at` int NOT NULL DEFAULT '0' COMMENT '修改人id',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `version` bigint NOT NULL DEFAULT '0' COMMENT '版本号',
  PRIMARY KEY (`blog_id`),
  UNIQUE KEY `blog_identify` (`blog_identify`) USING BTREE,
  UNIQUE KEY `blog_id` (`blog_id`,`blog_identify`) USING BTREE,
  KEY `md_blogs_member_id` (`member_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_blogs`
--

LOCK TABLES `md_blogs` WRITE;
/*!40000 ALTER TABLE `md_blogs` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_blogs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_books`
--

DROP TABLE IF EXISTS `md_books`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_books` (
  `book_id` int NOT NULL AUTO_INCREMENT,
  `book_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '名称',
  `item_id` int NOT NULL DEFAULT '1' COMMENT '所属项目空间id',
  `identify` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '唯一标识',
  `auto_release` int NOT NULL DEFAULT '0' COMMENT '是否是自动发布 0 否/1 是',
  `is_download` int NOT NULL DEFAULT '0' COMMENT '是否开启下载功能 0 是/1 否',
  `order_index` int NOT NULL DEFAULT '0' COMMENT '排序',
  `description` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '项目描述',
  `publisher` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '发行公司',
  `label` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '所属标签',
  `privately_owned` int NOT NULL DEFAULT '0' COMMENT '项目私有： 0 公开/ 1 私有',
  `private_token` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '当项目是私有时的访问Token',
  `book_password` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '访问密码',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态：0 正常/1 已删除',
  `editor` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '默认的编辑器 markdown/html',
  `doc_count` int NOT NULL DEFAULT '0' COMMENT '包含文档数量',
  `comment_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'open' COMMENT '评论设置的状态:open 为允许所有人评论，closed 为不允许评论, group_only 仅允许参与者评论 ,registered_only 仅允许注册者评论.',
  `comment_count` int NOT NULL DEFAULT '0' COMMENT '评论数量',
  `cover` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '封面地址',
  `theme` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'default' COMMENT '主题风格',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `history_count` int NOT NULL DEFAULT '0' COMMENT '每个文档保存的历史记录数量，0 为不限制',
  `is_enable_share` int NOT NULL DEFAULT '0' COMMENT '是否启用分享，0启用/1不启用',
  `member_id` int NOT NULL DEFAULT '0' COMMENT '作者id',
  `modify_time` datetime DEFAULT NULL COMMENT '修改时间',
  `version` bigint NOT NULL DEFAULT '0' COMMENT '版本',
  `is_use_first_document` int NOT NULL DEFAULT '0' COMMENT '是否使用第一篇文章项目为默认首页,0 否/1 是',
  `auto_save` int NOT NULL DEFAULT '0' COMMENT '是否开启自动保存：0 否/1 是',
  `print_state` int NOT NULL DEFAULT '1' COMMENT '启用打印：0 否/1 是',
  PRIMARY KEY (`book_id`),
  UNIQUE KEY `identify` (`identify`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_books`
--

LOCK TABLES `md_books` WRITE;
/*!40000 ALTER TABLE `md_books` DISABLE KEYS */;
INSERT INTO `md_books` VALUES (1,'DocKit演示项目',1,'dockit',0,0,0,'这是一个DocKit演示项目，该项目是由系统初始化时自动创建。','','',0,'','',0,'markdown',1,'closed',0,'/static/images/book.jpg','default','2026-05-14 11:01:37',0,0,1,'2026-05-14 11:01:37',1778727696,0,0,0);
/*!40000 ALTER TABLE `md_books` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_comments`
--

DROP TABLE IF EXISTS `md_comments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_comments` (
  `comment_id` int NOT NULL AUTO_INCREMENT,
  `floor` int NOT NULL DEFAULT '0',
  `book_id` int NOT NULL DEFAULT '0',
  `document_id` int NOT NULL DEFAULT '0',
  `author` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `member_id` int NOT NULL DEFAULT '0',
  `ip_address` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `comment_date` datetime NOT NULL,
  `content` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `approved` int NOT NULL DEFAULT '0',
  `user_agent` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `parent_id` int NOT NULL DEFAULT '0',
  `agree_count` int NOT NULL DEFAULT '0',
  `against_count` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`comment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_comments`
--

LOCK TABLES `md_comments` WRITE;
/*!40000 ALTER TABLE `md_comments` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_comments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_dingtalk_accounts`
--

DROP TABLE IF EXISTS `md_dingtalk_accounts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_dingtalk_accounts` (
  `member_id` int NOT NULL DEFAULT '-1',
  `user_db_id` int NOT NULL AUTO_INCREMENT,
  `dingtalk_user_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL,
  `create_at` int NOT NULL DEFAULT '0',
  `last_login_time` datetime DEFAULT NULL,
  PRIMARY KEY (`user_db_id`),
  UNIQUE KEY `dingtalk_user_id` (`dingtalk_user_id`) USING BTREE,
  KEY `md_dingtalk_accounts_member_id` (`member_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_dingtalk_accounts`
--

LOCK TABLES `md_dingtalk_accounts` WRITE;
/*!40000 ALTER TABLE `md_dingtalk_accounts` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_dingtalk_accounts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_document_history`
--

DROP TABLE IF EXISTS `md_document_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_document_history` (
  `history_id` int NOT NULL AUTO_INCREMENT,
  `action` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT 'modify',
  `action_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '修改文档',
  `document_id` int NOT NULL DEFAULT '0' COMMENT '关联文档id',
  `document_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '关联文档id',
  `parent_id` int NOT NULL DEFAULT '0' COMMENT '父级文档id',
  `markdown` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '文档内容',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '文档内容',
  `member_id` int NOT NULL DEFAULT '0' COMMENT '作者id',
  `modify_time` datetime NOT NULL COMMENT '修改时间',
  `modify_at` int NOT NULL DEFAULT '0' COMMENT '修改人id',
  `version` bigint NOT NULL DEFAULT '0' COMMENT '版本',
  `is_open` int NOT NULL DEFAULT '0' COMMENT '是否展开子目录 0：阅读时关闭节点 1：阅读时展开节点 2：空目录 单击时会展开下级节点',
  PRIMARY KEY (`history_id`),
  KEY `md_document_history_document_id` (`document_id`) USING BTREE,
  KEY `md_document_history_parent_id` (`parent_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_document_history`
--

LOCK TABLES `md_document_history` WRITE;
/*!40000 ALTER TABLE `md_document_history` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_document_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_documents`
--

DROP TABLE IF EXISTS `md_documents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_documents` (
  `document_id` int NOT NULL AUTO_INCREMENT,
  `document_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '文档名称',
  `identify` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'null' COMMENT '唯一标识',
  `book_id` int NOT NULL DEFAULT '0' COMMENT '关联bools表主键',
  `parent_id` int NOT NULL DEFAULT '0' COMMENT '父级文档',
  `order_sort` int NOT NULL DEFAULT '0' COMMENT '排序从小到大排序',
  `markdown` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT 'markdown内容',
  `markdown_theme` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'theme__light' COMMENT 'markdown主题',
  `release` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '文章内容',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '文章内容',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `member_id` int NOT NULL DEFAULT '0' COMMENT '关系用户id',
  `modify_time` datetime NOT NULL COMMENT '修改时间',
  `modify_at` int NOT NULL DEFAULT '0' COMMENT '修改人id',
  `version` bigint NOT NULL DEFAULT '0' COMMENT '版本，关联历史文档里的version',
  `is_open` int NOT NULL DEFAULT '0' COMMENT '是否展开子目录 0：阅读时关闭节点 1：阅读时展开节点 2：空目录 单击时会展开下级节点',
  `view_count` int NOT NULL DEFAULT '0' COMMENT '浏览量',
  PRIMARY KEY (`document_id`),
  UNIQUE KEY `book_id` (`book_id`,`identify`) USING BTREE,
  KEY `md_documents_identify` (`identify`) USING BTREE,
  KEY `md_documents_book_id` (`book_id`) USING BTREE,
  KEY `md_documents_parent_id` (`parent_id`) USING BTREE,
  KEY `md_documents_order_sort` (`order_sort`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_documents`
--

LOCK TABLES `md_documents` WRITE;
/*!40000 ALTER TABLE `md_documents` DISABLE KEYS */;
INSERT INTO `md_documents` VALUES (1,'空白文档','dockit-1hbqfda9gd7b0',1,0,1,'','','','','2026-05-14 11:01:37',1,'2026-05-14 11:01:37',0,1778727696,0,0);
/*!40000 ALTER TABLE `md_documents` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_itemsets`
--

DROP TABLE IF EXISTS `md_itemsets`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_itemsets` (
  `item_id` int NOT NULL AUTO_INCREMENT,
  `item_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '项目空间名称',
  `item_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '项目空间标识',
  `description` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '描述',
  `member_id` int NOT NULL DEFAULT '0' COMMENT '所属用户',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `modify_time` datetime DEFAULT NULL COMMENT '修改时间',
  `modify_at` int NOT NULL DEFAULT '0' COMMENT '修改人id',
  PRIMARY KEY (`item_id`),
  UNIQUE KEY `item_key` (`item_key`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_itemsets`
--

LOCK TABLES `md_itemsets` WRITE;
/*!40000 ALTER TABLE `md_itemsets` DISABLE KEYS */;
INSERT INTO `md_itemsets` VALUES (1,'默认项目空间','f6ie7R8DK3JnCYRj','',1,'2026-05-14 11:01:37','2026-05-14 11:01:37',0);
/*!40000 ALTER TABLE `md_itemsets` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_label`
--

DROP TABLE IF EXISTS `md_label`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_label` (
  `label_id` int NOT NULL AUTO_INCREMENT COMMENT '项目标签id',
  `label_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '项目标签名称',
  `book_number` int NOT NULL DEFAULT '0' COMMENT '包涵项目数量',
  PRIMARY KEY (`label_id`),
  UNIQUE KEY `label_name` (`label_name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_label`
--

LOCK TABLES `md_label` WRITE;
/*!40000 ALTER TABLE `md_label` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_label` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_logs`
--

DROP TABLE IF EXISTS `md_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_logs` (
  `log_id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` int NOT NULL DEFAULT '0',
  `category` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'operate',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `original_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `present_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
  `create_time` datetime NOT NULL,
  `user_agent` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `ip_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  PRIMARY KEY (`log_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_logs`
--

LOCK TABLES `md_logs` WRITE;
/*!40000 ALTER TABLE `md_logs` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_member_token`
--

DROP TABLE IF EXISTS `md_member_token`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_member_token` (
  `token_id` int NOT NULL AUTO_INCREMENT,
  `member_id` int NOT NULL DEFAULT '0',
  `token` varchar(150) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `is_valid` tinyint(1) NOT NULL DEFAULT '0',
  `valid_time` datetime DEFAULT NULL,
  `send_time` datetime NOT NULL,
  PRIMARY KEY (`token_id`),
  KEY `md_member_token_token` (`token`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_member_token`
--

LOCK TABLES `md_member_token` WRITE;
/*!40000 ALTER TABLE `md_member_token` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_member_token` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_members`
--

DROP TABLE IF EXISTS `md_members`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_members` (
  `member_id` int NOT NULL AUTO_INCREMENT,
  `account` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '登录名',
  `real_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '真实姓名',
  `password` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '密码',
  `auth_method` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'local' COMMENT '授权方式 local:本地校验 ldap：LDAP用户校验',
  `description` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '描述',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '邮箱',
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT 'null' COMMENT '手机',
  `avatar` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '头像',
  `role` int NOT NULL DEFAULT '1' COMMENT '用户角色： 0：超级管理员 1：管理员 2：普通用户 3：只读用户',
  `status` int NOT NULL DEFAULT '0' COMMENT '状态  0：启用 1：禁用',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `create_at` int NOT NULL DEFAULT '0' COMMENT '创建人id',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  PRIMARY KEY (`member_id`),
  UNIQUE KEY `account` (`account`) USING BTREE,
  UNIQUE KEY `email` (`email`) USING BTREE,
  KEY `md_members_role` (`role`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_members`
--

LOCK TABLES `md_members` WRITE;
/*!40000 ALTER TABLE `md_members` DISABLE KEYS */;
INSERT INTO `md_members` VALUES (1,'admin','','$2a$12$I77U4k.dXkrMsM87nfSnN.NPd7W/86HLurx14ACX9Cl.nhUr07YUe','local','','admin@iminho.me','','/static/images/headimgurl.jpg',0,0,'2026-05-14 11:01:37',0,'2026-05-14 15:05:06');
/*!40000 ALTER TABLE `md_members` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_migrations`
--

DROP TABLE IF EXISTS `md_migrations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_migrations` (
  `migration_id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `statements` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci,
  `status` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT 'update',
  `create_time` datetime NOT NULL,
  `version` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`migration_id`),
  UNIQUE KEY `version` (`version`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_migrations`
--

LOCK TABLES `md_migrations` WRITE;
/*!40000 ALTER TABLE `md_migrations` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_migrations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_options`
--

DROP TABLE IF EXISTS `md_options`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_options` (
  `option_id` int NOT NULL AUTO_INCREMENT,
  `option_title` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `option_name` varchar(80) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `option_value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci,
  `remark` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci,
  PRIMARY KEY (`option_id`),
  UNIQUE KEY `option_name` (`option_name`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_options`
--

LOCK TABLES `md_options` WRITE;
/*!40000 ALTER TABLE `md_options` DISABLE KEYS */;
INSERT INTO `md_options` VALUES (1,'是否启用注册','ENABLED_REGISTER','false',''),(2,'是否启用文档历史','ENABLE_DOCUMENT_HISTORY','true',''),(3,'是否启用验证码','ENABLED_CAPTCHA','false',''),(4,'启用匿名访问','ENABLE_ANONYMOUS','false',''),(5,'站点名称','SITE_NAME','DocKit文档管理系统',''),(6,'站点描述','site_description','DocKit 是一款针对IT团队开发的简单好用的文档管理系统，可以用来储存日常接口文档，数据库字典，手册说明等文档。内置项目管理，用户管理，权限管理等功能，支持Markdown和富文本两种编辑器，能够满足大部分中小团队的文档管理需求。',''),(7,'域名备案','site_beian','',''),(8,'站点语言','language','zh-cn','');
/*!40000 ALTER TABLE `md_options` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_relationship`
--

DROP TABLE IF EXISTS `md_relationship`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_relationship` (
  `relationship_id` int NOT NULL AUTO_INCREMENT,
  `member_id` int NOT NULL DEFAULT '0' COMMENT '作者id',
  `book_id` int NOT NULL DEFAULT '0' COMMENT '所属项目id',
  `role_id` int NOT NULL DEFAULT '0' COMMENT '角色-配置文件里写死：0 创始人-不能被移除 / 1 管理员/2 编辑者/3 观察者',
  PRIMARY KEY (`relationship_id`),
  UNIQUE KEY `member_id` (`member_id`,`book_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_relationship`
--

LOCK TABLES `md_relationship` WRITE;
/*!40000 ALTER TABLE `md_relationship` DISABLE KEYS */;
INSERT INTO `md_relationship` VALUES (1,1,1,0);
/*!40000 ALTER TABLE `md_relationship` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_team_member`
--

DROP TABLE IF EXISTS `md_team_member`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_team_member` (
  `team_member_id` int NOT NULL AUTO_INCREMENT,
  `team_id` int NOT NULL DEFAULT '0' COMMENT '团队id',
  `member_id` int NOT NULL DEFAULT '0' COMMENT '成员id',
  `role_id` int NOT NULL DEFAULT '0' COMMENT 'RoleId 角色：0 创始人-创始人不能被移除 / 1 管理员/2 编辑者/3 观察者',
  PRIMARY KEY (`team_member_id`),
  UNIQUE KEY `team_id` (`team_id`,`member_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_team_member`
--

LOCK TABLES `md_team_member` WRITE;
/*!40000 ALTER TABLE `md_team_member` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_team_member` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_team_relationship`
--

DROP TABLE IF EXISTS `md_team_relationship`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_team_relationship` (
  `team_relationship_id` int NOT NULL AUTO_INCREMENT,
  `book_id` int NOT NULL DEFAULT '0' COMMENT '项目id',
  `team_id` int NOT NULL DEFAULT '0' COMMENT '团队id',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`team_relationship_id`),
  UNIQUE KEY `team_id` (`team_id`,`book_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_team_relationship`
--

LOCK TABLES `md_team_relationship` WRITE;
/*!40000 ALTER TABLE `md_team_relationship` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_team_relationship` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_teams`
--

DROP TABLE IF EXISTS `md_teams`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_teams` (
  `team_id` int NOT NULL AUTO_INCREMENT,
  `team_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '' COMMENT '团队名称',
  `member_id` int NOT NULL DEFAULT '0' COMMENT '创建人id',
  `is_delete` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否删除 false：否 true：是',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`team_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_teams`
--

LOCK TABLES `md_teams` WRITE;
/*!40000 ALTER TABLE `md_teams` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_teams` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_templates`
--

DROP TABLE IF EXISTS `md_templates`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_templates` (
  `template_id` int NOT NULL AUTO_INCREMENT,
  `template_name` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `member_id` int NOT NULL DEFAULT '0',
  `book_id` int NOT NULL DEFAULT '0',
  `is_global` int NOT NULL DEFAULT '0',
  `template_content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci,
  `create_time` datetime NOT NULL,
  `modify_time` datetime NOT NULL,
  `modify_at` int NOT NULL DEFAULT '0',
  `version` bigint NOT NULL DEFAULT '0',
  PRIMARY KEY (`template_id`),
  KEY `md_templates_member_id` (`member_id`) USING BTREE,
  KEY `md_templates_book_id` (`book_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_templates`
--

LOCK TABLES `md_templates` WRITE;
/*!40000 ALTER TABLE `md_templates` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_templates` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `md_workweixin_accounts`
--

DROP TABLE IF EXISTS `md_workweixin_accounts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `md_workweixin_accounts` (
  `member_id` int NOT NULL DEFAULT '-1',
  `user_db_id` int NOT NULL AUTO_INCREMENT,
  `workweixin_user_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL DEFAULT '',
  `create_time` datetime NOT NULL,
  `create_at` int NOT NULL DEFAULT '0',
  `last_login_time` datetime DEFAULT NULL,
  PRIMARY KEY (`user_db_id`),
  UNIQUE KEY `workweixin_user_id` (`workweixin_user_id`) USING BTREE,
  KEY `md_workweixin_accounts_member_id` (`member_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `md_workweixin_accounts`
--

LOCK TABLES `md_workweixin_accounts` WRITE;
/*!40000 ALTER TABLE `md_workweixin_accounts` DISABLE KEYS */;
/*!40000 ALTER TABLE `md_workweixin_accounts` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-05-14 17:49:30
