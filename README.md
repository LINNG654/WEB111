# 景区游客量智能管理系统

> 四川传媒学院《Web 应用开发》课程第 1 组项目 · Spring Boot + Vue 3 前后端分离实现

## 项目简介

本项目面向景区游客拥挤度监测场景，采用前后端分离架构实现。

系统以“区域 + 当前人数 + 拥挤阈值 + 超载阈值”为核心模型，把各区域实时状态划分为正常（NORMAL）、拥挤（CROWDED）、超载（OVERLOAD）三个等级，并提供：

- 游客端实时拥挤度看板，每 3 秒自动轮询刷新；
- 管理端区域管理、阈值配置、客流模拟上报、预警处理；
- 数据统计与排行，辅助管理人员进行分流决策。

## 技术栈

### 后端

- Java 21
- Spring Boot 3.5.16
- MyBatis-Plus 3.5.11
- MySQL 8.0
- HttpSession + `LoginInterceptor` 登录态与角色校验
- Maven 构建

### 前端

- Vue 3.5
- Vite 6
- Vue Router 4
- Pinia 2
- Element Plus 2.8
- ECharts 5
- Axios 1.7（统一封装于 `frontend/src/api/request.js`）

## 目录结构

```text
WEB111/
├─ backend/                         # Spring Boot 后端工程
│  ├─ pom.xml
│  └─ src/main/
│     ├─ java/com/scenic/
│     │  ├─ auth/                   # 登录、退出、当前用户
│     │  ├─ area/                   # 区域管理与阈值配置
│     │  ├─ flow/                   # 客流模拟上报
│     │  ├─ common/                 # Result、分页、异常、等级计算工具
│     │  └─ config/                 # 登录拦截器、跨域、MyBatis-Plus 配置
│     └─ resources/application.yml
├─ frontend/                        # Vue 3 + Vite 前端工程
│  └─ src/
│     ├─ api/                       # 业务接口与 Axios 统一封装
│     ├─ components/                # 区域卡片、统计卡片、等级标签
│     ├─ layouts/                   # 公共布局与管理端布局
│     ├─ router/                    # 路由与守卫
│     ├─ stores/                    # Pinia 登录态
│     └─ views/                     # 登录页、看板、管理端页面
├─ docs/                            # 需求说明书、汇报讲稿、答辩材料
│  └─ screenshots/                  # 系统核心界面截图
├─ run-backend.ps1                  # 单独启动后端
├─ run-frontend.ps1                 # 单独启动前端
├─ start-all.ps1                    # 一键启动前后端
└─ stop-all.ps1                     # 一键停止前后端
```

## 环境要求

| 组件 | 版本要求 | 说明 |
| --- | --- | --- |
| JDK | 21 及以上 | `backend/pom.xml` 中 `java.version` 为 21 |
| Maven | 3.8 及以上 | 用于构建并启动 Spring Boot |
| MySQL | 8.0 及以上 | 数据库名 `scenic_flow` |
| Node.js | 18 及以上 | Vite 6 运行环境 |
| 浏览器 | Chrome / Edge 新版 | 访问前端页面 |

## 数据库初始化（MySQL + init.sql）

1. 启动本地 MySQL 8.0，创建数据库（字符集使用 `utf8mb4`）：

   ```sql
   CREATE DATABASE IF NOT EXISTS scenic_flow
     DEFAULT CHARACTER SET utf8mb4
     COLLATE utf8mb4_unicode_ci;
   ```

2. 导入项目根目录的 `init.sql`（包含建表语句与演示账号数据）：

   ```bash
   mysql -uroot -p scenic_flow < init.sql
   ```

   也可以使用 Navicat / DataGrip：连接本地 MySQL → 选中 `scenic_flow` → 右键“运行 SQL 文件” → 选择 `init.sql`。

3. 检查 `backend/src/main/resources/application.yml` 中的数据库连接信息，默认如下：

   ```yaml
   username: root
   password: root
   ```

   如果本机 MySQL 的账号或密码不同，请先修改该文件再启动后端。

> 若当前仓库中暂时没有 `init.sql`，请向组长获取数据库初始化脚本后再执行上述导入步骤。

## 启动项目

### 方式一：PowerShell 一键启停

在项目根目录打开 PowerShell，执行：

```powershell
.\start-all.ps1
```

脚本会在两个新窗口中分别启动后端（`http://localhost:8080`）和前端（`http://localhost:5173`）。

停止服务：

```powershell
.\stop-all.ps1
```

> 如提示脚本执行被禁止，可先执行：`Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`。

### 方式二：分别启动

后端：

```powershell
cd backend
mvn spring-boot:run
```

前端：

```powershell
cd frontend
npm install
npm run dev
```

启动完成后访问 `http://localhost:5173`。前端 Vite 已将 `/api` 代理到 `http://localhost:8080`。

## 演示账号

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 管理员 | `admin` | `admin123` |
| 普通游客 | `tourist` | `tourist123` |

## 接口一览（14 个 REST 接口）

统一前缀：`/api`；统一响应结构：`{ "code": 200, "message": "success", "data": ... }`。

| 序号 | 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- | --- |
| 1 | POST | `/api/auth/login` | 公开 | 登录，校验成功后把用户信息写入 HttpSession |
| 2 | POST | `/api/auth/logout` | 公开（已登录用户调用） | 退出登录并销毁服务端 Session |
| 3 | GET | `/api/auth/me` | 登录用户 | 获取当前登录用户信息 |
| 4 | GET | `/api/area/realtime` | 公开 | 获取全部区域实时状态（看板每 3 秒轮询） |
| 5 | GET | `/api/area/page` | ADMIN | 区域分页查询，支持按名称模糊搜索 |
| 6 | POST | `/api/area` | ADMIN | 新增区域 |
| 7 | PUT | `/api/area/{id}` | ADMIN | 编辑区域信息与拥挤/超载阈值 |
| 8 | PUT | `/api/area/{id}/threshold` | ADMIN | 单独配置拥挤阈值与超载阈值 |
| 9 | DELETE | `/api/area/{id}` | ADMIN | 删除区域（存在未处理预警时禁止删除） |
| 10 | POST | `/api/flow/report` | ADMIN | 客流模拟上报，`type` 为 `IN` / `OUT`，`delta` 为正整数 |
| 11 | GET | `/api/stats/trend` | ADMIN | 近 N 天入园/离园人数趋势 |
| 12 | GET | `/api/stats/ranking` | ADMIN | 区域当前在园人数 TOP N |
| 13 | GET | `/api/warning/page` | ADMIN | 预警记录条件筛选与分页 |
| 14 | PUT | `/api/warning/{id}/handle` | ADMIN | 预警一键处理 |

### 权限与状态码说明

- 除 `/api/auth/login`、`/api/auth/logout`、`/api/area/realtime` 外，其余接口均需登录；
- `/api/area/**`（不含 `realtime`）、`/api/flow/**`、`/api/warning/**`、`/api/stats/**` 仅 `ADMIN` 角色可访问，普通游客访问返回 403；
- 会话过期或未登录返回 401，前端统一拦截后清除本地登录缓存并跳转 `/login`；
- 业务异常返回对应 code：400 参数错误、404 资源不存在、500 服务器错误。

## 拥挤等级规则

| 等级 | 英文标识 | 判定条件 | 前端颜色 |
| --- | --- | --- | --- |
| 正常 | `NORMAL` | 当前人数 < 拥挤阈值 | 绿色 |
| 拥挤 | `CROWDED` | 拥挤阈值 ≤ 当前人数 < 超载阈值 | 橙色 |
| 超载 | `OVERLOAD` | 当前人数 ≥ 超载阈值 | 红色 |

阈值约束：拥挤阈值与超载阈值均为正整数，且超载阈值必须大于拥挤阈值。

## 界面预览

| 登录页 | 游客实时看板 |
| --- | --- |
| ![登录页](docs/screenshots/01-login.png) | ![游客实时看板](docs/screenshots/02-tourist-dashboard.png) |

| 管理端实时看板 | 区域管理 |
| --- | --- |
| ![管理端实时看板](docs/screenshots/03-admin-board.png) | ![区域管理](docs/screenshots/04-area-management.png) |

| 阈值配置 | 客流模拟上报 |
| --- | --- |
| ![阈值配置](docs/screenshots/05-area-threshold-dialog.png) | ![客流模拟上报](docs/screenshots/06-flow-report.png) |

| 预警管理 | 预警处理 |
| --- | --- |
| ![预警管理](docs/screenshots/07-warning-management.png) | ![预警处理](docs/screenshots/08-warning-handle-dialog.png) |

![数据统计](docs/screenshots/09-stats-analysis.png)

## 常见问题

1. **8080 / 5173 端口被占用**：执行 `.\stop-all.ps1` 结束占用端口的进程后重新启动。
2. **登录后接口仍返回 401**：确认 Axios 实例已设置 `withCredentials: true`，并检查后端跨域配置是否允许携带凭证。
3. **数据库连接失败**：确认 MySQL 已启动、已创建 `scenic_flow` 数据库并导入 `init.sql`，同时核对 `application.yml` 中的账号密码。
4. **前端依赖安装失败**：删除 `frontend/node_modules` 后重新执行 `npm install`，或切换 npm 镜像源。
