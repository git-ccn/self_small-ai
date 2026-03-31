# Java Spring Boot + Vue 3 全栈项目

这是一个基于Spring Boot后端和Vue 3前端的全栈Web项目，集成了MySQL数据库和Redis缓存。

## 项目特性

### 后端特性
- ✅ Spring Boot 3.2.0
- ✅ MySQL 8.0 数据库集成
- ✅ Redis 缓存集成
- ✅ JPA/Hibernate 数据持久化
- ✅ RESTful API 设计
- ✅ 统一响应格式
- ✅ 日志记录
- ✅ 健康检查
- ✅ 跨域支持

### 前端特性
- ✅ Vue 3 + Composition API
- ✅ Element Plus UI组件库
- ✅ Vue Router 4 路由管理
- ✅ Vuex 4 状态管理
- ✅ Axios HTTP客户端
- ✅ 响应式设计
- ✅ 现代化UI界面

## 技术栈

### 后端技术
- **框架**: Spring Boot 3.2.0
- **数据库**: MySQL 8.0
- **缓存**: Redis
- **ORM**: Spring Data JPA + Hibernate
- **构建工具**: Maven
- **Java版本**: 17
- **其他**: Lombok, Jackson, HikariCP

### 前端技术
- **框架**: Vue 3.3.4
- **UI库**: Element Plus 2.3.12
- **路由**: Vue Router 4.2.4
- **状态管理**: Vuex 4.1.0
- **HTTP客户端**: Axios 1.5.0
- **构建工具**: Vue CLI 5.0.0
- **开发语言**: JavaScript ES6+

## 项目结构

```
项目根目录/
├── src/                     # Spring Boot后端源码
│   ├── main/
│   │   ├── java/com/example/demo/
│   │   │   ├── config/          # 配置类
│   │   │   │   ├── RedisConfig.java
│   │   │   │   └── WebConfig.java
│   │   │   ├── controller/      # 控制器层
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── HealthController.java
│   │   │   │   ├── RedisController.java
│   │   │   │   └── UserController.java
│   │   │   ├── entity/          # 实体类
│   │   │   │   └── User.java
│   │   │   ├── repository/      # 数据访问层
│   │   │   │   └── UserRepository.java
│   │   │   ├── service/         # 服务层
│   │   │   │   ├── RedisService.java
│   │   │   │   ├── UserService.java
│   │   │   │   └── impl/
│   │   │   │       ├── RedisServiceImpl.java
│   │   │   │       └── UserServiceImpl.java
│   │   │   └── DemoApplication.java  # 主启动类
│   │   └── resources/
│   │       ├── application.yml  # 配置文件
│   │       └── static/          # 前端构建文件
│   └── test/                    # 测试代码
├── frontend/                # Vue 3前端源码
│   ├── public/              # 静态资源
│   ├── src/
│   │   ├── api/             # API接口
│   │   ├── assets/          # 资源文件
│   │   ├── components/      # 组件
│   │   ├── router/          # 路由配置
│   │   ├── store/           # 状态管理
│   │   ├── views/           # 页面组件
│   │   ├── App.vue          # 根组件
│   │   └── main.js          # 入口文件
│   ├── package.json         # 前端依赖配置
│   ├── vue.config.js        # Vue CLI配置
│   └── README.md            # 前端说明文档
├── pom.xml                  # Maven配置
├── start-frontend.bat       # Windows启动脚本
├── start-frontend.sh        # Linux/Mac启动脚本
└── README.md                # 项目说明文档
```

## 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

## 快速开始

### 1. 克隆项目

```bash
git clone <项目地址>
cd self_small-ai
```

### 2. 数据库配置

创建MySQL数据库：

```sql
CREATE DATABASE demo_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. 修改配置

编辑 `src/main/resources/application.yml` 文件，修改数据库和Redis连接信息：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/demo_db?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: your_username
    password: your_password
  
  data:
    redis:
      host: localhost
      port: 6379
      password: your_redis_password  # 如果有密码
```

### 4. 启动应用

```bash
# 编译项目
mvn clean compile

# 运行应用
mvn spring-boot:run
```

或者使用IDE直接运行 `DemoApplication.java` 主类。

### 5. 验证启动

访问以下URL验证应用是否正常启动：

- 健康检查: http://localhost:8081/api/health
- 简单健康检查: http://localhost:8081/api/health/simple

## 前端开发

### 1. 环境要求

- Node.js 14.0+
- npm 6.0+

### 2. 安装前端依赖

```bash
cd frontend
npm install
```

### 3. 启动前端开发服务器

**Windows用户：**
```bash
# 双击运行
start-frontend.bat

# 或手动执行
cd frontend
npm run serve
```

**Linux/Mac用户：**
```bash
# 运行脚本
./start-frontend.sh

# 或手动执行
cd frontend
npm run serve
```

### 4. 访问前端应用

- 前端开发地址: http://localhost:3000
- 后端API地址: http://localhost:8081/api

### 5. 构建生产版本

```bash
cd frontend
npm run build
```

构建后的文件会输出到 `src/main/resources/static` 目录，Spring Boot会自动提供静态资源服务。

## API 接口

### 用户管理接口

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | `/api/users` | 创建用户 |
| GET | `/api/users/{id}` | 根据ID获取用户 |
| GET | `/api/users` | 获取所有用户 |
| GET | `/api/users/page` | 分页获取用户 |
| PUT | `/api/users/{id}` | 更新用户信息 |
| DELETE | `/api/users/{id}` | 删除用户 |
| GET | `/api/users/status/{status}` | 根据状态获取用户 |
| GET | `/api/users/stats/active` | 获取活跃用户统计 |

### Redis操作接口

| 方法 | 路径 | 描述 |
|------|------|------|
| POST | `/api/redis/set` | 设置键值对 |
| POST | `/api/redis/set-with-expire` | 设置带过期时间的键值对 |
| GET | `/api/redis/get/{key}` | 获取值 |
| DELETE | `/api/redis/delete/{key}` | 删除键 |
| GET | `/api/redis/exists/{key}` | 检查键是否存在 |
| GET | `/api/redis/expire/{key}` | 获取过期时间 |
| POST | `/api/redis/expire/{key}` | 设置过期时间 |
| GET | `/api/redis/keys` | 根据模式获取所有键 |
| POST | `/api/redis/increment/{key}` | 递增 |
| POST | `/api/redis/decrement/{key}` | 递减 |

### 健康检查接口

| 方法 | 路径 | 描述 |
|------|------|------|
| GET | `/api/health` | 详细健康检查 |
| GET | `/api/health/simple` | 简单健康检查 |

## 使用示例

### 创建用户

```bash
curl -X POST http://localhost:8081/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "nickname": "测试用户",
    "phone": "13800138000"
  }'
```

### Redis操作

```bash
# 设置键值对
curl -X POST "http://localhost:8080/api/redis/set?key=test&value=hello"

# 获取值
curl http://localhost:8080/api/redis/get/test

# 设置带过期时间的键值对
curl -X POST "http://localhost:8080/api/redis/set-with-expire?key=temp&value=temp_value&timeout=60"
```

## 配置说明

### 数据库配置

- 数据库连接池使用HikariCP
- 最大连接数: 20
- 最小空闲连接数: 5
- 连接超时时间: 30秒

### Redis配置

- 连接池最大活跃连接数: 8
- 连接超时时间: 2秒
- 默认数据库: 0

### 日志配置

- 开发环境显示SQL语句
- 控制台输出格式化的日志
- 支持不同级别的日志输出

## 开发说明

### 添加新的实体类

1. 在 `entity` 包下创建实体类
2. 在 `repository` 包下创建对应的Repository接口
3. 在 `service` 包下创建Service接口和实现类
4. 在 `controller` 包下创建Controller类

### 数据库迁移

项目使用JPA的 `ddl-auto: update` 模式，会自动创建和更新表结构。生产环境建议使用专门的数据库迁移工具。

### 缓存策略

Redis主要用于：
- 用户会话缓存
- 热点数据缓存
- 计数器功能
- 分布式锁

## 故障排除

### 常见问题

1. **数据库连接失败**
   - 检查MySQL服务是否启动
   - 验证数据库连接信息
   - 确认数据库用户权限

2. **Redis连接失败**
   - 检查Redis服务是否启动
   - 验证Redis连接配置
   - 检查防火墙设置

3. **端口冲突**
   - 修改 `application.yml` 中的 `server.port` 配置

## 许可证

MIT License

## 贡献

欢迎提交Issue和Pull Request来改进这个项目。

## 联系方式

如有问题，请通过以下方式联系：

- 邮箱: your-email@example.com
- GitHub: your-github-username

---

**注意**: 这是一个基础框架项目，请根据实际需求进行相应的修改和扩展。
