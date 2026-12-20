# ADR-0001：全栈技术栈与迁移策略

- 状态：Accepted
- 日期：2026-12-20
- 决策人：项目维护者

## 背景

EyeHelp 是青少年智能视力防控系统。现有 Android 工程为 2022 年的单机应用：XML + Activity/Fragment、637 行手写 `SQLiteOpenHelper`、密码明文、`MyApplication` 承载全局状态、Mob 短信 SDK、Glide 3.7 / Banner / Welcome / HelloCharts 等旧依赖。项目没有后端 API，根目录 SQL Server 脚本只是设计稿。

## 决策

1. Android 保留 Kotlin 原生，原地渐进迁移到 Compose + MVVM/UDF + Hilt + Room + DataStore。
2. 新增 Spring Boot 服务端，PostgreSQL 为业务数据库，Redis 承载验证码与限流，Flyway 管理迁移。
3. 新增 React + Ant Design 管理端，与 Android 共用 OpenAPI 契约。
4. 短信验证码由后端统一发送，默认阿里云短信；App 内移除 Mob SDK。
5. 不迁移旧 SQLite 用户数据，重置本地库；服务端通过 Flyway 种子内容。
6. 采用 API-first、离线优先：Room 作为缓存和待同步队列，PostgreSQL 是服务端事实来源。
7. 仓库保持 Android 工程在根目录，新增 `server/`、`admin/`、`infra/`、`docs/` 平级目录。

## 结果

- 正面：统一 Kotlin 技术栈；移除高风险的旧第三方 SDK；管理端与 App 共用契约；离线体验保留。
- 负面：需要维护数据库、Redis、对象存储和部署；开发环境需要 Docker；首版工作量显著增加。
- 约束：所有 App 与管理端接口以 `docs/openapi.yaml` 为准；新增接口先改契约再写实现。
- 约束：视力记录追加式写入；预约状态以服务端为准；写接口必须支持幂等。

## 备选方案

| 方案 | 结论 |
|---|---|
| Flutter / React Native 跨平台 | 放弃：现有 Kotlin 资产多，Android 系统能力依赖强，跨平台收益低 |
| Ktor 替代 Spring Boot | 备选：更轻，但安全、管理端集成和团队通用性弱于 Spring Boot |
| MySQL 替代 PostgreSQL | 放弃：PostgreSQL 约束、索引、JSON 能力更适合健康数据 |
| Vue 3 替代 React | 备选：不影响后端契约，按团队熟悉度选择 |
| 保留 Mob SDK | 放弃：后端短信可统一风控、限流与审计，并移除原生库 16 KB 风险 |
