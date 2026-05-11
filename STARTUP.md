# 启动指南

## 第一步：初始化数据库

1. 确保MySQL服务已启动
2. 执行SQL脚本创建数据库和表

```bash
mysql -u root -p < sql/database.sql
```

或者在MySQL客户端中直接执行 `sql/database.sql` 文件的内容。

## 第二步：配置数据库连接

编辑 `src/main/resources/application.yaml` 文件，修改数据库密码：

```yaml
spring:
  datasource:
    username: root
    password: 你的数据库密码  # 修改这里
```

## 第三步：启动后端

在项目根目录打开终端：

```bash
# Windows
mvnw.cmd spring-boot:run

# 或使用Maven
mvn spring-boot:run
```

后端将在 http://localhost:9000 启动

## 第四步：启动前端

打开新的终端窗口：

```bash
cd frontend
npm run dev
```

前端将在 http://localhost:5173 启动

## 第五步：访问应用

浏览器打开：http://localhost:5173

使用默认账户登录：
- 用户名：admin
- 密码：admin123

## 常见问题

### 1. 端口被占用

如果9000或5173端口被占用，可以修改配置文件：
- 后端：修改 `application.yaml` 中的 `server.port`
- 前端：修改 `vite.config.js` 中的 `server.port`

### 2. 数据库连接失败

检查：
- MySQL服务是否启动
- 数据库用户名和密码是否正确
- 数据库 `shengda` 是否已创建

### 3. 前端无法连接后端

检查：
- 后端是否正常启动（访问 http://localhost:9000）
- 防火墙是否阻止了9000端口
- CORS配置是否正确

### 4. Maven依赖下载失败

尝试：
```bash
mvn clean install -U
```

或使用国内镜像源。

## 测试API

可以使用Postman或curl测试API：

```bash
# 测试登录
curl -X POST http://localhost:9000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"userName":"admin","userPassword":"admin123"}'
```

成功会返回：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "userName": "admin",
    "role": "admin"
  }
}
```
