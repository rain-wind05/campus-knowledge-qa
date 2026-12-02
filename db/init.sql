-- 校园知识库问答系统 - 数据库初始化
-- 方式一（推荐）：让应用自动建表。只需创建空数据库，无需执行本文件的建表部分。
-- 方式二：手动建表时执行本文件全部内容。

CREATE DATABASE IF NOT EXISTS campus_kb
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE campus_kb;

CREATE TABLE IF NOT EXISTS knowledge (
  id BIGINT NOT NULL AUTO_INCREMENT,
  title VARCHAR(200) NOT NULL,
  question TEXT NOT NULL,
  answer TEXT NOT NULL,
  category VARCHAR(50) NOT NULL,
  keywords VARCHAR(500) DEFAULT NULL,
  view_count INT NOT NULL DEFAULT 0,
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
