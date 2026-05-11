# 数据库配置指南

## ⚠️ 重要：请先执行此步骤！

在访问论坛广场之前，必须先执行数据库脚本创建必要的表。

## 📋 执行步骤

### 方法一：使用 MySQL 客户端工具（推荐）

1. **打开 MySQL 客户端工具**
   - Navicat for MySQL
   - phpMyAdmin
   - MySQL Workbench
   - HeidiSQL
   - 或其他任意 MySQL 管理工具

2. **连接到数据库**
   ```
   主机: localhost
   端口: 3306
   用户名: root
   密码: 111111
   数据库: shengda
   ```

3. **执行 SQL 脚本**
   - 打开文件：`sql/forum_square.sql`
   - 复制全部内容
   - 在查询窗口中粘贴并执行

4. **验证执行结果**
   执行以下 SQL 确认表已创建：
   ```sql
   USE shengda;
   SHOW TABLES LIKE 'post_%';
   ```
   
   应该看到：
   - post_like
   - post_view

5. **查看测试数据**
   ```sql
   SELECT * FROM tie ORDER BY tie_create_time DESC LIMIT 10;
   ```

### 方法二：使用命令行（如果可用）

如果你的系统中有 MySQL 命令行工具：

```bash
mysql -u root -p111111 shengda < sql\forum_square.sql
```

或者进入 MySQL 后执行：

```bash
mysql -u root -p111111
```

然后：
```sql
USE shengda;
source C:/Users/SD/Downloads/campusforum/sql/forum_square.sql;
```

### 方法三：手动执行（备选）

如果上述方法都不可用，可以手动在 MySQL 客户端中逐条执行 `sql/forum_square.sql` 中的 SQL 语句。

## 📊 脚本内容说明

该脚本会创建：

### 1. post_like 表（点赞记录）
```sql
CREATE TABLE IF NOT EXISTS `post_like` (
  `like_id` INT AUTO_INCREMENT PRIMARY KEY,
  `tie_id` INT NOT NULL,
  `user_name` VARCHAR(50) NOT NULL,
  `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY `uk_tie_user` (`tie_id`, `user_name`)
);
```

### 2. post_view 表（浏览记录）
```sql
CREATE TABLE IF NOT EXISTS `post_view` (
  `view_id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `tie_id` INT NOT NULL,
  `user_name` VARCHAR(50),
  `view_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 3. 测试数据（4条帖子）
- 期末复习资料分享（学习类）
- 食堂新开了一家麻辣烫（生活类）
- Vue3 组合式 API 入门指南（技术类）
- 二手教材出售（二手类）

## ✅ 验证清单

执行完成后，请确认：

- [ ] post_like 表已创建
- [ ] post_view 表已创建
- [ ] tie 表中有至少 4 条测试数据
- [ ] 无 SQL 错误提示

## ❓ 常见问题

**Q: 提示表已存在？**
A: 脚本使用了 `IF NOT EXISTS`，可以安全重复执行。

**Q: 提示外键约束错误？**
A: 确保 `tie` 表和 `user` 表已存在（应在 `database.sql` 中创建）。

**Q: 看不到测试数据？**
A: 检查是否选择了正确的数据库 `USE shengda;`

## 🎯 下一步

数据库配置完成后，重启后端服务：

```bash
cd C:\Users\SD\Downloads\campusforum
set "JAVA_HOME=C:\Program Files\Java\jdk-17.0.2"
call mvnw.cmd spring-boot:run
```

然后访问：http://localhost:5173/forum

---

**提示**：如果你不确定如何执行，请联系项目管理员或使用图形化 MySQL 工具。
