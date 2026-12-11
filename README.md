# 人力资源管理系统（HR Management System）

基于 Spring Boot + MyBatis-Plus + Vue 3 / Element Plus 的人事管理系统，覆盖员工、部门、合同、考勤、请假、薪资、用户与角色、统计看板等模块。前后端分离，JWT 鉴权。

> 本仓库用于课程实践与个人开发，不含真实生产数据或凭据。

## 项目背景

本项目用于练习企业人事管理场景下的前后端分离开发：以员工、部门、合同、考勤、请假、薪资等模块为载体，实践 Spring Security + JWT 鉴权、MyBatis-Plus 多表 CRUD、统计看板与 Vue 3 组件化开发。项目定位为课程实践与个人练习，不宣称已达到生产级人事系统的完整度。

## 主要设计取舍

- **无状态 JWT 鉴权**：认证通过 `Authorization: Bearer` 传递，不依赖 Cookie，因此关闭 CSRF；`/stats/**` 同样要求认证。
- **Mapper XML 显式 SQL**：复杂统计与联表查询写在 `resources/mapper/*.xml`，便于审阅，不使用过度封装的动态 SQL。
- **建表脚本由实体与 Mapper 反推**：`docs/sql/schema.sql` 在隔离 MySQL 8.0.42 上验证，未在原开发库执行；上线前需按实际环境复核。
- **演示数据合成**：测试种子仅包含 `admin` 等演示账号与虚构业务数据，不含真实个人信息。

## 技术栈

| 层级 | 技术与版本 |
|---|---|
| 后端 | Java 17、Spring Boot 3.2.7、Spring Security、MyBatis-Plus 3.5.7、JJWT 0.11.5 |
| 数据库 | MySQL 8.0 |
| 前端 | Vue 3.4、Element Plus 2.6、Pinia、Vue Router、ECharts、Vite 6.4 |
| 测试 | JUnit 5 + MockMvc、Vitest 4 + Vue Test Utils |

## 系统架构

```text
Vue 3 SPA (Vite, :3000) ──/hr 代理──▶ Spring Boot (:8080/hr)
                                          │
                            Spring Security + JwtAuthenticationFilter
                                          │
                              Controller → Service → Mapper
                                          │
                                    MyBatis-Plus
                                          │
                                      MySQL 8.0
```

- 前后端分离：前端开发期由 Vite 将 `/hr` 代理到后端 `8080`，生产环境需自行配置反向代理。
- 后端为无状态 JWT 鉴权：登录接口签发 Bearer Token，`JwtAuthenticationFilter` 在 Security 过滤链中校验。
- 实体（`entity`）、Mapper 接口（`mapper`）与 XML（`resources/mapper`）一一对应，共 11 张业务表。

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

项目提供参考建表脚本 [docs/sql/schema.sql](docs/sql/schema.sql)（根据实体与 Mapper 整理，2026-12-09 已在隔离 MySQL 8.0.42 上执行验证，未在原开发库执行）。首次部署：

```bash
mysql -u root -p < docs/sql/schema.sql
```

脚本会创建 `hr_management_system` 数据库与 11 张表。若你的库名或字段不同，请按实际环境调整；请勿直接在生产库执行。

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

> 2026-12-09 在隔离 MySQL 8.0.42 上执行 `docs/sql/schema.sql` 与测试种子，后端 **13 个测试全部通过**；演示账号 `admin` / `password` 可正常登录。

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
- CORS 仅允许本地开发前端来源（`localhost:3000`、`127.0.0.1:3000`、`localhost:5173`、`127.0.0.1:5173`）；生产环境需在 `SecurityConfig` 中改为明确域名。
- `docs/sql/schema.sql` 为参考建表脚本，已在隔离 MySQL 8.0.42 上执行验证，未在原开发库执行；上线前仍建议在自有隔离库复核。
- `.env`、真实 `application*.yml`、日志与构建产物均不入库。

## 本次治理（2026-12-09）

- 恢复此前被过度剔除的文件：`mvnw`、`mvnw.cmd`、`.mvn/wrapper/maven-wrapper.properties`、`hr-management-frontend/README.md`、`EmployeeControllerTest.java`。
- 新增 `README.md`、`application-example.yml`、`application-test-example.yml`；恢复测试种子 `init-test-data.sql`。
- `TestController` 增加 `@Profile("dev")`；`JwtUtil` 移除弱默认密钥并增加启动校验；`/stats/**` 改为需要认证；CORS 收紧到本地开发来源。
- 新增 `docs/sql/schema.sql` 参考建表脚本，并在隔离 MySQL 8.0.42 上执行验证。
- 前端 `vite` 对齐到 `^6.4.6`，与 `vitest@4` 的 peer 要求一致；5 个前端测试与生产构建通过。
- 后端在隔离 MySQL 8.0.42 上启动成功，`/hr` 登录、`/stats/**` 鉴权与基础 CRUD 验证通过，**13 个测试全部通过**。

## 许可证

本仓库暂未提供 `LICENSE` 文件，默认保留所有权利（All Rights Reserved）。未经作者许可，不得复制、分发或用于商业用途；许可证策略待作者最终确认。

第三方组件的许可与版权声明见 [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)。
