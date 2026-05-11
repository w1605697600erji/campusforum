# 论坛广场功能部署说明

## 📋 功能概述

已成功添加论坛广场功能，包括：
- ✅ 帖子列表展示（支持分类筛选）
- ✅ 分页功能
- ✅ 发帖功能
- ✅ 帖子统计（回复数、点赞数、浏览数）
- ✅ 热门话题
- ✅ 活跃用户
- ✅ 论坛统计

## 🗄️ 数据库配置

### 1. 执行 SQL 脚本

请在 MySQL 中执行以下 SQL 脚本创建所需的表：

```bash
mysql -u root -p111111 shengda < sql/forum_square.sql
```

或者在 MySQL 客户端工具（如 Navicat、phpMyAdmin、MySQL Workbench）中打开并执行 `sql/forum_square.sql` 文件。

该脚本会创建：
- `post_like` 表：帖子点赞记录
- `post_view` 表：帖子浏览记录
- 插入 4 条测试帖子数据

### 2. 验证表是否创建成功

```sql
USE shengda;
SHOW TABLES LIKE 'post_%';
```

应该看到：
- post_like
- post_view

## 🚀 启动服务

### 后端服务（已运行）
```bash
cd C:\Users\SD\Downloads\campusforum
set "JAVA_HOME=C:\Program Files\Java\jdk-17.0.2"
call mvnw.cmd spring-boot:run
```

后端运行在：http://localhost:9000

### 前端服务（已运行）
```bash
cd C:\Users\SD\Downloads\campusforum\frontend
npm run dev
```

前端运行在：http://localhost:5173

## 🎨 访问论坛广场

1. 打开浏览器访问：http://localhost:5173/forum
2. 或者从首页导航栏点击"论坛广场"链接

## 📁 新增文件清单

### 后端文件
- `src/main/java/com/demo/entity/Post.java` - 帖子实体类
- `src/main/java/com/demo/mapper/PostMapper.java` - Mapper 接口
- `src/main/resources/mapper/PostMapper.xml` - MyBatis XML 映射
- `src/main/java/com/demo/service/PostService.java` - Service 层
- `src/main/java/com/demo/controller/PostController.java` - Controller 层

### 前端文件
- `frontend/src/api/post.js` - 帖子 API 接口
- `frontend/src/views/ForumSquare.vue` - 论坛广场页面

### 修改文件
- `frontend/src/router/index.js` - 添加论坛广场路由
- `frontend/src/views/Home.vue` - 导航栏添加论坛广场入口

### SQL 文件
- `sql/forum_square.sql` - 数据库表和测试数据

## 🔧 API 接口

### 1. 获取帖子列表
```
GET /api/posts?category=学习&page=1&pageSize=10
```

参数：
- category: 分类（可选）- 学习/生活/技术/二手
- page: 页码（默认 1）
- pageSize: 每页数量（默认 10）

### 2. 获取帖子详情
```
GET /api/posts/{postId}
```

### 3. 创建帖子
```
POST /api/posts
Content-Type: application/json

{
  "postTitle": "帖子标题",
  "postContent": "帖子内容",
  "category": "学习",
  "userName": "admin"
}
```

## 🎯 功能特点

1. **延续现有设计风格**
   - 使用相同的配色方案（玫瑰红、琥珀黄、蓝色、翡翠绿）
   - 一致的卡片布局和阴影效果
   - 相同的字体和间距规范

2. **完整的交互体验**
   - 分类筛选（全部/学习/生活/技术/二手）
   - 分页浏览
   - 发帖对话框
   - 实时统计显示

3. **响应式设计**
   - 支持桌面端和移动端
   - 侧边栏在小屏幕自动隐藏

## 📝 注意事项

1. 确保数据库中存在 `tie` 表（帖子表）
2. 确保已执行 `forum_square.sql` 创建点赞和浏览表
3. 首次使用时建议插入测试数据查看效果
4. 帖子详情页功能预留了接口，后续可扩展

## 🐛 常见问题

**Q: 看不到帖子数据？**
A: 请确保已执行 SQL 脚本插入测试数据，或者自己发布一些帖子。

**Q: 发帖失败？**
A: 检查后端服务是否正常运行，查看浏览器控制台和后端日志的错误信息。

**Q: 样式不一致？**
A: 清除浏览器缓存后刷新页面。
