# 人力资源管理系统（HR Management System）

基于 Spring Boot + MyBatis-Plus + Vue 3 / Element Plus 的人事管理系统，覆盖员工、部门、合同、考勤、请假、薪资、用户与角色、统计看板等模块。前后端分离，JWT 鉴权。

> 本仓库为私有项目，用于课程实践与个人开发，不含真实生产数据或凭据。

## 技术栈

| 层级 | 技术与版本 |
|---|---|
| 后端 | Java 17、Spring Boot 3.2.7、Spring Security、MyBatis-Plus 3.5.7、JJWT 0.11.5 |
| 数据库 | MySQL 8.0 |
| 前端 | Vue 3.4、Element Plus 2.6、Pinia、Vue Router、ECharts、Vite 6.4 |
| 测试 | JUnit 5 + MockMvc、Vitest 4 + Vue Test Utils |

## 功能模块

- 员工档案、部门树、合同管理
- 考勤记录、请假申请与审批
- 薪资记录、提醒
- 用户登录/注册、JWT 刷新、角色与权限
- 统计看板（Dashboard）
- 操作日志

## 目录结构

```text
src/main/java/com/company/hrmanagementsystem/
  controller/     # 12 个控制器（含仅 dev 生效的 TestController）
  service/        # 业务接口与实现
  mapper/         # MyBatis-Plus Mapper
  entity/         # 11 个实体
  config/         # Security、JWT、权限拦截器等
  common/         # 通用响应、异常与工具
src/main/resources/
  mapper/*.xml           # 11 个 MyBatis 映射文件
  application-example.yml # 配置示例（无真实凭据）
src/test/java/           # 控制器与上下文测试
src/test/resources/
  application-test-example.yml
  sql/init-test-data.sql # 测试演示数据（无真实个人信息）
hr-management-frontend/  # Vue 3 前端
```

## 快速开始

### 1. 准备数据库

项目**未附带建表 SQL**。请先创建数据库（默认库名 `hr_management_system`，字符集 `utf8mb4`），并依照 `entity/` 与 `mapper/*.xml` 中的字段自行建表。

```sql
CREATE DATABASE IF NOT EXISTS hr_management_system
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;
```

> 不提供 SQL 是因为原工程中没有建表脚本，避免臆造表结构。需要完整表结构时，请从你本地正在运行的数据库中导出。

### 2. 配置后端

```bash
cp src/main/resources/application-example.yml src/main/resources/application.yml
```

在本地 `application.yml` 中填写：

- `DB_PASSWORD`：本机 MySQL 密码
- `JWT_SECRET`：至少 32 字节的随机字符串
- 如有需要，覆盖 `DB_URL` / `DB_USERNAME`

真实的 `application.yml` 已被 `.gitignore` 排除，不会进入版本库。

### 3. 启动

```bash
# 后端 → http://localhost:8080/hr
./mvnw spring-boot:run

# 需要本地调试端点（/test/**）时：
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# 前端 → http://localhost:3000
cd hr-management-frontend
npm install
npm run dev
```

前端开发服务器把 `/hr` 代理到 `http://localhost:8080`。

## 测试

### 后端

```bash
# 1) 准备测试配置（需要本机 MySQL）
cp src/test/resources/application-test-example.yml src/test/resources/application-test.yml
# 在 application-test.yml 中填写 DB_PASSWORD，并设置 JWT_SECRET（至少 32 字节）

# 2) 运行测试
./mvnw test
```

测试会通过 `src/test/resources/sql/init-test-data.sql` 初始化演示账号（`admin` / `password`）与基础数据。

### 前端

```bash
cd hr-management-frontend
npm install
npm run test:unit
npm run build
```

## 安全说明与已知限制

- `TestController`（`/test/password-check`、`/test/health`）仅在 `dev` profile 下注册；默认启动不会暴露。
- `JwtUtil` **不再提供默认密钥**：启动时必须通过 `jwt.secret` / `JWT_SECRET` 提供至少 32 字节的密钥，否则应用会拒绝启动。
- 演示账号 `admin` / `password` 仅用于本地测试，部署前必须修改。
- 认证使用 `Authorization: Bearer <JWT>`，不依赖 Cookie，因此关闭 CSRF 是刻意的无状态设计；`/stats/**` 已改为需要认证。
- CORS 仍允许任意来源，便于前后端分离调试；生产环境需要收紧为明确的前端域名。
- 项目没有建表 SQL，也没有数据库初始化迁移；这是本仓库的已知缺口，README 不虚构脚本。
- `.env`、真实 `application*.yml`、日志与构建产物均不入库。

## 本次治理（2026-12-09）

- 恢复此前被过度剔除的文件：`mvnw`、`mvnw.cmd`、`.mvn/wrapper/maven-wrapper.properties`、`hr-management-frontend/README.md`、`EmployeeControllerTest.java`。
- 新增 `README.md`、`application-example.yml`、`application-test-example.yml`；恢复测试种子 `init-test-data.sql`。
- `TestController` 增加 `@Profile("dev")`；`JwtUtil` 移除弱默认密钥并增加启动校验；`/stats/**` 改为需要认证。
- 前端 `vite` 对齐到 `^6.4.6`，与 `vitest@4` 的 peer 要求一致；5 个前端测试与生产构建通过。
- 后端 `mvn compile` 通过；数据库相关测试因本机未启动 MySQL 未执行。
