# EyeHelp

青少年智能视力防控系统。项目正在从单机 Android 应用重构为 **Android + Spring Boot API + React 管理端** 的全栈系统。

## 工程结构

```text
app/                  Android 客户端（原地渐进迁移到 Compose）
citypickerview/       旧城市选择模块，迁移完成后删除
server/               Spring Boot 服务端
admin/                React 管理端
infra/                Docker Compose 与部署配置
docs/                 OpenAPI 契约、功能对照表、ADR
```

## 技术栈

- Android：Kotlin、Jetpack Compose + Material 3（新版界面，按页替换旧 XML）、Retrofit/OkHttp、kotlinx.serialization、协程。
- 服务端：Kotlin、Spring Boot 4、PostgreSQL 18、Redis 8、Flyway、Spring Security。
- 管理端：React 19、TypeScript、Vite、Ant Design、TanStack Query。
- 本地基础设施：便携 PostgreSQL 18（当前机器）；Docker Compose（PostgreSQL、Redis、MinIO）作为可选方案。

## 本地启动

### 方式一：便携 PostgreSQL（当前机器，无需 Docker）

本机已安装 PostgreSQL 18.7 便携版到 `%LOCALAPPDATA%\Programs\pgsql`，数据目录为 `%LOCALAPPDATA%\eyehelp\pgdata`，数据库、用户名、密码均为 `eyehelp`。

```powershell
# 启动 / 停止 / 查看本地 PostgreSQL
powershell -ExecutionPolicy Bypass -File .\infra\postgres.ps1 start
powershell -ExecutionPolicy Bypass -File .\infra\postgres.ps1 stop
powershell -ExecutionPolicy Bypass -File .\infra\postgres.ps1 status

# 启动服务端
.\gradlew -p server bootRun

# 启动管理端
cd admin
npm install
npm run dev
```

管理端开发地址：http://localhost:3000
API 健康检查：http://localhost:8080/api/v1/health

### 服务端环境变量

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `DB_URL` | `jdbc:postgresql://localhost:5432/eyehelp` | 数据库连接串 |
| `DB_USERNAME` / `DB_PASSWORD` | `eyehelp` | 数据库账号 |
| `EYEHELP_JWT_SECRET` | 本地开发密钥 | 至少 32 字节，生产环境必须替换 |
| `EYEHELP_ACCESS_TOKEN_TTL_MINUTES` | `30` | 访问令牌有效期（分钟） |
| `EYEHELP_REGISTRATION_TOKEN_TTL_MINUTES` | `10` | 注册令牌有效期（分钟） |
| `EYEHELP_REFRESH_TOKEN_TTL_DAYS` | `30` | 刷新令牌有效期（天） |
| `EYEHELP_SMS_CODE_TTL_SECONDS` | `300` | 短信验证码有效期（秒） |
| `EYEHELP_SMS_RESEND_INTERVAL_SECONDS` | `60` | 同一手机号发送间隔（秒），低于该值返回 429 |
| `EYEHELP_SMS_MAX_ATTEMPTS` | `5` | 单条验证码允许错误次数 |
| `EYEHELP_ADMIN_USERNAME` | `admin` | 初始管理员账号 |
| `EYEHELP_ADMIN_PASSWORD` | 空 | 初始管理员密码；留空时启动生成随机密码并在日志中打印一次 |
| `EYEHELP_AVATAR_DIR` | `./data/avatars` | 头像文件落盘目录；`prod` 档默认 `/app/data/avatars` |
| `SPRING_PROFILES_ACTIVE` | 空 | 本地联调用 `dev`（回显验证码 + 演示数据），容器部署用 `prod` |

初始管理员仅在 `managers` 表为空时创建，不会覆盖已有账号。

### 短信登录联调

`dev` 档会把验证码直接写在 `sms/send` 的响应 `debugCode` 里并打到日志，方便本地与 App 联调；生产环境该字段恒为空。

1. 发送验证码：`POST /api/v1/auth/sms/send`，请求体 `{"phone":"13600000001","purpose":"LOGIN"}`。
2. 校验并登录：`POST /api/v1/auth/sms/verify`，请求体 `{"phone":"13600000001","code":"123456","purpose":"LOGIN"}`。
   - 已注册返回 `token`（accessToken + refreshToken + 用户资料）。
   - 未注册返回 `registrationRequired=true` 与 `registrationToken`。
3. 注册：`POST /api/v1/auth/register`，携带 `registrationToken`、`name`、`age`、`sex`。
4. 续期与退出：`POST /api/v1/auth/refresh`、`POST /api/v1/auth/logout`，请求体均为 `{"refreshToken":"..."}`。

验证码目前存于单实例内存，多实例部署阶段会替换为 Redis 实现，接口不变。

### Android 联调

Android 客户端已通过 Retrofit 接入服务端接口：

- API 地址默认 `http://10.0.2.2:8080/`（模拟器访问宿主机）；真机联调时在 `secrets.properties` 中增加 `API_BASE_URL=http://<开发机局域网 IP>:8080/` 后重新构建。debug 包通过 `app/src/debug/res/xml/network_security_config.xml` 放开明文 HTTP，发布包仍只允许 `localhost` 与 `10.0.2.2`。
- 已接入：短信验证码登录、注册（姓名 + 年龄）、退出登录、预约列表、提交预约、取消预约、视力记录写入（填写视力数据）、视光中心（最近一次视力信息与近 12 个月趋势）、视力健康档案列表、消息中心列表与已读、护眼资讯列表与详情、中药配伍、视力标准参考（含三张发育标准表格）、护眼打卡任务与打卡记录、数据监控（裸眼视力 / 眼轴趋势图）、健康自评（服务端计分与等级）、意见反馈（提交并查看管理员回复）、近视预测、个人中心与编辑资料、头像上传（个人中心点击头像选图）。
- `dev` 档 `sms/send` 返回的 `debugCode` 会自动填入验证码输入框并弹窗提示，便于模拟器联调。
- 令牌保存在 `eyehelp_session` SharedPreferences 中；访问令牌失效时用刷新令牌自动续期一次，失败则回到登录页。
- 启动页按本地会话判断登录态；设置页退出登录会撤销服务端刷新令牌并清理本地会话。

### 管理端联调

管理端登录复用服务端初始管理员账号。若本地库尚未创建管理员，首次启动时通过环境变量指定密码即可：

```powershell
$env:EYEHELP_ADMIN_PASSWORD='你的密码'
.\gradlew -p server bootRun --args="--spring.profiles.active=dev"
```

`dev` 档会在用户表为空时写入 3 个演示用户与 4 条预约，并补充视力记录、消息、文章、中药配伍、视力标准（文案与三张发育标准表格）、护眼打卡、健康自评与反馈演示数据，便于管理端与 App 联调；生产环境不要启用该 Profile。

### 方式二：Docker Compose（需要 Docker Desktop 与可用的虚拟化）

1. 复制环境变量模板：

   ```powershell
   Copy-Item infra/.env.example infra/.env
   ```

2. 编辑 `infra/.env`，至少填写 `EYEHELP_JWT_SECRET`（至少 32 字节）。可以这样生成：

   ```powershell
   [Convert]::ToBase64String((1..32 | ForEach-Object { Get-Random -Maximum 256 }))
   ```

   `EYEHELP_ADMIN_PASSWORD` 留空时，首次启动会生成随机管理员密码并打印一次到 `docker compose logs server`。

3. 启动全栈：

   ```powershell
   docker compose -f infra/docker-compose.yml up --build
   ```

4. 访问：

   - 管理端：http://localhost:3000（nginx 把 `/api` 反代到 `server:8080`）
   - API 健康检查：http://localhost:8080/api/v1/health
   - MinIO 控制台：http://localhost:9001

说明：

- `server` 容器固定以 `prod` 档启动：JWT 密钥无默认值、短信验证码不回显、不写入演示数据。缺少 `EYEHELP_JWT_SECRET` 时容器会直接启动失败，避免弱密钥上线。
- 头像落盘在容器内 `/app/data/avatars`，由 `avatar-data` 卷持久化，重建镜像不丢文件。
- Compose 为本地全栈联调暴露了 PostgreSQL（5432）、Redis（6379）、MinIO（9000/9001）端口；正式部署请删除这些端口映射，只保留管理端与 API。

> Redis 与 MinIO 目前只是可选组件：短信验证码仍存于单实例内存，头像存本地目录（`EYEHELP_AVATAR_DIR`），后续平移到对象存储时接口不变。

## 单独构建

```powershell
# Android
.\gradlew :app:assembleDebug

# 服务端（使用仓库根目录的 Gradle Wrapper）
.\gradlew -p server bootJar

# 管理端
cd admin
npm install
npm run dev
```

## 测试

服务端测试使用本地 PostgreSQL 的独立库 `eyehelp_test`（Testcontainers 留到 CI 阶段接入）。

```powershell
# 首次创建测试库
$env:PGPASSWORD='eyehelp'
& "$env:LOCALAPPDATA\Programs\pgsql\bin\createdb.exe" -h 127.0.0.1 -U eyehelp eyehelp_test

# 运行测试与打包
.\gradlew -p server test bootJar
```

## 契约

所有 App 与管理端接口以 [docs/openapi.yaml](docs/openapi.yaml) 为准。新增接口先改契约，再写实现。

## 当前阶段

阶段 0 已完成：工程骨架、OpenAPI 契约、Docker Compose、功能对照表。

阶段 1 已完成：PostgreSQL 与 Flyway（V1 基线、V2 业务表）、JPA 领域模型与仓库、JWT 签发校验、管理端账号登录、`/api/v1/me`、短信发送抽象、本地集成测试。

管理端联调已完成：登录页对接真实登录接口、会话保持、用户分页检索、预约分页与状态筛选，并支持预约状态流转（确认 / 完成 / 取消）、反馈列表与回复、仪表盘实时统计与最近预约。

阶段 2 已完成：短信验证码发送与校验、注册流程、访问令牌 + 刷新令牌签发与轮换、登出撤销，认证闭环有集成测试覆盖。旧 Android 业务代码尚未改动。

阶段 3 已完成：用户侧业务接口，包括视力记录键集分页与新增、预约列表/幂等创建/取消、消息列表与已读、反馈提交、内容三类公开查询；接口从 JWT 取用户身份并校验数据归属，集成测试覆盖分页、幂等与越权场景。

阶段 4 已完成：Android 端新增 Retrofit/OkHttp + kotlinx.serialization 网络层与会话存储，验证码登录、注册、退出登录、预约、视力记录、消息中心、护眼资讯、中药配伍、视力标准参考（含三张发育标准表格）、护眼打卡、数据监控趋势图、健康自评、意见反馈、近视预测、个人中心与编辑资料、头像上传均已切换到服务端接口；旧密码登录与找回密码页面、旧图片上传页（`ImageUploadActivity`）及其 `FileProvider` 已删除，启动页不再申请存储权限，Mob 短信 SDK 与本地 SQLite 数据层（`MySQLiteOpenHelper`）已移除。功能迁移与旧代码清理已完成，App 端界面重做后再统一做端到端验收（见 [docs/feature-parity.md](docs/feature-parity.md)）。

阶段 5 已完成：服务端生产档与容器部署。新增 `application-prod.yml`（JWT 密钥强制来自环境变量、关闭验证码回显、头像目录指向 `/app/data/avatars`），修正 Compose 环境变量名与 `prod` Profile，头像数据卷持久化，管理端 nginx 反代 `/api` 到 `server:8080`。

阶段 6 进行中：App UI 重做。已接入 Compose + Material 3，建立 `ui/theme`（配色、字号、圆角）与 `ui/components`（主按钮、输入框、卡片、加载遮罩）设计系统，并完成验证码登录页重做（渐变头部、卡片表单、发送倒计时、dev 验证码回填、未注册引导）。旧 XML 页面保留可用，按页迁移后再删除。注意：Compose 1.13 要求 `compileSdkMinor = 2`（即 android-37.2）。
