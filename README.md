# 校园论坛系统

一个基于 Spring Boot + Vue3 的校园论坛系统，实现了登录、注册、退出功能。

## 技术栈

### 后端
- Spring Boot 3.5.11
- Spring Security
- JWT (io.jsonwebtoken 0.12.5)
- MyBatis 3.0.5
- MySQL
- Lombok

### 前端
- Vue 3
- Vite
- Vue Router
- Pinia
- Element Plus
- Axios

## 项目结构

```
campusforum/
├── src/main/java/com/demo/       # 后端源码
│   ├── common/                   # 通用类
│   ├── config/                   # 配置类
│   ├── controller/               # 控制器
│   ├── dto/                      # 数据传输对象
│   ├── entity/                   # 实体类
│   ├── mapper/                   # Mapper接口
│   ├── service/                  # 服务层
│   └── util/                     # 工具类
├── src/main/resources/           # 资源文件
│   ├── mapper/                   # MyBatis XML映射文件
│   └── application.yaml          # 配置文件
├── sql/                          # 数据库脚本
└── frontend/                     # 前端项目
    ├── src/
    │   ├── api/                  # API接口
    │   ├── router/               # 路由配置
    │   ├── stores/               # 状态管理
    │   ├── utils/                # 工具函数
    │   └── views/                # 页面组件
    └── ...
```

## 环境要求

- JDK 17+
- Node.js 16+
- MySQL 5.7+
- Maven

## 快速开始

### 1. 数据库配置

执行 `sql/database.sql` 文件创建数据库和表：

```bash
mysql -u root -p < sql/database.sql
```

修改 `src/main/resources/application.yaml` 中的数据库配置：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/shengda?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password  # 修改为你的数据库密码
```

### 2. 启动后端

```bash
# 编译项目
mvn clean compile

# 运行后端（端口：9000）
mvn spring-boot:run
```

### 3. 启动前端

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 运行前端（端口：5173）
npm run dev
```

### 4. 访问应用

打开浏览器访问：http://localhost:5173

## 默认账户

数据库中已预设以下账户：

1. **管理员账户**
   - 用户名：admin
   - 密码：admin123

2. **超级管理员账户**
   - 用户名：boss
   - 密码：boss123

## API 接口

### 认证相关

| 接口 | 方法 | 说明 |
|------|------|------|
| /api/auth/login | POST | 用户登录 |
| /api/auth/register | POST | 用户注册 |
| /api/auth/logout | POST | 退出登录 |
| /api/auth/check-username | GET | 检查用户名是否存在 |

### 请求示例

**登录**
```json
POST http://localhost:9000/api/auth/login
Content-Type: application/json

{
  "userName": "admin",
  "userPassword": "admin123"
}
```

**注册**
```json
POST http://localhost:9000/api/auth/register
Content-Type: application/json

{
  "userName": "testuser",
  "userPassword": "123456",
  "userEmail": "test@example.com",
  "userGender": "男"
}
```

## 功能特性

- ✅ 用户注册（支持用户名、密码、邮箱、性别）
- ✅ 用户登录（JWT Token认证）
- ✅ 退出登录
- ✅ 路由守卫（未登录自动跳转）
- ✅ 密码加密存储（BCrypt）
- ✅ Token自动刷新
- ✅ 简约大方的UI设计

## 注意事项

1. 确保MySQL数据库已启动
2. 首次运行需要执行SQL脚本初始化数据库
3. 后端端口：9000，前端端口：5173
4. JWT Token有效期：24小时
5. 前端CORS已配置允许 localhost:5173 访问

## 开发说明

### 后端开发

- 使用 Lombok 简化代码
- 统一响应格式：Result<T>
- 异常处理：捕获并返回友好提示

### 前端开发

- 使用组合式 API（Composition API）
- 使用 `<script setup>` 语法糖
- Element Plus UI 组件库
- 响应式设计，适配不同屏幕

## License

MIT
