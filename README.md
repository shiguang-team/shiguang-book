# 拾光二手书（shiguang-book）—— 校园二手书交易平台

基于前后端分离架构的校园二手教材与图书交易平台（**Beta v0.3**），在 Alpha 核心交易链路基础上，完成了 WebSocket 实时推送、多图轮播、ISBN 教材识别、院系筛选、校园求购与智能匹配、会话聚合快捷回复、全站暗黑模式及轻量健康监控等特性交付。

## 核心功能
- **账号与安全**：手机号注册登录、JWT 鉴权、连续 5 次密码错误锁定 10 分钟、基于内存黑名单的退出注销、多标签页 `storage` 登录态同步。
- **书籍发布与检索**：支持最多 5 张实拍图上传与 `el-carousel` 轮播、ISBN-10/13 校验及高校常见教材识别回填、书名/作者/ISBN/分类/院系/价格区间多维筛选与排序、上下架原因记录与恢复。
- **实时互动与求购专区**：WebSocket 实时站内信未读提醒（`/api/ws/messages`，断线自动退避重连 + 30 秒轮询兜底）、个人中心按「书籍 + 买家」会话聚合与书主快捷回复、书籍收藏防重与删书降级、校园求购发布与 Top 5 在售智能匹配推荐。
- **体验与可观测性**：公共卡片组件 `BookCard.vue`、全站浅/深暗黑模式一键切换与持久化、移动端 `375px / 414px` 响应式适配、2C2G 轻量级系统健康探活端点 `GET /api/health`。

## 技术栈
- **后端**：Java 17 + Spring Boot 3.2.5 + Spring WebSocket + MyBatis-Plus 3.5.5 + MySQL 8.0 + JJWT 0.11.5 + JUnit 5 + Mockito + JaCoCo 0.8.12（13 个测试类共 64 条单元测试）
- **前端**：Vue 3 + Vite 5 + Vue Router 4 + Axios + Element Plus（含暗黑模式主题变量）
- **部署**：Docker + Docker Compose + Nginx 1.25（针对 2C2G 环境定向调优：JVM `-Xmx512m`、MySQL `128M` 缓冲池）

---

## 一、快速启动（Docker Compose 一键部署，推荐）

在仓库根目录执行：

```bash
docker compose up -d --build
```

启动完成后：
- **访问地址**：`http://localhost`（Nginx 监听 **80** 端口，反代 `/api/` 与 `/api/ws/` 至后端 `8080` 端口，并直读托管 `/files/` 上传图片）
- **健康检查**：`http://localhost/api/health`（返回数据库连通性、黑名单计数与 JVM 堆内存水位）
- **构建门禁**：`backend/Dockerfile` 打包阶段会自动运行全部 64 条 JUnit 5 单元测试，全部通过后才会生成后端运行镜像。

### 导入 12 本带封面演示教材（可选）
后端首次启动数据库为空时，会通过 `DataInitializer` 自动写入 3 个账号与 8 本基础演示书；如需加载含封面图、ISBN 与求购样例的 Beta v0.3 演示数据集，可执行：

```bash
bash deploy/reset-demo.sh
```

Windows PowerShell 环境下可执行：

```powershell
cmd /c "docker exec -i shiguang-mysql mysql -uroot -proot --default-character-set=utf8mb4 shiguang < db\reset_demo_data.sql"
docker exec shiguang-backend mkdir -p /app/upload/demo
docker cp deploy/demo-assets/. shiguang-backend:/app/upload/demo/
docker exec shiguang-backend chmod -R 755 /app/upload/demo
```

> 若从 Alpha v0.2 存量数据库平滑升级至 Beta v0.3（保留历史数据），可执行 `db/beta_migration.sql`。

---

## 二、本地开发启动指引

1. **初始化数据库**：启动本地 MySQL 8.0，执行 `db/init.sql`（默认库名 `shiguang`，默认账号密码 `root / root`，可通过环境变量 `MYSQL_HOST` / `MYSQL_PORT` / `MYSQL_DB` / `MYSQL_USER` / `MYSQL_PWD` 覆盖）。
2. **启动后端**（需 JDK 17 + Maven）：
   ```bash
   cd backend
   mvn test -B
   mvn spring-boot:run
   ```
   后端监听 `8080` 端口，本地上传图片默认保存至 `./upload`。
3. **启动前端**（需 Node.js 20+）：
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
   前端监听 `5173` 端口，Vite 已配置将 `/api`、`/api/ws` 与 `/files` 代理至 `http://localhost:8080`。

---

## 三、内置演示账号

| 手机号 | 密码 | 说明 |
| :--- | :--- | :--- |
| `13800000001` | `123456` | 演示账号 1（买家 / 卖家） |
| `13800000002` | `123456` | 演示账号 2（买家 / 卖家） |
| `13800000003` | `123456` | 演示账号 3（买家 / 卖家） |

---

## 四、项目文档导航
- **接口文档**：[Alpha 接口文档（docs/api.md）](docs/api.md) | [Beta 增量接口契约（docs/beta-api.md）](docs/beta-api.md)
- **数据库脚本**：[全量初始化（db/init.sql）](db/init.sql) | [Beta 平滑升级（db/beta_migration.sql）](db/beta_migration.sql) | [演示数据集重置（db/reset_demo_data.sql）](db/reset_demo_data.sql)
- **设计规范**：[数据库与安全设计（docs/er-and-security.md）](docs/er-and-security.md) | [前端结构与响应式规范（docs/frontend-spec.md）](docs/frontend-spec.md)
- **测试报告与用例**：[Alpha 测试报告](docs/test/alpha-test-report.md) | [Beta 测试与性能基线报告](docs/test/beta-test-report.md) | [Alpha 接口用例（46条）](docs/test/api-cases.md) | [Beta 增量用例（TC-47~66）](docs/test/beta-api-cases.md)
- **缺陷与调优记录**：[缺陷跟踪总表（docs/test/buglist.md）](docs/test/buglist.md) | [慢查询优化报告（docs/slow-query-report.md）](docs/slow-query-report.md)
- **演示与工程实践**：[演示流程指引（docs/test/demo-script.md）](docs/test/demo-script.md) | [工程实践总结（docs/se-methods-summary.md）](docs/se-methods-summary.md)

---

## 五、团队成员与冲刺博客

- **团队成员**：李科霖（组长 / 前端 A）、李卓轩（前端 B）、张佳鹏（后端 A）、杨昀博（后端 B）、陈意（测试 / 部署 / 文档）
- **Alpha 阶段博客**：
  - [第 6 周 Scrum Meeting](https://blog.csdn.net/2401_85209787/article/details/170199992)
  - [第 7 周 Scrum Meeting](https://blog.csdn.net/2401_85209787/article/details/170556232)
  - [Alpha 阶段第三篇博客（目录与测试报告）](https://blog.csdn.net/2401_85209787/article/details/170872535)
- **Beta 阶段博客**：
  - [第 10 周 Scrum Meeting](https://blog.csdn.net/2401_85209787/article/details/171610202)
  - [第 11 周 Scrum Meeting](https://blog.csdn.net/2401_85209787/article/details/171944737)