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

阶段 7 已完成：Android 逻辑层重构（不动布局）。新增 `ui/base/BaseViewModel` 统一加载态与错误提示（服务端错误 + 本地校验错误资源），`data/remote/AppRepositories` 复用仓库实例；除启动页外，全部页面（消息、个人中心、预约、资讯、视力档案、视光中心、数据监控、打卡及其子页、健康自评、近视预测、意见反馈、系统设置、注册）已迁移到 ViewModel + StateFlow，图表聚合、时间换算、表单校验、验证码倒计时等逻辑都在 ViewModel，Activity/Fragment 只负责渲染。同时修正数据监控裸眼视力 Y 轴固定 0～1.6 的问题，改为按数据自适应视口。

阶段 8 已完成：依赖与构建清理。用 ViewPager2 重写开屏引导页（`MyWelcomeActivity`）与首页轮播，移除 `com.stephentuso:welcome`、`com.youth.banner` 两个仍依赖旧 support 库的三方库；同时移除无引用的 `androidx.legacy:legacy-support-v4`、`com.google.android.gms:play-services-plus` 与 MobSDK 仓库，`gradle.properties` 关闭配置缓存（Android Studio 每次构建注入不同的 init script，缓存始终无法复用）并保留并行与构建缓存；删除 `AndroidManifest.xml` 中重复声明的 INTERNET 权限，修正引导页首屏不显示圆点的问题。

阶段 9 已完成：图表自绘，彻底去掉旧 support 依赖。新增 `view/chart/EyeLineChartView`（纯 Canvas 绘制，支持双折线、平滑曲线、区域填充、自适应刻度与数据点标注），替换 `com.github.lecho:hellocharts-library:1.5.8`，数据监控、近视预测结果、视光中心三处折线图全部接入；随后删除该依赖并关闭 `android.enableJetifier`。此前 hellocharts 的字节码引用 `android.support.v4.widget.OverScroller`，关闭 jetifier 会在 inflate 时抛 `ClassNotFoundException`，改用自绘后该隐患消除。

阶段 10 已完成：用户可见文案外置与资源清理。健康自评的 20 道题改为 `string-array`（`assessment_questions`），近视预测的度数档位、干预手段、用眼习惯选项同样改为 `string-array`（年龄档位由 `txt_ageSuffix` 拼接）；预约状态、取消提示、“建设中”提示、自评等级确认框、问卷标题与未答提示、中药配伍的默认标题与“适用人群/注意”前缀、近视预测的坐标轴名称等硬编码中文全部迁入 `values/strings.xml` 与 `values-zh/strings.xml`。随后用脚本核对引用关系，删除 `activity_article_1`、`activity_article_4` 两个无人引用的旧布局，以及 80 条不再被代码或资源引用的字符串（旧文章内容、旧版本地中药数据、旧登录页文案，中英文同步删除）。

阶段 11 已完成：错误提示本地化。`ApiException` 增加 `@StringRes messageRes` 与 `errorCode`，`apiCall` 的业务失败、HTTP 错误、网络异常与令牌过期都改为携带资源 id，并新增扩展 `ApiException.userMessage(context)` 供无 ViewModel 的页面使用；新增 `utils/AppStrings`（只持有 applicationContext，由 `MyApplication` 初始化）解决 ViewModel 无 Context 的问题，`BaseViewModel.setError(ApiException)` 统一把错误转成可展示文案，这样只监听 `error` 的页面（17 处）也能看到本地化提示，登录页同步把失败原因写进 `errorRes`。验证方式：停掉 dev 后端后进入消息中心，连接超时后底部弹出“网络连接失败，请检查网络后重试”，页面同时回到“暂无消息”空态；恢复后端后再次进入正常加载。

阶段 12 已完成：首页迁移到 Compose。新增 `ui/screen/home/HomeScreen.kt`：品牌渐变标题栏（含消息入口）、HorizontalPager 轮播（3 秒自动切换 + 标题条 + 圆点）、四个基础功能入口、四张自助功能卡、护眼资讯列表与“更多”；`HomepageFragment` 改为 `ComposeView` + `EyeHelpTheme`，只保留 `ArticleListViewModel` 与跳转逻辑，删除 `fragment_homepage.xml`；`Color.kt` 补齐首页自助卡配色（SkyDeep/SkyDark/LeafGreen/SoftPurple）。

阶段 13 已完成：图标全面矢量化。按 Android 官方推荐把 34 个业务图标与 8 个底部导航图标从 0.3～1.3KB 的小尺寸位图换成 VectorDrawable（24dp 视口、单色路径、可无限缩放），保留原资源名，因此布局与 Compose 代码无需改动；底部导航 selector 改为指向 `drawable/ic_menu_*`；彩色卡片上的图标统一用白色，浅底上的用品牌青绿，保证对比度。期间发现并解决了 AGP 增量资源合并导致新资源未进入编译用 R.txt 的问题（`generateDebugRFile --rerun-tasks`）。

阶段 14 已完成：个人中心迁移到 Compose。新增 `ui/screen/personal/PersonalScreen.kt`：标题栏复用新抽出的 `EyeHelpTopBar`（首页同步改用），青绿到蓝色的渐变资料卡（头像可点更换、昵称、脱敏手机号、胶囊“编辑”按钮），以及个人信息 / 意见反馈 / 系统设置三条入口；`PersonalFragment` 改为 `ComposeView`，只保留选图上传、错误提示与跳转，删除 `fragment_personal.xml`、`item_personal.xml`、`PersonalAdapter` 与 `Personal` bean。头像改为 OkHttp 拉取 + BitmapFactory 解码（带内存缓存），并移除已无引用的 Glide 3.7.0——它的字节码引用 `android.support.v4.app.FragmentActivity`，在 Jetifier 关闭后调用 `Glide.with()` 会抛 `NoClassDefFoundError`。真机验证：页面渲染、三条入口与编辑按钮跳转、消息入口、选图上传后头像即时刷新。

阶段 15 已完成：底部导航剩余两个标签页迁移到 Compose。新增 `ui/screen/visionrecords/VisionRecordsScreen.kt`（视力健康 / 眼屈光干预 / 眼健康发育三张彩色档案卡）与 `ui/screen/appointment/AppointmentScreen.kt`（检查/训练预约切换 + 在线预约入口 + 全部/受理中/已确认/已取消标签页 + 预约卡片，状态按语义色区分，列表为空时给空态提示）；`AppointmentViewModel` 改为直接产出 `Appointment` 界面模型，时间格式化与状态映射从界面移到 ViewModel；两个 Fragment 改为 `ComposeView`，只保留跳转与错误提示。删除 `fragment_vision_records.xml`、`fragment_appointment.xml`、`view_appointment.xml`、4 个 `tab_fragment_*.xml`、`TabFragment` 与 `AppointmentView`。至此四个底部标签页（首页、视光档案、预约问诊、个人中心）全部为 Compose。真机验证：三类档案跳转、预约列表按类型与状态双条件过滤、标签页切换、新建预约入口、详情页字段（日期与时间拆分）均正常。

阶段 16 已完成：消息中心与系统设置迁移到 Compose。新增 `ui/screen/message/MessageCenterScreen.kt`（返回标题栏、消息卡片、未读红点、详情弹窗）与 `ui/screen/setting/SystemSettingScreen.kt`（版本更新 / 退出登录两行 + 退出确认弹窗），并把二级页面共用的 `EyeHelpBackTopBar` 抽到 `ui/components/Controls.kt`；`MessageCenterViewModel` 改为在 ViewModel 内把 DTO 转成 `MessageItem`（时间格式化下沉），已读成功后就地更新列表状态，红点无需重建列表即可消失。两个 Activity 改为 `setContent`，只保留提示与跳转。删除 `activity_message_center.xml`、`item_message.xml`、`activity_system_setting.xml`、`MessageAdapter`、`Message` bean、`BadgeHelper`、`ImageUtils`，以及 `msgState_*`、`cd_messageImg` 两个不再被引用的字符串。真机验证：消息列表与未读红点、点击弹窗并同步服务端已读（库中 `is_read` 变更、红点即刻消失）、空态、版本更新提示、退出登录确认弹窗均正常。

阶段 17 已完成：意见反馈迁移到 Compose。新增 `ui/screen/feedback/FeedbackScreen.kt`：返回标题栏、品牌渐变说明横幅、红色必填星号、建议/投诉胶囊切换、无浮动标签的多行输入框、提交按钮（提交中转为加载态）、我的反馈记录卡片（类型 + 待处理/已回复语义色标签 + 内容 + 时间 + 管理员回复块）、空态与提交成功弹窗；`FeedbackViewModel` 新增 `FeedbackRecord` 界面模型，把 DTO 转换、时间格式化和输入内容一并收进 UiState，界面只做渲染；`FeedbackActivity` 改为 `setContent`，只保留错误提示与返回。删除 `activity_feedback.xml`、`item_feedback_record.xml` 与 `FeedbackRecordAdapter`。真机验证：空态、输入提交后弹出提交成功弹窗、记录即时回显并带“待处理”标签、建议/投诉切换、空内容提交弹出“请输入您的意见”提示均正常。

阶段 18 已完成：编辑个人信息迁移到 Compose。新增 `ui/screen/personal/ProfileEditScreen.kt`：返回标题栏 + 白卡片四行资料（姓名、年龄、性别可点开弹窗修改，手机号为登录账号仅展示且不带箭头），姓名/年龄复用带输入框的弹窗（年龄弹数字键盘），性别由原来手输文本改为“男/女”单选弹窗；`ProfileEditViewModel` 补齐性别枚举常量，并把年龄 1~120 的校验从旧弹窗挪进 ViewModel；`EditUserInfoActivity` 改为 `setContent`，只保留“修改成功”与错误提示。删除 `activity_edit_user_info.xml`、`item_user_info.xml`、`view_alert_dialog.xml`、`UserInfoAdapter`、`UserInfo` bean、`AlertDialogView`，以及不再被引用的 `txt_itemValue`、`txt_colon` 两个字符串。真机验证：四行资料读取正确、年龄修改后弹“修改成功”且行内即时刷新、性别单选弹窗默认选中当前值、点击手机号行无响应。

阶段 19 已完成：视光中心迁移到 Compose。新增通用折线图 `ui/components/LineChart.kt`（`EyeLineChart` + `LineChartSeries`，纯 Compose Canvas 绘制：虚线网格、Y 轴 1/2/5 刻度、X 轴隔点标签、双折线、区域填充、数据点数值标注，刻度算法从旧 `EyeLineChartView` 原样搬过来），供数据监控与近视预测页后续复用；新增 `ui/screen/vision/VisionCenterScreen.kt`（返回标题栏、基础视力信息卡 + 红色“修改”、趋势指标胶囊切换、左右眼图例、提示文案、图表卡片）；`VisionCenterActivity` 改为 `setContent`，保留 `onResume` 重新拉取与错误提示，删除 `activity_vision_center.xml` 与旧的 databinding 用法。真机验证：最近一次记录的裸眼视力取值正确、缺失项显示“无”、切到眼轴长度后纵轴名与刻度同步更新、折线图网格/刻度/数据点与旧版一致、“修改”可跳转填写视力数据页。

阶段 20 已完成：剩余 22 个 XML 页面一次性迁移到 Compose，App 内业务页面全部 Compose 化。护眼打卡三页（`ClockInScreen` / `ClockInTaskDetailsScreen` / `AddClockInTaskScreen`，含自评等级拦截弹窗、任务卡片与状态、详情配图与打卡、添加任务，`AddClockInTaskViewModel` 用 `ClockInTaskDraft` 取代 bean）；健康自评（`HealthSelfAssessmentScreen`，20 题来自 `string-array`，未答完改为页内红字定位到具体题号，结果弹窗保留重新测评）；数据采集/监控（`DataCollectionScreen` 两张彩色入口、`WriteVisionDataScreen` 四组左右眼输入与校验、`DataMonitoringScreen` 裸眼视力/眼轴趋势 + 预测入口）；近视预测（`MyopiaPredictionScreen` 四个条件下拉与缺项提示、`MyopiaPredictionResultScreen` 说明配图 + `EyeLineChart` 双折线 + 结论卡）；视力标准三页（入口卡与两张标准表，表格组件在包内共用）；中药配伍两页（推荐列表 + 自评等级确认/未自评提示弹窗 + 详情）；文章列表与详情（列表复用 `ArticleListViewModel`，详情新增 `ArticleDetailsViewModel` 按 id 拉取并按空行分段）；视力档案三个子页（共用 `VisionRecordTips` 提示条）；预约两页（`AppointmentCreateScreen` 把旧 `citypickerview` 换成 Compose 三列联动弹窗、直接读取其 assets 城市数据，日期/时间仍用系统选择器，校验与提示保持等价；`AppointmentDetailsScreen` 详情 + 删除/修改）；注册页（`RegisterScreen`，验证码倒计时与 dev 回填、注册成功跳转保持原逻辑）。新增页面内部共用组件 `ui/screen/appointment/AppointmentCommon.kt` 与 `ui/screen/visionrecords/VisionRecordTips.kt`。删除全部业务布局（打卡 3、自评 2、数据采集/监控 5、近视预测 2、视力标准 3、中药 3、文章 3、档案子页 5、预约 3、注册 1）与 7 个 Adapter、对应 bean，以及迁移后无引用的自定义 View（`EyeLineChartView`、`MyLineChart`、`TableView`、`TableTitleView`、`CardTitleView`、`TitleBackView`、`TitleMessageView`、`TitleView`、`AlertDialogView`）、`BaseLoginActivity`、`MyApplication.CLOCK_IN_STATE_NULL` 之外的视图辅助类与 5 个 `view_*.xml`；脚本核对引用后清理 19 条失效字符串。现在 `res/layout` 只剩 `activity_base_home`、`activity_launcher`、`activity_welcome` 与轮播 item。真机验证（A83BCP3525407363）：打卡自评拦截→自评→添加“揉拍疗法”→列表回显→任务详情、数据采集两入口、填写视力数据、数据监控图表、近视预测四条件→结果页图表与结论、视力标准两表、中药配伍（未自评拦截与自评后等级确认）→详情、文章列表→详情、三个档案子页、新建预约城市三列联动与线下采集固定“检查预约”、预约详情、注册页打开与回登录页均正常，全程无崩溃；测试产生的自评、打卡任务与临时预约记录已清理。

阶段 21 已完成：启动页、引导页与主界面容器迁移到 Compose，App 内不再有任何业务布局 XML。新增 `LauncherScreen`（白底 Logo + 加载态）、`WelcomeScreen`（HorizontalPager 三页引导 + 圆点指示器 + 跳过/开始使用）、`MainScreen`（底部四标签导航）；`BaseHomeActivity` 改为 `setContent` 并把四个 Fragment 的数据与跳转全部收进 Activity（文章、预约、个人中心 ViewModel 仍在此层，切换标签与 `onResume` 时按需刷新，头像上传改为系统图片选择器 + 协程读取），删除 4 个 Fragment、`activity_base_home.xml` 与启动/引导 3 个布局，`res/layout` 目录已清空删除。同时做资源审计：删除 28 个失效图片资源、25 个未使用颜色、13 个未使用尺寸、4 个无引用 style；把健康自评“未答完”提示还原为旧版 Toast（`请填写问题N`），近视预测结果折线颜色还原为旧版 #F04937 / #458DFB；按 lint 要求把组合内的 `context.getString` 改为 `stringResource` 预先解析，修复 `LocalContextGetResourceValueCall` 错误；按 lint 提示再清理 6 个未使用字符串/整数资源，最终 `lintDebug` 为 0 error / 43 warning（剩余为文案破折号、UseKtx 等风格建议）。真机验证：清空数据后启动 → 三页引导（插图、圆点、开始使用）→ 登录 → 四个底部标签切换与选中态、首页内容、预约页、个人中心均正常，自评未答完弹出“请填写问题1”。

阶段 22 已完成：lint 告警全量清零（0 error / 0 warning，报告为 No issues found）。依赖升级并清理：core-ktx 1.19.0、activity-ktx 1.13.1、coroutines 1.11.0、kotlinx-serialization 1.13.0、Retrofit 3.0.0（kotlinx-serialization 转换器切换为官方 `retrofit2:converter-kotlinx-serialization`，包名 `retrofit2.converter.kotlinx.serialization`）、OkHttp 5.5.1（`Response.body` 恒非空，头像加载去掉多余安全调用）；删除无引用依赖 RoundView、recyclerview、viewpager2、wheelview、constraintlayout、fragment-ktx（citypickerview 保留——城市数据来自其 assets）。SharedPreferences 改用 KTX `edit {}`。资源修复：22 张位图统一移入 `drawable-nodpi`（各处均以显式尺寸 + contentScale 渲染，密度桶不影响显示）、`drawable-v24`/`mipmap-anydpi-v26` 目录合并（minSdk 26 无需版本限定）、删除自适应图标冗余密度位图并补 `<monochrome>`、`txt_clockInTask_targetMinutes` 改 plurals（Compose 侧用 `pluralStringResource`）、区间连字符统一为 en dash、manifest 补 `dataExtractionRules` + `fullBackupContent`（均全量排除备份）、`tools:replace` 移除无冲突的 allowBackup。调试明文 HTTP 改用 `src/debug/lint.xml` 抑制 `InsecureBaseConfiguration`（`tools:ignore` 在 network_security_config 中不合法——network security config 解析器不认 tools 命名空间，曾导致启动即崩；同时确认根元素必须写作 `<network-security-config>` 连字符格式）。真机验证：启动→主页（轮播与文章图 nodpi 渲染正常）→文章详情（Retrofit 3 请求链路正常）→打卡页自评拦截弹窗，全程无崩溃。

阶段 23 已完成：交互精简与页面瘦身。登录改为两步（`LoginScreen` 手机号页 + `CodeVerifyScreen` 验证码页同一 Activity 内切换，返回键在验证码页退回手机号页）：手机号页含 +86 区号胶囊（点击弹居中选择器，暂只有大陆一项）、隐私协议勾选与「下一步」；未勾选协议点「下一步」由 `AgreementPromptSheet` 从底部弹出提示，点「同意并继续」即勾选并继续；协议名可点开 `AgreementDialog` 查看条款（`string-array` 存放，中英各一份）。验证码页为 6 个独立格子承载一个透明输入框，支持整串粘贴、输满 6 位自动提交、60 秒重发倒计时。校验结果分流：已注册直接进主页，未注册带 `registrationToken` 进资料补全页（原注册页改造成 `ProfileSetupScreen`，只填姓名/年龄/性别，不再重复输手机号与验证码）；`RegisterViewModel` 精简为只做姓名年龄校验与注册提交。新增通用选择器 `ui/components/PickerDialog.kt`（`NumberPickerDialog` 数字档位、`OptionPickerDialog` 文本选项，均为居中弹窗、选中项高亮并自动滚到可视区中间），年龄在资料补全页与个人信息页都由键盘输入改为弹窗选择。页面瘦身：视光档案由 3 个 112dp 通栏色块改为「说明卡 + 三行紧凑入口」（图标 + 标题 + 一句话说明 + 箭头），眼屈光干预与眼健康发育档案页的大图收进白卡片（`heightIn(max = 320.dp)` + `ContentScale.Fit`）并补图注，不再用 570dp 定高图撑满屏幕。同步清理 10 条失效字符串与 2 个 integer 资源，`lintDebug` 保持 No issues found。真机验证（A83BCP3525407363）：清数据 → 引导页 → 登录页（区号、协议两行不折词）→ 输号点「下一步」弹出协议底部提示 →「同意并继续」进验证码页（debug 码自动回填、倒计时 56s）→ 老号登录进主页 / 新号进资料补全页 → 年龄居中弹窗选择 → 视光档案页三行入口渲染正常，全程无崩溃。

阶段 24：功能收敛为首页、视力档案、护眼计划、我的四个主模块。首页保留最近视力、快速记录、今日任务与少量文章；视力档案合并原视光中心、数据采集、数据监控和三个静态模板入口，统一提供新增、历史、指标趋势与记录详情；护眼计划保留真实打卡，自评改为可选参考，不再强制弹窗拦截。在线预约因医院、医生和家属均为写死示例数据而从 App 移除，待接入真实号源后再开放。固定公式近视预测的 App 页面、客户端接口、服务端接口及演示数据全部删除，改为至少 3 次本人有效记录才展示的变化参考，只比较已记录数据，不外推未来度数。

### 设计规范（UI 重做基线）

新页面统一使用 `ui/theme` 下的设计 Token，不再手写色值与字号：

- 色板：`Color.kt`（品牌青绿 Teal 6 阶、语义 Green/Amber/Red/Blue、中性 9 阶）
- 语义色：`Theme.kt` 中的 `EyeHelpColors`，通过 `MaterialTheme.eyeHelpColors.success / warning / info` 取用
- 字阶：`Type.kt`（display 30 → label 13，共 10 级）
- 圆角：`Shape.kt`（8 / 10 / 12 / 20 / 28dp）
- 间距与尺寸：`Spacing.kt`（4dp 网格；按钮 52dp、输入框 56dp、图标 16/20/24dp）
- 通用控件：`ui/components/Controls.kt`（EyeHelpTopBar / EyeHelpBackTopBar / EyeHelpPrimaryButton / EyeHelpTextField / EyeHelpCard / LoadingOverlay）
- 选择器：`ui/components/PickerDialog.kt`（NumberPickerDialog / OptionPickerDialog，居中弹窗、选中项高亮）
- 图表：`ui/components/LineChart.kt`（EyeLineChart，双折线、虚线网格、刻度与数据点标注）

可视化规范见 [docs/design-system.html](docs/design-system.html)。
