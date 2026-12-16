# 景区游客量智慧管理系统（课程精简版）

> 基于 **Spring Boot 3 + MyBatis-Plus + MySQL + Vue 3** 的景区游客量智慧管理系统。
> 课程项目：《Web 应用开发》（四川传媒学院 · 2026 级计算机科学与技术专升本 03 班 · 第 1 组）。

---

## ✨ 技术栈（全部采用课堂基础技术）

| 层级 | 选型 | 说明 |
|---|---|---|
| 后端框架 | Spring Boot 3.5 + Spring MVC | 标准 Controller / Service / Mapper 三层结构 |
| 持久层 | MyBatis-Plus 3.5 | 单表 CRUD、LambdaQueryWrapper 条件构造、内置分页插件 |
| 数据库 | MySQL 8.x | 仅 4 张核心表，见 [`backend/sql/init.sql`](backend/sql/init.sql) |
| 登录鉴权 | `HttpSession` + `LoginInterceptor` | 登录存 Session，拦截器统一校验登录态（401）与管理员角色（403） |
| 实时刷新 | 前端 `setInterval` 每 3 秒定时轮询 | 无需 WebSocket，页面销毁时自动 `clearInterval` |
| 前端框架 | Vue 3 + Vite 6 + Element Plus + Pinia + Axios + ECharts | 浅色极简风界面，响应式布局 |

---

## 🗄 数据源与快速启动

### 1. 导入 MySQL 数据库
在 Navicat / DataGrip / MySQL 命令行执行 [`backend/sql/init.sql`](backend/sql/init.sql)，脚本会自动创建数据库 `scenic_flow`、4 张核心表（`sys_user`、`area`、`flow_event`、`warning_record`）并写入初始演示数据。

随后检查 [`backend/src/main/resources/application.yml`](backend/src/main/resources/application.yml) 中的数据库账号和密码（默认 `root` / `root`），按本机 MySQL 配置修改即可。

> **关于客流数据来源**：课程演示不接真实硬件闸机，初始客流来自 `init.sql`，现场演示通过管理端「实时看板 → 人数上报模拟」提交 `IN` / `OUT` 事件驱动人数与等级变化。

### 2. 启动前后端

**方式一：一键启动（Windows PowerShell）**
```powershell
.\start-all.ps1
```

**方式二：分别启动**
```powershell
# 1) 启动后端（8080 端口，使用项目内置 Maven）
.\.tools\apache-maven-3.9.9\bin\mvn.cmd -s .\.tools\settings.xml -f backend\pom.xml spring-boot:run

# 2) 启动前端（5173 端口）
cd frontend
npm install
npm run dev
```

浏览器访问 **http://127.0.0.1:5173**。

### 3. 演示账号

| 角色 | 账号 | 密码 | 权限说明 |
|---|---|---|---|
| 管理员 | `admin` | `admin123` | 登录管理后台，维护区域/阈值、模拟人数上报、处理预警、查看统计图 |
| 游客 | `tourist` | `tourist123` | 仅查看游客拥挤度看板（只读，访问管理接口返回 403） |

---

## 🗂 精简目录结构

```text
.
├─ 景区游客量智能管理系统+需求说明书.docx   # V1.1 精简版需求说明书（与代码一致）
├─ GIT_6人分工提交指南.md                  # 6 位成员 Git 分支分工与答辩话术
├─ start-all.ps1 / stop-all.ps1            # 一键启停脚本
├─ backend/
│  ├─ pom.xml                              # 仅 Spring Web + MyBatis-Plus + MySQL
│  ├─ sql/init.sql                         # MySQL 建库建表与初始化数据（4 张核心表）
│  └─ src/main/java/com/scenic/
│     ├─ ScenicFlowApplication.java
│     ├─ common/                           # Result、PageResult、异常、LevelUtil
│     ├─ config/                           # MyBatisPlusConfig、LoginInterceptor、WebConfig
│     ├─ auth/                             # HttpSession 登录/退出/当前用户
│     ├─ area/                             # 区域分页、实时列表、增删改与阈值
│     ├─ flow/                             # 模拟人数上报（IN/OUT）与等级/预警触发
│     ├─ warning/                          # 预警条件分页与一键处理
│     └─ stats/                            # 近 7 天进出趋势与区域人数排行
└─ frontend/
   ├─ package.json / vite.config.js        # /api 代理至 8080，无 WebSocket 依赖
   └─ src/
      ├─ api/  stores/  router/  styles/  utils/
      ├─ layouts/                          # PublicLayout / AdminLayout
      ├─ components/                       # AreaCard / StatCard / LevelTag / EChart
      └─ views/                            # Login / Dashboard / admin/{Board,Areas,Warnings,Stats}
```

---

## 🔌 接口一览（统一返回 `{code, message, data}`）

| 方法 | 路径 | 说明 | 权限 |
|---|---|---|---|
| POST | `/api/auth/login` | 登录并写入 `HttpSession` | 公开 |
| POST | `/api/auth/logout` | 退出并销毁 `HttpSession` | 公开 |
| GET | `/api/auth/me` | 获取当前登录用户信息 | 需登录 |
| GET | `/api/area/realtime` | 全部区域实时状态（前端每 3 秒轮询） | 公开 |
| GET | `/api/area/page` | 区域分页与名称模糊查询 | ADMIN |
| POST | `/api/area` | 新增区域（名称唯一、超载 > 拥挤） | ADMIN |
| PUT | `/api/area/{id}` | 编辑区域信息与阈值 | ADMIN |
| PUT | `/api/area/{id}/threshold` | 单独配置拥挤/超载阈值 | ADMIN |
| DELETE | `/api/area/{id}` | 删除区域（存在未处理预警时拦截） | ADMIN |
| POST | `/api/flow/report` | 模拟人数上报（`IN`/`OUT`，下限 0） | ADMIN |
| GET | `/api/warning/page` | 预警记录条件筛选分页 | ADMIN |
| PUT | `/api/warning/{id}/handle` | 预警一键处理（不可重复处理） | ADMIN |
| GET | `/api/stats/trend` | 近 N 天入园/离园人数趋势 | ADMIN |
| GET | `/api/stats/ranking` | 区域当前在园人数排行 TOP N | ADMIN |
