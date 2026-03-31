# Vue 3 前端应用

这是一个基于Vue 3 + Element Plus的用户管理系统前端应用，与Spring Boot后端集成。

## 功能特性

- 🎨 现代化的UI设计
- 🔐 用户登录/注册
- 👥 用户管理
- 📊 数据统计
- 🔧 Redis管理
- 📈 系统监控
- 📱 响应式设计

## 技术栈

- **Vue 3** - 渐进式JavaScript框架
- **Vue Router 4** - 官方路由管理器
- **Vuex 4** - 状态管理模式
- **Element Plus** - Vue 3组件库
- **Axios** - HTTP客户端
- **Vue CLI** - 开发工具链

## 项目结构

```
frontend/
├── public/                 # 静态资源
├── src/
│   ├── api/               # API接口
│   │   ├── auth.js        # 认证相关API
│   │   ├── user.js        # 用户相关API
│   │   ├── system.js      # 系统相关API
│   │   └── request.js     # HTTP请求配置
│   ├── assets/            # 资源文件
│   │   └── css/           # 样式文件
│   ├── components/        # 组件
│   ├── router/            # 路由配置
│   ├── store/             # 状态管理
│   ├── views/             # 页面组件
│   │   ├── Login.vue      # 登录页面
│   │   ├── Register.vue   # 注册页面
│   │   ├── Dashboard.vue  # 控制台
│   │   └── NotFound.vue   # 404页面
│   ├── App.vue            # 根组件
│   └── main.js            # 入口文件
├── package.json           # 项目配置
├── vue.config.js          # Vue CLI配置
└── README.md              # 说明文档
```

## 安装和运行

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 开发环境运行

```bash
npm run serve
```

访问地址: http://localhost:3000

### 3. 生产环境构建

```bash
npm run build
```

构建后的文件会输出到 `../src/main/resources/static` 目录

## API接口

### 认证接口

- `POST /api/users/login` - 用户登录
- `POST /api/users/register` - 用户注册
- `GET /api/users/stats` - 获取用户统计

### 用户管理接口

- `GET /api/users` - 获取用户列表
- `GET /api/users/page` - 分页获取用户
- `GET /api/users/{id}` - 获取用户详情
- `POST /api/users` - 创建用户
- `PUT /api/users/{id}` - 更新用户
- `DELETE /api/users/{id}` - 删除用户

### 系统接口

- `GET /api/health` - 系统健康检查
- `GET /api/health/simple` - 简单健康检查

### Redis接口

- `POST /api/redis/set` - 设置键值
- `GET /api/redis/get/{key}` - 获取值
- `DELETE /api/redis/delete/{key}` - 删除键
- `GET /api/redis/exists/{key}` - 检查键是否存在

## 开发说明

### 环境要求

- Node.js >= 14.0.0
- npm >= 6.0.0

### 开发工具

推荐使用以下开发工具：

- **VS Code** - 代码编辑器
- **Vue DevTools** - Vue开发者工具
- **Element Plus Snippets** - Element Plus代码片段

### 代码规范

项目使用ESLint进行代码检查，运行以下命令检查代码：

```bash
npm run lint
```

### 代理配置

开发环境下，API请求会代理到Spring Boot后端：

```javascript
// vue.config.js
devServer: {
  proxy: {
    '/api': {
      target: 'http://localhost:8081',
      changeOrigin: true
    }
  }
}
```

## 部署说明

### 1. 构建前端

```bash
npm run build
```

### 2. 启动Spring Boot应用

```bash
mvn spring-boot:run
```

### 3. 访问应用

- 前端地址: http://localhost:8081
- API地址: http://localhost:8081/api

## 常见问题

### 1. 跨域问题

如果遇到跨域问题，请检查Spring Boot的CORS配置。

### 2. 静态资源404

确保Spring Boot的静态资源配置正确。

### 3. API请求失败

检查后端服务是否正常运行，端口是否正确。

## 更新日志

### v1.0.0 (2024-01-01)

- 初始版本发布
- 实现用户登录/注册功能
- 集成Spring Boot后端
- 添加响应式设计
