# 论坛广场功能完善方案

## 📋 目录
- [一、当前状态分析](#一当前状态分析)
- [二、功能完善规划](#二功能完善规划)
- [三、技术架构优化](#三技术架构优化)
- [四、UI/UX 改进方案](#四uiux-改进方案)
- [五、数据库优化](#五数据库优化)
- [六、性能优化](#六性能优化)
- [七、安全加固](#七安全加固)
- [八、测试计划](#八测试计划)
- [九、开发优先级](#九开发优先级)
- [十、实施路线图](#十实施路线图)

---

## 一、当前状态分析

### ✅ 已完成功能

#### 后端
- [x] Post 实体类
- [x] PostMapper 数据访问层
- [x] PostService 业务逻辑层
- [x] PostController REST API
- [x] 帖子列表查询（分页、分类筛选）
- [x] 帖子详情查询
- [x] 创建帖子
- [x] 浏览量统计
- [x] 点赞数统计
- [x] 回复数统计

#### 前端
- [x] ForumSquare.vue 页面
- [x] 帖子列表展示
- [x] 分类筛选（全部/学习/生活/技术/二手）
- [x] 分页功能
- [x] 发帖对话框
- [x] 侧边栏（用户信息、热门话题、活跃用户、论坛统计）
- [x] 响应式设计
- [x] 路由配置
- [x] API 接口封装

#### 数据库
- [x] tie 表（帖子表，已存在）
- [x] reply 表（回复表，已存在）
- [x] post_like 表（点赞表）
- [x] post_view 表（浏览记录表）
- [x] 测试数据

### ❌ 待完善功能

#### 核心功能缺失
1. **帖子详情页** - 仅预留接口，未实现
2. **回复功能** - 无法查看和发布回复
3. **点赞功能** - 仅统计，无法实际操作
4. **编辑/删除帖子** - 缺少管理功能
5. **搜索功能** - 无法搜索帖子
6. **图片上传** - 发帖不支持图片
7. **富文本编辑器** - 仅支持纯文本

#### 用户体验问题
1. **加载状态** - 部分操作缺少 loading 提示
2. **错误处理** - 错误提示不够友好
3. **空状态** - 部分场景缺少空状态提示
4. **无限滚动** - 仅支持分页，无懒加载
5. **骨架屏** - 加载时无占位效果

#### 性能问题
1. **N+1 查询** - 帖子列表可能存在性能问题
2. **缓存缺失** - 无 Redis 缓存
3. **图片优化** - 无图片压缩和 CDN
4. **前端打包** - 未做代码分割和懒加载

#### 安全问题
1. **XSS 防护** - 帖子内容未过滤
2. **SQL 注入** - 虽有 MyBatis 但需审查
3. **权限控制** - 未验证帖子所有者
4. **频率限制** - 无防刷机制
5. **敏感词过滤** - 无内容审核

---

## 二、功能完善规划

### 阶段一：核心功能补全（P0 - 高优先级）

#### 1. 帖子详情页
**目标**：实现完整的帖子阅读体验

**功能清单**：
- [ ] 帖子完整内容展示
- [ ] 作者信息卡片
- [ ] 发布时间、分类标签
- [ ] 点赞、收藏、分享按钮
- [ ] 回复列表展示
- [ ] 回复框（支持嵌套回复）
- [ ] 相关推荐帖子

**技术方案**：
```
前端：ForumPostDetail.vue
路由：/forum/post/:postId
API：GET /api/posts/{id}, GET /api/posts/{id}/replies
```

**UI 设计**：
- 延续现有卡片风格
- 左侧主内容区（70%），右侧推荐区（30%）
- 回复采用楼层式布局
- 支持@用户高亮显示

#### 2. 回复功能
**目标**：实现完整的互动体系

**功能清单**：
- [ ] 发布回复
- [ ] 回复列表（按时间排序）
- [ ] 回复点赞
- [ ] @用户功能
- [ ] 回复编辑/删除（仅作者和管理员）
- [ ] 回复通知

**数据库扩展**：
```sql
ALTER TABLE reply ADD COLUMN parent_reply_id INT COMMENT '父回复ID';
ALTER TABLE reply ADD COLUMN like_count INT DEFAULT 0 COMMENT '点赞数';
CREATE INDEX idx_parent_reply ON reply(parent_reply_id);
```

**API 设计**：
```
POST /api/posts/{postId}/replies      # 发布回复
GET  /api/posts/{postId}/replies      # 获取回复列表
PUT  /api/replies/{replyId}           # 编辑回复
DELETE /api/replies/{replyId}         # 删除回复
POST /api/replies/{replyId}/like      # 点赞回复
```

#### 3. 点赞功能
**目标**：实现用户交互反馈

**功能清单**：
- [ ] 点赞/取消点赞
- [ ] 实时显示点赞数
- [ ] 防止重复点赞
- [ ] 点赞动画效果
- [ ] 我的点赞列表

**API 设计**：
```
POST   /api/posts/{postId}/like       # 点赞帖子
DELETE /api/posts/{postId}/like       # 取消点赞
GET    /api/users/{userName}/likes    # 获取用户点赞列表
```

**前端实现**：
```javascript
// 乐观更新，提升用户体验
const toggleLike = async (postId) => {
  const isLiked = likedPosts.value.has(postId)
  
  // 立即更新 UI
  if (isLiked) {
    likedPosts.value.delete(postId)
    post.likeCount--
  } else {
    likedPosts.value.add(postId)
    post.likeCount++
  }
  
  // 异步请求
  try {
    await toggleLikeAPI(postId)
  } catch (error) {
    // 失败则回滚
    ElMessage.error('操作失败')
  }
}
```

#### 4. 帖子管理（编辑/删除）
**目标**：提供内容管理能力

**功能清单**：
- [ ] 编辑自己的帖子
- [ ] 删除自己的帖子
- [ ] 管理员可删除任意帖子
- [ ] 删除确认对话框
- [ ] 操作日志记录

**权限控制**：
```java
// Service 层权限验证
public void deletePost(Integer postId, String userName, String userRole) {
    Post post = postMapper.getPostById(postId);
    if (post == null) {
        throw new BusinessException("帖子不存在");
    }
    
    // 仅作者或管理员可删除
    if (!post.getUserName().equals(userName) && !"admin".equals(userRole) && !"boss".equals(userRole)) {
        throw new BusinessException("无权删除此帖子");
    }
    
    postMapper.deletePost(postId);
}
```

### 阶段二：增强功能（P1 - 中优先级）

#### 5. 搜索功能
**目标**：快速找到感兴趣的内容

**功能清单**：
- [ ] 关键词搜索（标题、内容）
- [ ] 高级搜索（分类、时间范围、作者）
- [ ] 搜索建议（自动补全）
- [ ] 搜索历史记录
- [ ] 热门搜索排行

**技术方案**：
```
简单方案：MySQL LIKE 查询
优化方案：Elasticsearch 全文检索
```

**API 设计**：
```
GET /api/posts/search?keyword=xxx&category=学习&page=1
GET /api/search/suggestions?keyword=xxx  # 搜索建议
GET /api/search/hot                      # 热门搜索
```

#### 6. 图片上传
**目标**：支持图文并茂的帖子

**功能清单**：
- [ ] 单图/多图上传
- [ ] 图片预览
- [ ] 图片压缩
- [ ] 拖拽上传
- [ ] 粘贴上传
- [ ] 图片水印

**技术方案**：
```
存储：本地文件系统 / OSS（阿里云/腾讯云）
压缩：Thumbnailator / TinyPNG API
格式：WebP（优先）、JPG、PNG
```

**数据库扩展**：
```sql
CREATE TABLE post_image (
  image_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  post_id INT NOT NULL,
  image_url VARCHAR(500) NOT NULL,
  thumbnail_url VARCHAR(500),
  file_size BIGINT,
  width INT,
  height INT,
  upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (post_id) REFERENCES tie(tie_id) ON DELETE CASCADE
);
```

#### 7. 富文本编辑器
**目标**：提供更好的内容编辑体验

**技术方案**：
```
推荐：WangEditor 5.x（轻量、易用）
备选：TinyMCE、Quill、CKEditor
```

**功能特性**：
- [ ] 标题、段落、列表
- [ ] 加粗、斜体、下划线
- [ ] 插入图片、链接
- [ ] 代码块（语法高亮）
- [ ] 引用、表格
- [ ] 表情符号

**前端集成**：
```vue
<template>
  <div ref="editorRef"></div>
</template>

<script setup>
import WangEditor from 'wangeditor'

const editorRef = ref(null)
let editor = null

onMounted(() => {
  editor = new WangEditor(editorRef.value)
  editor.config.placeholder = '请输入帖子内容...'
  editor.create()
})

onBeforeUnmount(() => {
  editor.destroy()
})
</script>
```

#### 8. 收藏功能
**目标**：方便用户保存感兴趣的内容

**功能清单**：
- [ ] 收藏/取消收藏
- [ ] 我的收藏列表
- [ ] 收藏夹分类
- [ ] 收藏数统计

**数据库设计**：
```sql
CREATE TABLE post_favorite (
  favorite_id BIGINT AUTO_INCREMENT PRIMARY KEY,
  post_id INT NOT NULL,
  user_name VARCHAR(50) NOT NULL,
  folder_name VARCHAR(50) DEFAULT '默认' COMMENT '收藏夹名称',
  create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_post_user (post_id, user_name),
  INDEX idx_user (user_name),
  FOREIGN KEY (post_id) REFERENCES tie(tie_id) ON DELETE CASCADE,
  FOREIGN KEY (user_name) REFERENCES user(user_name) ON DELETE CASCADE
);
```

### 阶段三：优化功能（P2 - 低优先级）

#### 9. 消息通知
**目标**：实时推送互动消息

**功能清单**：
- [ ] 回复通知
- [ ] 点赞通知
- [ ] @我通知
- [ ] 系统公告
- [ ] 未读消息标记
- [ ] WebSocket 实时推送

**技术方案**：
```
WebSocket + STOMP 协议
或使用第三方服务：极光推送、个推
```

#### 10. 用户主页
**目标**：展示用户个人信息和内容

**功能清单**：
- [ ] 用户基本信息
- [ ] 头像上传
- [ ] 个人简介编辑
- [ ] 我的帖子
- [ ] 我的回复
- [ ] 我的点赞
- [ ] 我的收藏

#### 11. 举报功能
**目标**：维护社区秩序

**功能清单**：
- [ ] 举报帖子/回复
- [ ] 举报原因选择
- [ ] 后台审核
- [ ] 自动屏蔽可疑内容

#### 12. 数据分析
**目标**：了解用户行为和社区健康度

**功能清单**：
- [ ] 每日活跃用户
- [ ] 帖子发布趋势
- [ ] 热门分类统计
- [ ] 用户留存率
- [ ] 可视化报表（ECharts）

---

## 三、技术架构优化

### 后端优化

#### 1. 统一异常处理
**现状**：各 Controller 独立处理异常

**优化方案**：
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        return Result.error(e.getCode(), e.getMessage());
    }
    
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error("系统繁忙，请稍后重试");
    }
}
```

#### 2. 参数校验
**现状**：手动校验参数

**优化方案**：使用 JSR-303 注解
```java
@Data
public class CreatePostRequest {
    @NotBlank(message = "标题不能为空")
    @Length(min = 5, max = 200, message = "标题长度在5-200字符")
    private String postTitle;
    
    @NotBlank(message = "内容不能为空")
    @Length(min = 10, max = 5000, message = "内容长度在10-5000字符")
    private String postContent;
    
    @NotBlank(message = "分类不能为空")
    private String category;
}
```

#### 3. AOP 日志记录
**目标**：记录关键操作日志

```java
@Aspect
@Component
public class OperationLogAspect {
    
    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint point, OperationLog operationLog) {
        long start = System.currentTimeMillis();
        
        try {
            Object result = point.proceed();
            long duration = System.currentTimeMillis() - start;
            
            // 记录成功日志
            log.info("操作: {}, 耗时: {}ms", operationLog.value(), duration);
            return result;
        } catch (Throwable e) {
            log.error("操作失败: {}", operationLog.value(), e);
            throw e;
        }
    }
}
```

#### 4. Redis 缓存
**目标**：减轻数据库压力

**缓存策略**：
```
帖子列表：Redis List，过期时间 5 分钟
帖子详情：Redis Hash，过期时间 30 分钟
热门话题：Redis Sorted Set，实时更新
用户会话：Redis String，过期时间 24 小时
```

**集成方案**：
```yaml
# application.yaml
spring:
  redis:
    host: localhost
    port: 6379
    database: 0
```

```java
@Service
public class CachedPostService {
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    public List<Post> getPostList(String category, int page) {
        String key = "posts:" + category + ":" + page;
        
        // 尝试从缓存获取
        List<Post> posts = (List<Post>) redisTemplate.opsForValue().get(key);
        if (posts != null) {
            return posts;
        }
        
        // 缓存未命中，查询数据库
        posts = postMapper.listPosts(category, (page - 1) * 10, 10);
        
        // 写入缓存，5分钟过期
        redisTemplate.opsForValue().set(key, posts, 5, TimeUnit.MINUTES);
        
        return posts;
    }
}
```

### 前端优化

#### 1. 组件拆分
**现状**：ForumSquare.vue 文件过大（1172行）

**优化方案**：拆分为多个小组件
```
views/ForumSquare.vue
components/
  ├── PostList.vue          # 帖子列表
  ├── PostCard.vue          # 帖子卡片
  ├── CategoryTabs.vue      # 分类标签
  ├── Pagination.vue        # 分页组件
  ├── CreatePostDialog.vue  # 发帖对话框
  └── Sidebar/
      ├── UserInfoCard.vue
      ├── HotTopics.vue
      ├── ActiveUsers.vue
      └── ForumStats.vue
```

#### 2. 状态管理
**现状**：使用 ref 管理局部状态

**优化方案**：使用 Pinia 管理全局状态
```javascript
// stores/post.js
export const usePostStore = defineStore('post', {
  state: () => ({
    posts: [],
    currentCategory: '',
    currentPage: 1,
    totalPages: 0,
    loading: false
  }),
  
  actions: {
    async fetchPosts(category, page) {
      this.loading = true
      try {
        const res = await getPostList({ category, page })
        this.posts = res.data.posts
        this.totalPages = res.data.totalPages
      } finally {
        this.loading = false
      }
    }
  }
})
```

#### 3. 路由懒加载
**现状**：所有组件一次性加载

**优化方案**：
```javascript
// router/index.js
{
  path: '/forum',
  name: 'ForumSquare',
  component: () => import('@/views/ForumSquare.vue'),  // 已实现
  meta: { requiresAuth: true }
},
{
  path: '/forum/post/:id',
  name: 'PostDetail',
  component: () => import('@/views/ForumPostDetail.vue'),  // 懒加载
  meta: { requiresAuth: true }
}
```

#### 4. 图片懒加载
**技术方案**：使用 Intersection Observer API
```vue
<template>
  <img 
    v-lazy="imageUrl" 
    :alt="imageAlt"
    loading="lazy"
  />
</template>
```

---

## 四、UI/UX 改进方案

### 1. 视觉优化

#### 加载状态
- [ ] 骨架屏（Skeleton Screen）
- [ ] Loading 动画
- [ ] 进度条（长操作）

**实现示例**：
```vue
<template>
  <div v-if="loading">
    <el-skeleton :rows="5" animated />
  </div>
  <div v-else>
    <!-- 实际内容 -->
  </div>
</template>
```

#### 空状态
- [ ] 无帖子时的引导
- [ ] 无搜索结果提示
- [ ] 网络错误重试

**设计稿**：
```
┌─────────────────────────┐
│                         │
│       📭                │
│   暂无帖子              │
│   快来发布第一篇吧！     │
│   [立即发帖]            │
│                         │
└─────────────────────────┘
```

#### 错误提示
- [ ] Toast 提示（成功/失败/警告）
- [ ] 表单验证错误 inline 显示
- [ ] 网络错误友好提示

### 2. 交互优化

#### 无限滚动
**替代分页，提升浏览体验**

```vue
<script setup>
import { useInfiniteScroll } from '@vueuse/core'

const target = ref(null)
const canLoadMore = ref(true)

useInfiniteScroll(
  target,
  async () => {
    if (!canLoadMore.value) return
    
    const posts = await loadMorePosts()
    if (posts.length === 0) {
      canLoadMore.value = false
    }
  },
  { distance: 100 }
)
</script>
```

#### 下拉刷新
**移动端必备功能**

```vue
<template>
  <el-pull-refresh v-model="refreshing" @refresh="onRefresh">
    <PostList :posts="posts" />
  </el-pull-refresh>
</template>
```

#### 回到顶部
```vue
<template>
  <el-backtop :bottom="100" :right="50" />
</template>
```

### 3. 动效优化

#### 微交互
- [ ] 点赞心形动画
- [ ] 按钮点击波纹效果
- [ ] 卡片悬停放大
- [ ] 页面切换过渡

**CSS 动画示例**：
```css
@keyframes heartBeat {
  0% { transform: scale(1); }
  25% { transform: scale(1.3); }
  50% { transform: scale(1); }
  75% { transform: scale(1.3); }
  100% { transform: scale(1); }
}

.like-btn.liked {
  animation: heartBeat 0.5s ease-in-out;
}
```

---

## 五、数据库优化

### 1. 索引优化

**当前问题**：部分查询缺少索引

**优化方案**：
```sql
-- 帖子表索引
CREATE INDEX idx_tie_type ON tie(tie_type);
CREATE INDEX idx_tie_create_time ON tie(tie_create_time DESC);
CREATE INDEX idx_tie_user ON tie(user_name);

-- 回复表索引
CREATE INDEX idx_reply_tie ON reply(tie_id);
CREATE INDEX idx_reply_create_time ON reply(reply_create_time DESC);

-- 点赞表索引（已有）
-- CREATE INDEX idx_like_tie ON post_like(tie_id);

-- 浏览记录表索引（已有）
-- CREATE INDEX idx_view_tie ON post_view(tie_id);
```

### 2. 查询优化

**问题**：帖子列表 N+1 查询

**优化前**：
```xml
<!-- 每条帖子单独查询回复数、点赞数 -->
<select id="listPosts" resultMap="PostResultMap">
  SELECT * FROM tie LIMIT #{offset}, #{limit}
</select>
```

**优化后**：
```xml
<!-- 使用 JOIN 一次性查询 -->
<select id="listPosts" resultMap="PostResultMap">
  SELECT 
    t.*,
    COALESCE(r.reply_count, 0) AS reply_count,
    COALESCE(l.like_count, 0) AS like_count
  FROM tie t
  LEFT JOIN (
    SELECT tie_id, COUNT(*) AS reply_count
    FROM reply
    GROUP BY tie_id
  ) r ON t.tie_id = r.tie_id
  LEFT JOIN (
    SELECT tie_id, COUNT(*) AS like_count
    FROM post_like
    GROUP BY tie_id
  ) l ON t.tie_id = l.tie_id
  ORDER BY t.tie_create_time DESC
  LIMIT #{offset}, #{limit}
</select>
```

### 3. 分表策略（未来扩展）

**当数据量超过 100 万时考虑**

```sql
-- 按年份分表
tie_2024, tie_2025, tie_2026...
reply_2024, reply_2025, reply_2026...

-- 或使用中间件：ShardingSphere
```

### 4. 读写分离（未来扩展）

**架构**：
```
主库（写）：MySQL Master
从库（读）：MySQL Slave x 2

使用 MyCat 或 ShardingSphere 实现
```

---

## 六、性能优化

### 1. 后端性能

#### API 响应时间目标
- 列表查询：< 200ms
- 详情查询：< 100ms
- 创建操作：< 500ms

#### 优化措施
- [x] 数据库索引优化
- [ ] Redis 缓存热点数据
- [ ] 连接池调优（HikariCP）
- [ ] 异步处理（发帖通知、统计分析）
- [ ] CDN 加速静态资源

**异步处理示例**：
```java
@Service
public class AsyncPostService {
    
    @Async
    public void sendNotification(Integer postId, String receiverName) {
        // 发送通知（不阻塞主流程）
        notificationService.send(receiverName, "有人回复了你的帖子");
    }
    
    @Async
    public void updateStatistics(Integer postId) {
        // 更新统计数据
        statsService.incrementViewCount(postId);
    }
}
```

### 2. 前端性能

#### 首屏加载时间目标
- 首屏：< 2s
- 完全加载：< 5s

#### 优化措施
- [ ] 代码分割（Code Splitting）
- [ ] 路由懒加载
- [ ] 图片压缩和懒加载
- [ ] 启用 Gzip 压缩
- [ ] 使用 CDN
- [ ] Service Worker 缓存

**Vite 配置优化**：
```javascript
// vite.config.js
export default defineConfig({
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          vendor: ['vue', 'vue-router', 'pinia'],
          element: ['element-plus'],
          utils: ['axios', 'dayjs']
        }
      }
    }
  }
})
```

### 3. 监控与告警

**工具选型**：
- 后端：Spring Boot Actuator + Prometheus + Grafana
- 前端：Sentry（错误监控）
- 日志：ELK Stack（Elasticsearch + Logstash + Kibana）

**监控指标**：
- API 响应时间
- 错误率
- QPS（每秒查询数）
- 数据库连接数
- JVM 内存使用

---

## 七、安全加固

### 1. XSS 防护

**问题**：帖子内容可能包含恶意脚本

**解决方案**：
```java
// 后端：HTML 转义
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;

public String sanitizeHtml(String html) {
    Safelist safelist = Safelist.relaxed();
    return Jsoup.clean(html, safelist);
}
```

```vue
<!-- 前端：使用 v-text 而非 v-html -->
<div v-text="post.content"></div>

<!-- 如必须使用 v-html，先清理 -->
<div v-html="sanitizeHtml(post.content)"></div>
```

### 2. SQL 注入防护

**现状**：MyBatis 使用 `#{}` 已防止大部分注入

**检查点**：
```xml
<!-- ✅ 正确：使用预编译 -->
<select id="getPost">
  SELECT * FROM tie WHERE tie_id = #{postId}
</select>

<!-- ❌ 错误：字符串拼接 -->
<select id="getPost">
  SELECT * FROM tie WHERE tie_id = ${postId}
</select>
```

### 3. CSRF 防护

**Spring Security 已默认启用**

**前端配置**：
```javascript
// axios 拦截器自动携带 Token
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})
```

### 4. 频率限制

**防止恶意刷接口**

**方案**：使用 Redis + AOP
```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    int maxRequests() default 10;  // 最大请求数
    int timeWindow() default 60;   // 时间窗口（秒）
}

@Aspect
@Component
public class RateLimitAspect {
    
    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint point, RateLimit rateLimit) {
        String key = "rate_limit:" + getCurrentUser() + ":" + point.getSignature();
        
        Long count = redisTemplate.opsForValue().increment(key);
        if (count == 1) {
            redisTemplate.expire(key, rateLimit.timeWindow(), TimeUnit.SECONDS);
        }
        
        if (count > rateLimit.maxRequests()) {
            throw new BusinessException("操作过于频繁，请稍后再试");
        }
        
        return point.proceed();
    }
}
```

**使用示例**：
```java
@PostMapping
@RateLimit(maxRequests = 5, timeWindow = 60)  // 每分钟最多发5篇帖子
public Result<Post> createPost(@RequestBody Post post) {
    // ...
}
```

### 5. 敏感词过滤

**方案**：DFA 算法或第三方服务

```java
@Service
public class SensitiveWordFilter {
    
    private Set<String> sensitiveWords = loadSensitiveWords();
    
    public String filter(String text) {
        for (String word : sensitiveWords) {
            text = text.replace(word, "***");
        }
        return text;
    }
}
```

---

## 八、测试计划

### 1. 单元测试

**后端测试覆盖率目标**：> 80%

**测试框架**：JUnit 5 + Mockito

```java
@SpringBootTest
class PostServiceTest {
    
    @Autowired
    private PostService postService;
    
    @MockBean
    private PostMapper postMapper;
    
    @Test
    void testCreatePost() {
        Post post = new Post();
        post.setPostTitle("测试帖子");
        post.setPostContent("测试内容");
        post.setCategory("学习");
        post.setUserName("admin");
        
        Post result = postService.createPost(post);
        
        assertNotNull(result.getPostId());
        verify(postMapper, times(1)).createPost(any(Post.class));
    }
}
```

### 2. 集成测试

**测试场景**：
- [ ] 完整的发帖流程
- [ ] 点赞/取消点赞
- [ ] 回复帖子
- [ ] 分页查询
- [ ] 分类筛选

### 3. 前端测试

**测试框架**：Vitest + Vue Test Utils

```javascript
import { mount } from '@vue/test-utils'
import PostCard from '@/components/PostCard.vue'

describe('PostCard', () => {
  it('renders post title', () => {
    const wrapper = mount(PostCard, {
      props: {
        post: {
          postTitle: '测试帖子',
          category: '学习'
        }
      }
    })
    
    expect(wrapper.text()).toContain('测试帖子')
  })
})
```

### 4. E2E 测试

**测试框架**：Cypress 或 Playwright

**测试用例**：
- [ ] 用户注册 → 登录 → 发帖 → 查看帖子 → 退出
- [ ] 搜索帖子
- [ ] 点赞和回复

---

## 九、开发优先级

### P0 - 立即实施（1-2周）
1. ✅ 执行数据库脚本（forum_square.sql）
2. 🔴 帖子详情页
3. 🔴 回复功能
4. 🔴 点赞功能
5. 🔴 编辑/删除帖子

### P1 - 近期实施（2-4周）
6. 搜索功能
7. 图片上传
8. 富文本编辑器
9. 收藏功能
10. 统一异常处理
11. 参数校验
12. Redis 缓存

### P2 - 中期实施（1-2月）
13. 消息通知（WebSocket）
14. 用户主页
15. 举报功能
16. 组件拆分重构
17. 状态管理优化
18. XSS 防护
19. 频率限制

### P3 - 长期规划（3-6月）
20. 数据分析看板
21. 移动端适配（小程序/App）
22. Elasticsearch 全文检索
23. 读写分离
24. 微服务拆分
25. CI/CD 自动化部署

---

## 十、实施路线图

### 第1周：基础功能补全
**目标**：完成核心互动功能

**任务**：
- Day 1-2: 帖子详情页开发
- Day 3-4: 回复功能开发
- Day 5: 点赞功能开发
- Day 6-7: 测试和 Bug 修复

**交付物**：
- 可正常浏览、回复、点赞帖子的论坛广场

### 第2周：管理功能与安全
**目标**：完善内容管理和安全防护

**任务**：
- Day 1-2: 编辑/删除帖子
- Day 3: 统一异常处理 + 参数校验
- Day 4: XSS 防护
- Day 5: 频率限制
- Day 6-7: 测试和优化

**交付物**：
- 完整的内容管理功能
- 基本的安全防护

### 第3-4周：增强功能
**目标**：提升用户体验

**任务**：
- Week 3: 搜索功能 + 图片上传
- Week 4: 富文本编辑器 + 收藏功能

**交付物**：
- 支持搜索、图片、富文本的论坛

### 第5-8周：性能优化与重构
**目标**：提升系统性能和代码质量

**任务**：
- Week 5: Redis 缓存集成
- Week 6: 前端组件拆分 + 状态管理
- Week 7: 数据库优化 + 索引调优
- Week 8: 监控告警系统搭建

**交付物**：
- 高性能、易维护的论坛系统

---

## 附录

### A. 技术栈版本建议

**后端**：
- Spring Boot: 3.5.11（当前）
- MyBatis: 3.0.5（当前）
- Redis: 7.x
- MySQL: 8.0+

**前端**：
- Vue: 3.5+（当前）
- Vite: 8.0+（当前）
- Element Plus: 2.13+（当前）
- WangEditor: 5.x

**运维**：
- Docker: 24.x
- Nginx: 1.24+
- Redis: 7.x

### B. 参考资源

**文档**：
- [Spring Boot 官方文档](https://spring.io/projects/spring-boot)
- [Vue 3 官方文档](https://cn.vuejs.org/)
- [Element Plus 文档](https://element-plus.org/zh-CN/)
- [MyBatis 文档](https://mybatis.org/mybatis-3/zh/index.html)

**开源项目**：
- [VitePress](https://github.com/vuejs/vitepress) - 学习组件设计
- [Vue Element Admin](https://github.com/PanJiaChen/vue-element-admin) - 学习后台管理
- [Halo](https://github.com/halo-dev/halo) - 学习博客系统设计

### C. 联系人

如有问题，请联系开发团队或查阅项目文档。

---

**最后更新时间**：2026-05-09  
**文档版本**：v1.0  
**维护者**：开发团队
