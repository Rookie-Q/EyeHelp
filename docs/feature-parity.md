# EyeHelp 功能对照表

状态说明：`待迁移` 表示旧功能仍在运行、新入口尚未验收；`迁移中` 表示新旧并存；`已迁移` 表示 Android 新入口已切换服务端接口、旧入口代码已删除，尚待真机回归验收；`已完成` 表示新入口验收通过、旧代码可删除。

| 模块 | 旧入口 | 新入口 / 路由 | 后端 API | 离线 | 状态 |
|---|---|---|---|---|---|
| 启动与引导 | `LauncherActivity`、`MyWelcomeActivity` | Splash + Onboarding | 本地会话判断 | 是 | 已迁移 |
| 验证码登录 | `CaptchaLoginActivity` | `auth/sms` | `POST /auth/sms/send`、`POST /auth/sms/verify` | 否 | 已迁移 |
| 密码登录 | `PasswordLoginActivity`（已删除） | 用户端仅保留验证码登录 | 无 | 否 | 已完成 |
| 注册 | `RegisterActivity` | `auth/register` | `POST /auth/register` | 否 | 已迁移 |
| 找回密码 | `GetbackPasswordActivity`（已删除） | 验证码登录 / 手机号换绑 | `POST /auth/sms/send`、`POST /auth/sms/verify` | 否 | 已完成 |
| 首页 | `HomepageFragment` | `home` | `GET /content/*` | 是 | 已迁移 |
| 轮播与文章 | `HomepageFragment`、`ArticleActivity`、`ArticleDetailsActivity` | `home`、`content/articles` | `GET /content/articles`、`GET /content/articles/{id}` | 是 | 已迁移 |
| 视光中心 | `VisionCenterActivity` | `vision/center` | `GET /vision-records`、`POST /vision-records` | 是 | 已迁移 |
| 中药配伍 | `MedicinePrescriptionActivity`、`MedicinePrescriptionDetailsActivity` | `content/prescriptions` | `GET /content/prescriptions` | 是 | 已迁移 |
| 护眼打卡 | `ClockInActivity`、`AddClockInTaskActivity`、`ClockInTaskDetailsActivity` | `clock-in` | `GET/POST /clock-in/tasks`、`DELETE /clock-in/tasks/{id}`、`POST /clock-in/tasks/{id}/records`、`GET /clock-in/records` | 是 | 已迁移 |
| 视力标准 | `VisionStandardActivity`、`VisionStandard1Activity`、`VisionStandard2Activity` | `vision/standards` | `GET /content/vision-standards`、`GET /content/vision-standard-tables` | 是 | 已迁移 |
| 数据采集 | `DataCollectionActivity`、`WriteVisionDataActivity` | `vision/records/new` | `POST /vision-records` | 是（排队） | 已迁移 |
| 健康自评 | `HealthSelfAssessmentActivity` | `assessment` | `POST /health-assessment`、`GET /health-assessment/latest` | 是 | 已迁移 |
| 数据监控 | `DataMonitoringActivity` | `vision/monitor` | `GET /vision-records` | 是 | 已迁移 |
| 近视预测 | `MyopiaPredictionActivity`、`MyopiaPredictionResultActivity` | `vision/prediction` | `POST /myopia-predictions`、`GET /myopia-predictions/latest` | 否 | 已迁移 |
| 在线预约 | `AppointmentActivity`、`AppointmentDetailsActivity`、`TabFragment` | `appointments` | `GET/POST /appointments`、`POST /appointments/{id}/cancel` | 否 | 已迁移 |
| 视光档案 | `VisionRecordsFragment`、`VisionHealthRecordsActivity`、`EyeHealthDevelopmentRecordsActivity`、`RefractiveInterventionRecordsActivity` | `records` | `GET /vision-records` | 是 | 已迁移 |
| 消息中心 | `MessageCenterActivity` | `messages` | `GET /messages`、`PATCH /messages/{id}/read` | 是（缓存） | 已迁移 |
| 个人中心 | `PersonalFragment` | `profile` | `GET /me` | 否 | 已迁移 |
| 编辑资料 | `EditUserInfoActivity` | `profile/edit` | `PATCH /me` | 否 | 已迁移 |
| 反馈 | `FeedbackActivity` | `profile/feedback` | `GET /feedback`、`POST /feedback` | 否 | 已迁移 |
| 设置 | `SystemSettingActivity` | `profile/settings` | `POST /auth/logout` | 是 | 已迁移 |
| 图片上传 | `PersonalFragment`（头像） | `profile/avatar` | `POST /me/avatar`、`GET /files/avatars/{filename}` | 否 | 已迁移 |
| 管理端 | 无 | `admin/*` | `/admin/dashboard`、`/admin/users`、`/admin/appointments`、`PATCH /admin/appointments/{id}/status`、`/admin/feedback`、`POST /admin/feedback/{id}/reply` | 否 | 已迁移 |

## 删除条件

- 新入口通过功能验收，且覆盖旧入口的全部字段、状态和异常提示。
- 旧入口对应的 Activity、Fragment、Adapter、XML、Drawable 不再被引用。
- 旧依赖（Mob、Glide、Banner、Welcome、HelloCharts、WheelView、CityPicker、Gson、legacy、play-services-plus）在 `app/build.gradle` 与源码中清零。
- `MySQLiteOpenHelper`、`MyApplication` 全局状态、`ActivityCollector`、`Handler` 更新 UI 的代码全部删除。

## 阶段 4 已清理项

- 旧密码登录、找回密码页面及其布局、文案、密码输入框图片资源。
- 旧图片上传页 `ImageUploadActivity`、`activity_image_upload.xml`、`FileProvider` 与 `file_paths.xml`。
- 启动页 `READ_EXTERNAL_STORAGE` 权限申请与“拒绝权限即退出”逻辑。
- Mob 短信 SDK、本地 SQLite 数据层 `MySQLiteOpenHelper`、旧本地反馈模型 `bean/Feedback.kt`。

## 回归验收

真机（Android，局域网直连开发机）已通过：

- 启动页不再申请存储权限，无权限弹窗阻塞。
- 验证码登录：`POST /auth/sms/send` 与服务端 `debugCode` 自动回填、倒计时正常。
- 未注册手机号走注册对话框 → 注册页 → `POST /auth/register` → 直接进入主页。
- 首页轮播、功能入口与护眼资讯均来自服务端。
- 个人中心 `GET /me` 展示姓名与脱敏手机号；点击头像选图后 `POST /me/avatar` 成功，服务端落盘 `data/avatars/{userId}-{uuid}.png`，Glide 立即展示新头像。

待补充回归：

- 预约创建/取消、视光档案与数据监控图表、护眼打卡、健康自评、近视预测、反馈回复展示。
