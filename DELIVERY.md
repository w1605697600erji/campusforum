# 校园论坛系统 - 项目交付文档

## 1. 提示词（Prompt）

### 初始需求提示词
```
完善该项目，实现登录、注册、退出功能，后端端口号设置为9000，

后端技术栈：springsecurity+jwt

前端技术栈：Vue3+vite，使用组合式api和语法糖
ui设计不要有ai味，要简约大方
```

### 后续优化提示词
```
登录页面太！丑！了！给我改！
```

```
我的数据库名称叫shengda
```

```
为什么我登录会显示Network Error
```

```
给我运行一下后端
```

---

## 2. 详细开发流程

### 2.1 注册功能开发流程

#### 后端实现步骤

**Step 1: 添加依赖**
- 在 `pom.xml` 中添加 Spring Security、JWT、Lombok、Validation 依赖

**Step 2: 配置应用**
- 配置 `application.yaml`：端口9000、数据库连接、JWT密钥

**Step 3: 创建实体类和DTO**
- `User.java` - 用户实体类
- `RegisterRequest.java` - 注册请求DTO（包含用户名、密码、邮箱、性别）
- `Result.java` - 统一响应类

**Step 4: 创建数据访问层**
- `UserMapper.java` - 定义插入用户、查询用户接口
- `UserMapper.xml` - MyBatis SQL映射文件

**Step 5: 创建服务层**
- `AuthService.java` - 注册业务逻辑
  - 检查用户名是否存在
  - 使用 BCrypt 加密密码
  - 设置默认角色为 "user"
  - 插入数据库

**Step 6: 创建控制器**
- `AuthController.java` - `/api/auth/register` 接口
  - 接收注册请求
  - 参数验证
  - 调用服务层
  - 返回统一响应

#### 前端实现步骤

**Step 1: 初始化项目**
- 使用 Vite 创建 Vue3 项目
- 安装依赖：axios, vue-router, pinia, element-plus

**Step 2: 创建API接口**
- `api/auth.js` - 封装注册API调用

**Step 3: 创建注册页面**
- `views/Register.vue`
  - 双栏布局设计（左侧品牌展示，右侧表单）
  - 表单字段：用户名、密码、确认密码、邮箱、性别
  - 表单验证规则
  - 提交前检查用户名是否已存在
  - 调用注册API
  - 成功后跳转到登录页

**Step 4: 配置路由**
- `router/index.js` - 添加注册路由

---

### 2.2 登录功能开发流程

#### 后端实现步骤

**Step 1: 创建JWT工具类**
- `JwtUtil.java`
  - 生成Token（包含用户名和角色）
  - 解析Token获取用户信息
  - 验证Token有效性

**Step 2: 配置Spring Security**
- `SecurityConfig.java`
  - 配置密码编码器（BCrypt）
  - 配置认证管理器
  - 配置安全过滤链
  - 放行 `/api/auth/**` 接口
  - 配置CORS跨域

**Step 3: 创建JWT过滤器**
- `JwtAuthenticationFilter.java`
  - 拦截请求
  - 提取Authorization头中的Token
  - 验证Token
  - 设置认证信息到SecurityContext

**Step 4: 创建自定义UserDetailsService**
- `CustomUserDetailsService.java`
  - 根据用户名加载用户信息
  - 返回Spring Security的UserDetails对象

**Step 5: 完善AuthService**
- 添加登录方法
  - 使用AuthenticationManager认证用户
  - 生成JWT Token
  - 返回Token和用户信息

**Step 6: 完善AuthController**
- 添加 `/api/auth/login` 接口
  - 接收登录请求
  - 调用认证服务
  - 返回Token

#### 前端实现步骤

**Step 1: 创建状态管理**
- `stores/user.js` - Pinia Store
  - 存储token和用户信息
  - 提供setUserInfo和logout方法
  - 持久化到localStorage

**Step 2: 配置axios拦截器**
- `utils/request.js`
  - 请求拦截：自动添加Token到Header
  - 响应拦截：统一处理错误

**Step 3: 创建登录页面**
- `views/Login.vue`
  - 双栏布局设计
  - 表单字段：用户名、密码
  - 记住我选项
  - 调用登录API
  - 保存Token到Store
  - 成功后跳转到首页

**Step 4: 配置路由守卫**
- `router/index.js`
  - 未登录访问受保护路由时跳转登录页
  - 已登录访问登录/注册页时跳转首页

---

### 2.3 退出功能开发流程

#### 后端实现步骤

**Step 1: 创建退出接口**
- `AuthController.java` - `/api/auth/logout`
  - JWT是无状态的，后端只需返回成功
  - 实际退出由前端删除Token实现

#### 前端实现步骤

**Step 1: 创建主页**
- `views/Home.vue`
  - 显示用户信息和角色
  - 退出登录按钮
  - 点击后确认对话框
  - 调用logout API
  - 清除Store中的用户信息
  - 清除localStorage
  - 跳转到登录页

**Step 2: 完善Store**
- `stores/user.js`
  - 添加logout方法
  - 清空token和userInfo
  - 删除localStorage中的数据

---

## 3. 时序图

### 3.1 注册功能时序图

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端(Register.vue)
    participant A as API(auth.js)
    participant C as AuthController
    participant S as AuthService
    participant M as UserMapper
    participant DB as 数据库

    U->>F: 填写注册表单
    U->>F: 点击注册按钮
    F->>F: 表单验证
    F->>A: checkUsername(userName)
    A->>C: GET /api/auth/check-username
    C->>S: existsByUsername()
    S->>M: countByUserName()
    M->>DB: SELECT COUNT(*)
    DB-->>M: 返回数量
    M-->>S: 返回结果
    S-->>C: 返回是否存在
    C-->>A: 返回结果
    A-->>F: 返回data
    
    alt 用户名已存在
        F->>U: 提示"用户名已存在"
    else 用户名可用
        F->>A: register(userData)
        A->>C: POST /api/auth/register
        C->>S: register(request)
        S->>S: BCrypt加密密码
        S->>M: insert(user)
        M->>DB: INSERT INTO user
        DB-->>M: 执行结果
        M-->>S: 返回影响行数
        S-->>C: 完成
        C-->>A: Result.success()
        A-->>F: 返回成功
        F->>U: 提示"注册成功"
        F->>F: 跳转到登录页
    end
```

### 3.2 登录功能时序图

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端(Login.vue)
    participant R as Request拦截器
    participant C as AuthController
    participant S as AuthService
    participant AM as AuthenticationManager
    participant UDS as CustomUserDetailsService
    participant M as UserMapper
    participant DB as 数据库
    participant J as JwtUtil
    participant ST as UserStore

    U->>F: 输入用户名密码
    U->>F: 点击登录按钮
    F->>F: 表单验证
    F->>R: login(formData)
    R->>R: 添加Token到Header(如果有)
    R->>C: POST /api/auth/login
    C->>S: login(request)
    S->>AM: authenticate(token)
    AM->>UDS: loadUserByUsername()
    UDS->>M: findByUserName()
    M->>DB: SELECT * FROM user
    DB-->>M: 返回用户信息
    M-->>UDS: 返回User实体
    UDS->>UDS: 验证密码(BCrypt)
    UDS-->>AM: 返回UserDetails
    AM-->>S: 返回Authentication
    
    alt 认证失败
        S-->>C: 抛出异常
        C-->>R: Result.error("用户名或密码错误")
        R-->>F: 返回错误
        F->>U: 提示错误信息
    else 认证成功
        S->>M: findByUserName()
        M->>DB: 查询用户
        DB-->>M: 返回用户
        M-->>S: 返回User
        S->>J: generateToken(userName, role)
        J-->>S: 返回Token
        S-->>C: 返回LoginResponse
        C-->>R: Result.success(response)
        R-->>F: 返回data
        F->>ST: setUserInfo(data)
        ST->>ST: 保存token和userInfo
        ST->>ST: 写入localStorage
        F->>F: 跳转到首页
        F->>U: 显示欢迎信息
    end
```

### 3.3 退出功能时序图

```mermaid
sequenceDiagram
    participant U as 用户
    participant F as 前端(Home.vue)
    participant MB as ElMessageBox
    participant A as API(auth.js)
    participant C as AuthController
    participant ST as UserStore
    participant R as Router

    U->>F: 点击退出登录按钮
    F->>MB: 显示确认对话框
    MB->>U: "确定要退出登录吗？"
    
    alt 用户取消
        U->>MB: 点击取消
        MB-->>F: 关闭对话框
    else 用户确认
        U->>MB: 点击确定
        MB-->>F: 返回确认
        F->>A: logout()
        A->>C: POST /api/auth/logout
        C-->>A: Result.success()
        A-->>F: 返回成功
        F->>ST: logout()
        ST->>ST: 清空token和userInfo
        ST->>ST: 删除localStorage数据
        F->>R: push('/login')
        R->>F: 跳转到登录页
        F->>U: 提示"已退出登录"
    end
```

---

## 4. 效果截图

### 4.1 登录页面
- **设计风格**：双栏布局，左侧紫色渐变品牌区，右侧白色表单区
- **背景效果**：动态浮动彩色圆形装饰（红、青、黄）
- **表单元素**：带图标的输入框，渐变按钮，记住我选项
- **交互效果**：输入框聚焦光晕，按钮悬浮上浮动画

### 4.2 注册页面
- **设计风格**：与登录页保持一致的双栏布局
- **表单字段**：用户名、密码、确认密码、邮箱（选填）、性别（选填）
- **验证提示**：实时表单验证，友好的错误提示
- **视觉反馈**：加载状态显示，成功/失败消息提示

### 4.3 主页
- **顶部导航**：Logo、用户名、角色标签、退出按钮
- **欢迎卡片**：显示个性化欢迎信息
- **角色标识**：不同角色显示不同颜色标签（管理员-红色，超级管理员-橙色，普通用户-绿色）

---

## 5. 错误及解决方案

### 错误1：Network Error

**问题描述**：
```
Login.vue:132 AxiosError: Network Error
Failed to load resource: net::ERR_CONNECTION_REFUSED
```

**原因分析**：
- 后端服务未启动
- 前端无法连接到 http://localhost:9000

**解决方案**：
1. 启动后端服务：`java -jar target/campusforum-0.0.1-SNAPSHOT.jar`
2. 确认后端在9000端口正常运行
3. 检查防火墙设置

**对话记录**：
> 用户：为什么我登录会显示Network Error
> 
> AI：出现 "Network Error" 通常是因为前端无法连接到后端。需要先启动后端服务...

---

### 错误2：用户名或密码错误（BCrypt密码问题）

**问题描述**：
```
Login.vue:132 Error: 用户名或密码错误
后端日志：Encoded password does not look like BCrypt
```

**原因分析**：
- 数据库中预设的admin和boss账户密码是明文（admin123, boss123）
- Spring Security期望的是BCrypt加密后的密码
- 密码验证失败

**解决方案**：
1. 执行SQL更新密码为BCrypt格式：
```sql
UPDATE user 
SET user_password = '$2a$10$xxx...' 
WHERE user_name = 'admin';
```

2. 或者删除预设账户，通过前端重新注册（推荐）
   - 注册时后端会自动使用BCrypt加密
   - 然后通过SQL修改角色为admin/boss

**对话记录**：
> 用户：我自己注册的用户可以登上，但是admin用户就登不上
> 
> AI：明白了！注册的用户可以登录，说明BCrypt加密逻辑是正常的。admin用户登不上，可能是因为数据库中的admin密码虽然看起来是BCrypt格式，但可能不是admin123对应的正确哈希值。
> 
> 最终解决：删除admin和boss账户，通过前端重新注册，然后修改角色

---

### 错误3：Maven Wrapper无法运行

**问题描述**：
```
'powershell' 不是内部或外部命令
Cannot start maven from wrapper
```

**原因分析**：
- Maven Wrapper需要PowerShell
- 系统环境变量中未配置PowerShell

**解决方案**：
- 直接使用已编译的JAR文件运行：`java -jar target/campusforum-0.0.1-SNAPSHOT.jar`
- 或安装Maven并配置环境变量

---

### 错误4：数据库密码配置

**问题描述**：
- application.yaml中配置的数据库密码与实际不符

**解决方案**：
- 修改 `src/main/resources/application.yaml` 第11行
- 将 `password: root` 改为实际的MySQL密码（如 `password: 111111`）

---

## 6. 跨域问题解决

### 问题描述
前端运行在 `http://localhost:5173`，后端运行在 `http://localhost:9000`，存在跨域问题。

### 解决方案

在后端的 `SecurityConfig.java` 中配置CORS：

```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    // 允许的前端地址
    configuration.setAllowedOrigins(Arrays.asList(
        "http://localhost:5173", 
        "http://localhost:3000"
    ));
    // 允许的HTTP方法
    configuration.setAllowedMethods(Arrays.asList(
        "GET", "POST", "PUT", "DELETE", "OPTIONS"
    ));
    // 允许的请求头
    configuration.setAllowedHeaders(Arrays.asList("*"));
    // 允许携带凭证（Cookie、Authorization头等）
    configuration.setAllowCredentials(true);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

在 `securityFilterChain` 中启用CORS：

```java
http
    .cors(cors -> cors.configurationSource(corsConfigurationSource()))
    .csrf(csrf -> csrf.disable())
    // ... 其他配置
```

### 配置说明

1. **AllowedOrigins**：指定允许跨域访问的前端地址
   - `http://localhost:5173` - Vite开发服务器默认端口
   - `http://localhost:3000` - 备用端口

2. **AllowedMethods**：允许的HTTP请求方法
   - GET、POST、PUT、DELETE、OPTIONS（预检请求）

3. **AllowedHeaders**：允许的请求头
   - `*` 表示允许所有请求头
   - 包括 Authorization（用于JWT Token）

4. **AllowCredentials**：允许携带凭证
   - 设置为true允许发送Cookie和Authorization头
   - JWT认证必需此项

### 前端配置

前端的axios拦截器自动添加Token：

```javascript
request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  }
)
```

这样前后端分离架构下的跨域问题就完美解决了！

---

## 项目总结

### 技术栈
- **后端**：Spring Boot 3.5.11 + Spring Security + JWT + MyBatis + MySQL
- **前端**：Vue 3 + Vite + Vue Router + Pinia + Element Plus + Axios

### 核心功能
✅ 用户注册（BCrypt密码加密）  
✅ 用户登录（JWT Token认证）  
✅ 退出登录（前端清除Token）  
✅ 路由守卫（权限控制）  
✅ CORS跨域配置  
✅ 响应式UI设计  

### 安全特性
- 密码BCrypt加密存储
- JWT Token认证（24小时有效期）
- Spring Security防护
- 输入验证和 sanitization
- CORS安全配置

### 设计亮点
- 无AI感的自然UI设计
- 渐变色彩搭配
- 动态背景效果
- 流畅的交互动画
- 响应式布局
