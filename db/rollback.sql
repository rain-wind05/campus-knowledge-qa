-- 校园知识库问答系统回滚脚本
-- 用途：删除本系统创建的数据表，不影响 MySQL 中其他数据库和表
-- 执行前请确认当前连接的数据库是 campus_kb：
--   USE campus_kb;
-- 警告：执行后预置知识数据将永久丢失，且应用无法启动检索功能。

DROP TABLE IF EXISTS knowledge;
