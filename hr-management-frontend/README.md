# 人力资源管理系统 - 前端

基于 Vue 3 + Element Plus + Vite 构建的现代化 HR 管理系统前端

## 技术栈

- **Vue 3** - 渐进式 JavaScript 框架
- **Vite** - 新一代前端构建工具
- **Element Plus** - 基于 Vue 3 的组件库
- **Pinia** - Vue 3 状态管理
- **Vue Router** - 路由管理
- **Axios** - HTTP 客户端
- **ECharts** - 数据可视化图表库

## 功能模块

- 用户认证（登录/登出）
- 员工管理（CRUD操作）
- 合同管理
- 考勤管理（签到/签退）
- 薪资管理
- 请假申请与审批
- 数据统计（Dashboard）

## 快速开始

### 前置要求

- Node.js >= 20.x
- npm >= 10.x

### 安装依赖

```bash
cd hr-management-frontend
npm install
```

### 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:3000

### 构建生产版本

```bash
npm run build
```

### 预览生产版本

```bash
npm run preview
```

## 登录信息

- 用户名：`admin`
- 密码：`password`

## 后端 API

后端服务运行在 http://localhost:8080

## 项目结构

```
hr-management-frontend/
├── src/
│   ├── api/              # API 接口
│   ├── router/           # 路由配置
│   ├── stores/           # Pinia 状态管理
│   ├── utils/            # 工具函数
│   ├── views/            # 页面组件
│   ├── App.vue           # 根组件
│   └── main.js           # 入口文件
├── index.html
├── package.json
└── vite.config.js
```
