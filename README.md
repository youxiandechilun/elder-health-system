<h1 align="center">🏘️ 养老社区综合服务平台</h1>

<p align="center">
  <strong>Elder Community Integrated Service Platform</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 3.2"/>
  <img src="https://img.shields.io/badge/React-18-61DAFB?logo=react&logoColor=white" alt="React 18"/>
  <img src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white" alt="Java 17"/>
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white" alt="MySQL 8.0"/>
  <img src="https://img.shields.io/badge/TypeScript-5.x-3178C6?logo=typescript&logoColor=white" alt="TypeScript"/>
  <img src="https://img.shields.io/badge/TailwindCSS-3.x-06B6D4?logo=tailwindcss&logoColor=white" alt="TailwindCSS"/>
  <img src="https://img.shields.io/badge/License-MIT-green" alt="License"/>
</p>

<p align="center">
  基于 Spring Boot + React 的全功能养老社区综合管理平台，覆盖长者健康监测、用药管理、社区服务、<br/>
  志愿者调度、社交论坛、亲情互动等核心场景，支持五种角色协同的一站式养老服务解决方案。
</p>

---

## 📋 目录

- [项目亮点](#-项目亮点)
- [功能全景](#-功能全景)
- [技术架构](#-技术架构)
- [项目结构](#-项目结构)
- [快速开始](#-快速开始)
- [测试账号](#-测试账号)
- [API 接口总览](#-api-接口总览)
- [角色权限矩阵](#-角色权限矩阵)
- [数据库设计](#-数据库设计)
- [项目规模](#-项目规模)
- [License](#-license)

---

## ✨ 项目亮点

- **五角色协同** — 长者 / 亲属 / 社区工作人员 / 志愿者 / 系统管理员，权限精细化管控
- **健康数据闭环** — 血压、血糖、心率、体征、睡眠、运动、饮食 全链路记录 + AI 智能分析
- **预警自动触发** — 基于可配置阈值自动生成健康预警，支持多级报警与处理流转
- **志愿者全流程管理** — 任务发布 → 抢单/指派 → 签到 → 完成确认 → 绩效考核，闭环管理
- **社区活动管理** — 活动发布、报名、签到（二维码/手动/批量）、出勤追踪、联系记录
- **亲情互动** — 亲属绑定长者、远程查看健康数据、代挂号、代报名、实时轨迹追踪
- **社交论坛** — 频道制论坛、发帖/评论/点赞/收藏/@提及、内容审核与举报治理
- **隐私保护** — 地址临时授权令牌机制、敏感信息按需脱敏
- **全链路审计** — 登录审计、资料变更留痕、密码修改记录、头像历史

---

## 🎯 功能全景

### 👴 长者端
| 模块 | 功能 |
|------|------|
| 健康监测 | 血压/血糖/心率/体征/睡眠/运动/饮食 记录与趋势分析 |
| 用药管理 | 药品清单、服药提醒、每日打卡、依从性统计 |
| 健康预警 | 异常指标自动预警、预警通知与处理跟踪 |
| 社区服务 | 便民服务预约（理发/保洁/维修/代买）、健康咨询 |
| 社区活动 | 活动浏览、在线报名、扫码签到、参与记录 |
| 社交论坛 | 发帖交流、评论互动、搜索浏览 |
| SOS 求助 | 一键紧急求助、位置上报、求助历史 |
| 个人中心 | 资料管理、实名认证、常用联系人、病历档案 |

### 👨‍👩‍👧 亲属端
| 模块 | 功能 |
|------|------|
| 长者绑定 | 手机号绑定/解绑长者 |
| 远程监护 | 查看长者健康数据、用药记录、健康报告 |
| 轨迹追踪 | 实时位置、历史轨迹、电子围栏设置 |
| 代办服务 | 代挂号、代报名活动、代预约便民服务 |
| 亲情互动 | 家庭留言板、消息通知 |

### 🏢 社区工作人员端
| 模块 | 功能 |
|------|------|
| 通知管理 | 发布社区通知公告 |
| 活动管理 | 创建/发布/取消活动、签到管理、出勤统计、未到联系 |
| 志愿者调度 | 任务发布（批量/单个）、指派/抢单、签到确认、完成审核 |
| 服务统计 | 志愿者时长统计、服务趋势、数据看板 |
| 绩效考核 | 考核周期管理、多维度评分、排行榜 |
| 咨询回复 | 健康咨询在线回复 |

### 🤝 志愿者端
| 模块 | 功能 |
|------|------|
| 任务大厅 | 浏览可抢任务、抢单、查看任务详情 |
| 我的任务 | 签到、完成任务、上传服务凭证 |
| 活动协助 | 辅助签到、异常上报 |
| 个人档案 | 服务时长、任务数量、评分积分 |

### ⚙️ 管理员端
| 模块 | 功能 |
|------|------|
| 用户管理 | 用户列表、冻结/解冻、实名认证审核 |
| 论坛治理 | 帖子审核、举报处理、敏感词管理 |
| 预警配置 | 健康预警阈值规则管理 |
| 审计中心 | 登录日志、资料变更、密码修改、头像历史 |
| 系统管理 | 操作日志、数据统计 |

---

## 🏗️ 技术架构

```
┌─────────────────────────────────────────────────────────┐
│                    Frontend (React 18)                    │
│  Vite + TypeScript + TailwindCSS + Radix UI + Recharts  │
│           Axios + React Router + React Hook Form          │
└──────────────────────────┬──────────────────────────────┘
                           │ RESTful API (JSON)
                           │ JWT Token Auth
┌──────────────────────────┴──────────────────────────────┐
│                  Backend (Spring Boot 3.2)                │
│  ┌─────────┐ ┌──────────┐ ┌───────────┐ ┌───────────┐  │
│  │Controller│→│  Service  │→│   Mapper   │→│  MySQL DB  │ │
│  └─────────┘ └──────────┘ └───────────┘ └───────────┘  │
│  Spring Security + JWT │ MyBatis-Plus │ HikariCP Pool   │
│  BCrypt 密码加密       │ 驼峰自动映射  │ 连接池管理       │
└─────────────────────────────────────────────────────────┘
```

### 技术选型

| 层级 | 技术栈 |
|------|--------|
| **前端框架** | React 18 + TypeScript + Vite |
| **UI 组件** | Radix UI + TailwindCSS + Lucide Icons |
| **图表可视化** | Recharts |
| **表单验证** | React Hook Form + Zod |
| **后端框架** | Spring Boot 3.2 + Java 17 |
| **ORM 框架** | MyBatis-Plus 3.5.6 |
| **安全框架** | Spring Security + JWT (jjwt 0.12.5) |
| **数据库** | MySQL 8.0 (utf8mb4) |
| **连接池** | HikariCP |
| **构建工具** | Maven (后端) + pnpm/npm (前端) |

---

## 📁 项目结构

```
elder-health-system/
├── backend/                          # 后端 Spring Boot 项目
│   ├── pom.xml                       # Maven 依赖配置
│   └── src/main/java/com/elder/health/
│       ├── ElderHealthApplication.java
│       ├── config/                   # 配置类
│       │   ├── SecurityConfig.java   #   Spring Security 配置
│       │   ├── WebConfig.java        #   CORS & 静态资源配置
│       │   └── GlobalExceptionHandler.java
│       ├── security/                 # 安全模块
│       │   ├── JwtUtil.java          #   JWT 工具类
│       │   └── JwtFilter.java        #   JWT 认证过滤器
│       ├── controller/               # 控制器层 (9个)
│       │   ├── AuthController.java   #   认证 & 个人中心
│       │   ├── HealthController.java #   健康数据管理
│       │   ├── MedicationController.java
│       │   ├── ForumController.java  #   社交论坛
│       │   ├── CommunityController.java  # 社区服务 & 活动
│       │   ├── AdminController.java  #   后台管理
│       │   ├── ExtraController.java  #   扩展功能
│       │   ├── MessageController.java
│       │   └── VolunteerHubController.java
│       ├── service/                  # 业务逻辑层 (16个)
│       ├── mapper/                   # 数据访问层 (60个)
│       ├── entity/                   # 实体类 (61个)
│       ├── dto/                      # 数据传输对象
│       └── util/                     # 工具类
│           ├── R.java                #   统一响应封装
│           └── HealthAI.java         #   健康数据 AI 分析
├── frontend/                         # 前端 React 项目
│   ├── package.json
│   ├── vite.config.ts
│   ├── tailwind.config.js
│   └── src/
│       ├── components/               # 通用组件
│       ├── pages/                    # 页面组件
│       ├── services/                 # API 服务层
│       │   ├── api.ts                #   Axios 实例 & 拦截器
│       │   ├── auth.ts               #   认证接口
│       │   ├── health.ts             #   健康数据接口
│       │   ├── medication.ts         #   用药管理接口
│       │   ├── forum.ts              #   论坛接口
│       │   ├── community.ts          #   社区服务接口
│       │   ├── admin.ts              #   管理接口
│       │   ├── extra.ts              #   扩展功能接口
│       │   └── message.ts            #   消息接口
│       └── utils/                    # 前端工具
└── database/                         # 数据库脚本
    └── full_database_setup.sql       # 完整建库建表 + 测试数据
```

---

## 🚀 快速开始

### 环境要求

| 依赖 | 版本 |
|------|------|
| JDK | 17+ |
| MySQL | 8.0+ |
| Node.js | 18+ |
| Maven | 3.8+ |

### 1. 克隆项目

```bash
git clone https://github.com/your-username/elder-health-system.git
cd elder-health-system
```

### 2. 初始化数据库

```sql
-- 使用 MySQL 客户端执行
source database/full_database_setup.sql
```

> 脚本会自动创建数据库 `elder_health_system`、61 张业务表，并插入完整测试数据。

### 3. 启动后端

```bash
cd backend
mvn spring-boot:run
```

> 默认端口 `8080`，API 基础路径 `/api`

### 4. 启动前端

```bash
cd frontend
npm install
npm run dev
```

> 默认端口 `5173`，浏览器访问 http://localhost:5173

---

## 🔑 测试账号

所有测试账号密码均为 `123456`

| 角色 | 用户名 | 姓名 | 说明 |
|------|--------|------|------|
| 👴 长者 | `wangdaye` | 王大爷 | 含完整一个月健康数据 |
| 👴 长者 | `linainai` | 李奶奶 | 含血糖/病历数据 |
| 👴 长者 | `zhangbobo` | 张伯伯 | 含心率数据 |
| 👨 亲属 | `wangxiaoming` | 王小明 | 已绑定王大爷 |
| 👩 亲属 | `wangxiaohong` | 王小红 | 已绑定王大爷 |
| 🏢 社区 | `zhangzhanzhang` | 张站长 | 社区管理员 |
| 🤝 志愿者 | `xiaochen` | 小陈 | 含服务记录 |
| 🤝 志愿者 | `xiaoliu` | 小刘 | 含服务记录 |
| ⚙️ 管理员 | `admin` | 系统管理员 | 最高权限 |

> 📌 更多测试账号见数据库脚本中的 INSERT 语句

---

## 📡 API 接口总览

所有接口基础路径: `/api`，需携带 JWT Token（登录/注册除外）。

### 认证模块 `/auth`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/auth/login` | 用户登录 |
| POST | `/auth/register` | 用户注册 |
| GET | `/auth/profile` | 获取个人信息 |
| PUT | `/auth/profile` | 更新个人信息 |
| POST | `/auth/profile/avatar` | 上传头像 |
| POST | `/auth/verify-request` | 提交实名认证 |
| GET | `/auth/my-verify-requests` | 我的认证记录 |

### 健康管理 `/health`

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/health/bp` | 记录血压 |
| GET | `/health/bp/latest` | 最新血压 |
| GET | `/health/bp/list` | 血压历史 |
| POST | `/health/glucose` | 记录血糖 |
| GET | `/health/glucose/list` | 血糖历史 |
| POST | `/health/hr` | 记录心率 |
| GET | `/health/hr/list` | 心率历史 |
| POST | `/health/body` | 记录体征 |
| GET | `/health/body/latest` | 最新体征 |
| POST | `/health/sleep` | 记录睡眠 |
| GET | `/health/sleep/list` | 睡眠历史 |
| POST | `/health/activity` | 记录运动 |
| GET | `/health/activity/list` | 运动历史 |
| POST | `/health/diet` | 记录饮食 |
| GET | `/health/diet/list` | 饮食历史 |
| GET | `/health/alerts` | 健康预警列表 |
| GET | `/health/weekly-report` | 周报分析 |
| GET | `/health/dashboard` | 健康仪表盘 |

### 用药管理 `/meds`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/meds` | 药品列表 |
| POST | `/meds` | 添加药品 |
| POST | `/meds/:id/checkin` | 服药打卡 |
| GET | `/meds/checkins` | 打卡历史 |
| PUT | `/meds/:id` | 更新药品 |
| DELETE | `/meds/:id` | 删除药品 |
| PUT | `/meds/:id/stop` | 停药 |
| PUT | `/meds/:id/resume` | 恢复用药 |
| GET | `/meds/adherence` | 依从性统计 |
| GET | `/meds/today-reminders` | 今日提醒 |

### 社交论坛 `/forum`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/forum/channels` | 频道列表 |
| POST | `/forum/channels/:id/join` | 加入频道 |
| GET | `/forum/posts` | 帖子列表 |
| GET | `/forum/posts/:id` | 帖子详情 |
| POST | `/forum/posts` | 发帖 |
| POST | `/forum/posts/:id/comment` | 评论 |
| POST | `/forum/posts/:id/like` | 点赞 |
| POST | `/forum/posts/:id/favorite` | 收藏 |
| POST | `/forum/posts/:id/report` | 举报 |
| GET | `/forum/search` | 搜索帖子 |

### 社区服务

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/notices` | 通知列表 |
| POST | `/community/activities` | 创建活动 |
| GET | `/community/activities` | 活动列表 |
| POST | `/appointments` | 预约便民服务 |
| POST | `/consults` | 提交健康咨询 |
| GET | `/records` | 病历档案列表 |

### 志愿者任务

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/volunteer/tasks` | 我的任务 |
| GET | `/community/tasks` | 全部任务 |
| POST | `/api/tasks` | 创建任务 |
| POST | `/api/tasks/:id/grab` | 抢单 |
| PUT | `/api/tasks/:id/checkin` | 签到 |
| PUT | `/api/tasks/:id/complete` | 完成任务 |
| PUT | `/api/tasks/:id/confirm` | 确认完成 |

### 管理后台 `/admin`

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/admin/users` | 用户列表 |
| PUT | `/admin/users/:id/freeze` | 冻结/解冻 |
| GET | `/admin/verify-requests` | 认证申请列表 |
| GET | `/admin/forum/reports` | 举报列表 |
| GET | `/admin/audit/login` | 登录审计 |
| GET | `/admin/alert/rules` | 预警规则 |

> 📌 完整接口约 **120+** 个，以上为核心接口摘要

---

## 🔐 角色权限矩阵

| 功能模块 | 长者 | 亲属 | 社区 | 志愿者 | 管理员 |
|----------|:----:|:----:|:----:|:------:|:------:|
| 健康数据录入 | ✅ | ❌ | ❌ | ❌ | ❌ |
| 查看长者健康 | ✅ | ✅ | ✅ | ❌ | ✅ |
| 用药管理 | ✅ | ✅(查看) | ❌ | ❌ | ❌ |
| 便民服务预约 | ✅ | ✅(代约) | ✅ | ❌ | ❌ |
| 社区活动报名 | ✅ | ✅(代报) | ✅(管理) | ✅(协助) | ❌ |
| 论坛发帖 | ✅ | ✅ | ✅ | ✅ | ✅ |
| 志愿者任务 | ✅(发布) | ✅(发布) | ✅(管理) | ✅(接单) | ❌ |
| 用户管理 | ❌ | ❌ | ❌ | ❌ | ✅ |
| 内容审核 | ❌ | ❌ | ❌ | ❌ | ✅ |
| 数据统计 | ❌ | ❌ | ✅ | ❌ | ✅ |
| SOS 求助 | ✅ | ❌ | ❌ | ❌ | ❌ |
| 轨迹追踪 | ❌ | ✅ | ❌ | ❌ | ❌ |

---

## 🗄️ 数据库设计

共 **61 张业务表**，采用 MySQL 8.0，utf8mb4 编码，支持完整外键约束。

| 模块 | 表数量 | 核心表 |
|------|:------:|--------|
| 用户系统 | 7 | `sys_user` `elder_family_binding` `user_login_audit` `user_verify_request` |
| 健康监测 | 8 | `health_bp` `health_glucose` `health_hr` `health_body` `health_sleep` `health_activity` |
| 用药管理 | 3 | `medication` `medication_checkin` `medical_history` |
| 预警系统 | 2 | `health_alert` `alert_rule` |
| 社区服务 | 8 | `community_notice` `community_activity` `activity_participant` `service_appointment` |
| 医生咨询 | 1 | `doctor_consult` |
| 社交论坛 | 10 | `forum_channel` `forum_post` `forum_comment` `forum_like` `forum_post_report` |
| 志愿者管理 | 10 | `volunteer_task` `volunteer_profile` `task_timeline` `volunteer_assessment` |
| 社区管理 | 5 | `community` `address_access_token` `task_complaint` |
| 消息通知 | 3 | `forum_message` `family_message` `notice_read` |
| 扩展功能 | 4 | `elder_location` `family_geofence` `sos_event` `sensitive_word` |

---

## 📊 项目规模

| 指标 | 数据 |
|------|------|
| 后端 Java 代码 | **189 文件 / 9,100+ 行** |
| 前端 TS/TSX 代码 | **76 文件 / 5,400+ 行** |
| 数据库脚本 | **1,830+ 行** |
| 数据库表 | **61 张** |
| API 接口 | **120+** |
| 实体类 | **61 个** |
| Mapper 接口 | **60 个** |
| Service 类 | **16 个** |
| Controller 类 | **9 个** |
| DTO 类 | **34 个** |

---

##  配置说明

### 后端配置 (`application.yml`)

```yaml
server:
  port: 8080
  servlet:
    context-path: /api

spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/elder_health_system
    username: root
    password: 123456

jwt:
  secret: your-jwt-secret-key
  expiration: 86400000  # 24小时
```

### 前端代理 (`vite.config.ts`)

前端开发服务器默认代理 `/api` 到后端 `http://localhost:8080`。

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).

---

<p align="center">
  <sub>Built with ❤️ for a better elder community</sub>
</p>
