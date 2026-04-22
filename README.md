# 💈 理发店会员管理系统

一套完整的理发店会员管理解决方案，包含管理后台（Web）和微信小程序端，实现会员管理、预约服务、商品销售、营销推广等核心业务功能。

## 📋 项目概述

本系统专为理发店/美发沙龙设计，提供从会员管理到经营分析的全流程数字化管理能力，帮助门店提升运营效率和客户体验。

### 核心功能

| 模块 | 功能说明 |
|------|---------|
| 📊 仪表盘 | 经营数据概览、营收统计、预约趋势 |
| 👥 会员管理 | 会员信息、等级体系、积分管理、消费记录 |
| 📅 预约管理 | 在线预约、时段管理、预约状态跟踪 |
| 💇 服务管理 | 服务项目、服务分类、价格管理 |
| 🛍️ 商品管理 | 商品库存、分类管理、进销存管理 |
| 📦 订单管理 | 服务订单、商品订单、订单详情 |
| 🎫 营销推广 | 优惠券、促销活动管理 |
| 👨‍💼 员工管理 | 员工信息、排班管理、业绩统计 |
| 📈 数据统计 | 营收分析、会员分析、服务热度分析 |
| 🔐 权限管理 | 角色管理、权限控制、用户管理 |

## 🏗️ 技术架构

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 21 | 编程语言 |
| Spring Boot | 3.2.12 | 应用框架 |
| MyBatis-Plus | 3.5.11 | ORM 框架 |
| MySQL | 8.0+ | 关系型数据库 |
| Redis | 7.0+ | 缓存中间件 |
| Fastjson2 | 2.0.56 | JSON 处理 |
| SpringDoc OpenAPI | 2.3.0 | API 文档 |
| JWT | 0.12.6 | 身份认证 |
| Lombok | 1.18.36 | 代码简化 |

### 前端技术栈（管理后台）

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.5+ | 前端框架 |
| Vite | 7.2+ | 构建工具 |
| Element Plus | 2.11+ | UI 组件库 |
| TypeScript | 5.9+ | 类型系统 |
| Pinia | 3.0+ | 状态管理 |
| Vue Router | 4.6+ | 路由管理 |
| ECharts | 6.0+ | 图表可视化 |
| Axios | 1.13+ | HTTP 客户端 |

### 小程序端

基于微信小程序原生开发，支持会员端预约、查看消费记录等功能。

## 📁 项目结构

```
理发店会员管理系统/
├── admin-web/                 # 管理后台前端（Vue 3）
│   ├── src/
│   │   ├── assets/           # 静态资源
│   │   ├── components/       # 公共组件
│   │   ├── directives/       # 自定义指令
│   │   ├── router/           # 路由配置
│   │   ├── services/         # API 服务
│   │   ├── stores/           # 状态管理
│   │   ├── utils/            # 工具函数
│   │   └── views/            # 页面视图
│   └── package.json
├── backend/                   # 后端服务（Spring Boot）
│   ├── src/main/java/com/barbershop/
│   │   ├── annotation/       # 自定义注解
│   │   ├── common/           # 公共类
│   │   ├── config/           # 配置类
│   │   ├── controller/       # 控制器
│   │   ├── dao/              # 数据访问层
│   │   ├── dto/              # 数据传输对象
│   │   ├── entity/           # 实体类
│   │   ├── exception/        # 异常处理
│   │   ├── interceptor/      # 拦截器
│   │   ├── service/          # 业务逻辑层
│   │   └── utils/            # 工具类
│   ├── src/main/resources/
│   │   ├── application.yml   # 应用配置
│   │   └── mapper/           # MyBatis XML
│   └── pom.xml
├── miniapp/                   # 微信小程序端
└── .gitignore
```

## 🚀 快速开始

### 环境要求

- **JDK** 21+
- **Node.js** 18+
- **MySQL** 8.0+
- **Redis** 7.0+
- **Maven** 3.8+

### 1. 克隆项目

```bash
git clone https://github.com/daipengfei-design/Barber-Shop-Membership-Management-System.git
cd Barber-Shop-Membership-Management-System
```

### 2. 数据库初始化

```bash
# 登录 MySQL
mysql -u root -p

# 创建数据库
CREATE DATABASE barbershop_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

# 导入初始数据（如有 SQL 脚本）
USE barbershop_system;
SOURCE backend/sql/create_sys_user_table.sql;
```

### 3. 后端启动

```bash
cd backend

# 配置环境变量（或直接修改 application.yml）
# Windows
set DB_USERNAME=root
set DB_PASSWORD=your_password
set JWT_SECRET=your_jwt_secret_key

# Linux / macOS
export DB_USERNAME=root
export DB_PASSWORD=your_password
export JWT_SECRET=your_jwt_secret_key

# 编译并启动
mvn spring-boot:run
```

后端服务启动后访问：
- API 地址：http://localhost:8080/api
- API 文档：http://localhost:8080/api/swagger-ui.html

### 4. 前端启动

```bash
cd admin-web

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端访问地址：http://localhost:3000

### 5. 构建部署

```bash
# 前端构建
cd admin-web
npm run build

# 后端打包
cd backend
mvn clean package -DskipTests
java -jar target/barbershop-backend-1.0.0.jar
```

## ⚙️ 配置说明

### 环境变量

| 变量名 | 说明 | 默认值 |
|--------|------|--------|
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | - |
| `JWT_SECRET` | JWT 签名密钥 | - |
| `WX_MINIAPP_APPID` | 微信小程序 AppID | - |
| `WX_MINIAPP_SECRET` | 微信小程序 Secret | - |

### 前端环境变量

| 文件 | 说明 |
|------|------|
| `.env.development` | 开发环境配置 |
| `.env.production` | 生产环境配置 |
| `.env.example` | 配置模板 |

## 🔒 安全说明

- 数据库密码、JWT 密钥等敏感信息通过环境变量注入，不硬编码在配置文件中
- `.gitignore` 已配置排除构建产物、IDE 配置、日志文件等
- 生产环境请务必修改 JWT 密钥和数据库密码
- 微信小程序密钥请通过环境变量配置，不要提交到代码仓库

## 📄 开源协议

本项目仅供学习和参考使用。
