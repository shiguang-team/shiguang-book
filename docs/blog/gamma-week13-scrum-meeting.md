# 拾光小组 Gamma 冲刺 · 第十三周 Scrum Meeting

> **项目仓库**：[https://github.com/shiguang-team/shiguang-book](https://github.com/shiguang-team/shiguang-book)  
> **任务看板**：[https://github.com/shiguang-team/shiguang-book/issues](https://github.com/shiguang-team/shiguang-book/issues)  
> **本篇撰写**：李科霖（组长，记录 + 汇总）

---

## 拾光小组项目博客目录

- **Alpha 阶段系列博客**：
  - Alpha 系列记录 1：[https://blog.csdn.net/2401_85209787/article/details/170199992](https://blog.csdn.net/2401_85209787/article/details/170199992)
  - Alpha 系列记录 2（第 7 周 Scrum Meeting）：[https://blog.csdn.net/2401_85209787/article/details/170556232](https://blog.csdn.net/2401_85209787/article/details/170556232)
  - Alpha 系列记录 3：[https://blog.csdn.net/2401_85209787/article/details/170872535](https://blog.csdn.net/2401_85209787/article/details/170872535)
- **Beta 阶段系列博客**：
  - Beta 系列记录 1：[https://blog.csdn.net/2401_85209787/article/details/171610202](https://blog.csdn.net/2401_85209787/article/details/171610202)
  - Beta 系列记录 2（第 11 周 Scrum Meeting）：[https://blog.csdn.net/2401_85209787/article/details/171944737](https://blog.csdn.net/2401_85209787/article/details/171944737)
  - Beta 系列记录 3：[https://blog.csdn.net/2401_85209787/article/details/172377504](https://blog.csdn.net/2401_85209787/article/details/172377504)
- **Gamma 阶段系列博客**：
  - 第十三周 Scrum Meeting（本文）
  - 第十四周 Scrum Meeting（下周发布）

---

## 一、项目基本信息

| 项目信息 | 内容 |
| :--- | :--- |
| 团队名称 | 拾光小组（`shiguang-team`） |
| 项目名称 | 拾光 · 校园二手书交易平台（`shiguang-book`） |
| 当前阶段 | Gamma 阶段第一周（第 13 周：`2026-12-14 ~ 2026-12-20`） |
| 冲刺目标 | 从“功能齐备”迈向“可交付级加固”：修复源码审计出的真实安全/对比度/异常缺陷，补齐会话级未读、收藏热度与求购编辑闭环 |
| 两周总估点 | Gamma 冲刺合计 **80 故事点**（第 13 周完成 **42 点**，第 14 周计划 **38 点**） |
| 自动化验证 | Docker 后端 mvn -B clean package 实测通过（18 个测试类共 85 条单测，失败 0，错误 0，跳过 0）；Docker 前端 Vite 生产构建实测通过；接口回归文档共 78 条（TC-01 ~ TC-78） |

> **说明**：性能指标（5,000 条模拟数据检索均值 `4 ms`、2C2G 容器稳态内存约 `62%`）沿用 Beta v0.3 实测基线，待 Gamma 容器重部署后在第 14 周复测归档。

---

## 二、本周例会纪要与现场照片

### 1. 第 13 周 Scrum 节奏记录

- **周一 `2026-12-14 19:00` · 冲刺启动与审计对齐会**：基于 Beta v0.3 源码走查锁定 5 个真实加固 Issue（`#43 ~ #47`，共 42 点），冻结 `docs/gamma-api.md` 增量契约与 CSS 变量规范。
- **周三 `2026-12-16 15:30` · 站立联调同步会**：同步图片魔数校验、`MaxUploadSizeExceededException` 全局拦截、`bookStatus` 状态回填与暗黑模式对比度排查进展。
- **周五 `2026-12-18 22:00` · 功能冻结（Feature Freeze）**：停止新增特性开发，全部 5 个 Issue 收口至联调回归与单测补全。
- **周日 `2026-12-20 16:00` · 阶段评审会**：核对 5 条提交记录、18 类 85 条单测与 78 条接口用例文档，确认第 14 周收尾排期（`#48 ~ #52`，38 点）。

### 2. 例会现场照片

> **【待插入真实照片】**：请在此处上传并替换 Gamma 第 13 周 Scrum 例会现场照片 / 腾讯会议截图（建议标注拍摄时间 `2026-12-20`、拍摄者与 5 位参会成员）。

---

## 三、燃尽图与每日进度追踪

![拾光小组 Gamma 阶段两周燃尽图（第 13 周进度）](./assets/gamma-w13-burndown.png)

- **总计划量**：80 故事点（第 13 周 `#43 ~ #47` 共 42 点 + 第 14 周 `#48 ~ #52` 共 38 点）。
- **第 13 周完成情况**：燃尽 **42 点**，剩余 **38 点**（较 14 天理想线节点 `40 点` 领先 **2 点**）。
- **第 13 周每日剩余走势**：
  - `Day 0 (12/13)`：`80`（Gamma 启动基线）
  - `Day 1 (12/14)`：`76`（-4，缺陷走查、契约冻结与暗黑变量清单梳理）
  - `Day 2 (12/15)`：`70`（-6，#45 图片魔数校验与全局 400 拦截落地）
  - `Day 3 (12/16)`：`62`（-8，#43 会话状态回填与 #44 详情页深色模式修复）
  - `Day 4 (12/17)`：`54`（-8，#46 收藏热度聚合、求购编辑与动态院系接口）
  - `Day 5 (12/18)`：`46`（-8，功能冻结，完成前后端联调与 21 条新增单测编写）
  - `Day 6 (12/19)`：`42`（-4，#47 Nginx 安全压缩加固、容器健康探针与文档勘误）
  - `Day 7 (12/20)`：`38`（-4，78 条接口用例与第 13 周基线报告归档）

---

## 四、团队五人工作明细（含 Issue 链接、计划与困难）

| 成员 / 角色 | 之前已完成的工作（Beta 阶段） | 本周已完成的工作（第 13 周 · 42 点） | 计划完成的工作（第 14 周 · 38 点） | 工作中遇到的困难与解法 |
| :--- | :--- | :--- | :--- | :--- |
| **李科霖**<br>组长 / 前端 A | 完成 `#33` WebSocket 实时站内信与多标签同步（10 点）、`#38` 个人中心消息会话聚合与快捷回复（6 点）。 | **[`#43` 会话级未读精细化管理、已下架禁回联动与双向追问（8 点）](https://github.com/shiguang-team/shiguang-book/issues/43)**：`Message` 回填 `bookStatus`，新增 `PUT /api/messages/conversations/read` 按会话标记已读并联动 WS；`Profile.vue` 支持按未读/关键词筛选、已下架禁回提示与买家追问；`Login/Register` 补发 `auth-changed`。 | **#48 站内会话交易意向确认卡与消息清理交互（8 点）**：支持快捷发送面交时间地点模板并统筹终版演示包。 | **困难**：若在 `fillMeta` 对缺失书一律置 `-1`，需兼容历史未 stub `bookMapper` 的单测；且买家不能走 `/reply`。<br>**解法**：在 `create/reply` 直接回填 `book` 状态，买家追问复用既有 `POST /api/messages`。 |
| **李卓轩**<br>前端 B | 完成 `#34` 多图上传、轮播与骨架屏（12 点）、`#39` 全站暗黑模式与公共 `BookCard` 抽离（8 点）。 | **[`#44` 详情页与发布页深色模式闭环修复、图片灯箱预览与交互防抖（8 点）](https://github.com/shiguang-team/shiguang-book/issues/44)**：清理 `BookDetail.vue`/`Publish.vue`/`Home.vue` 全部硬编码浅色值；详情页接入 `el-image` 大图灯箱、留言防双击锁、自留提示、`route.params.id` 监听与 ISBN 复制；`NavBar` 补 `JSON.parse` 容错与路由激活态；路由联动 `document.title`。 | **#49 个人中心移动端卡片适配与无障碍对比度巡检（8 点）**：优化 375px 表格溢出并完成双主题四端终版走查。 | **困难**：深色模式下 `BookDetail` 中 `#303133`/`#606266` 对比度失真；切换相邻书籍路由时组件复用不刷新。<br>**解法**：全量迁移至 `--sg-*` 变量；增加 `watch(() => route.params.id, load)` 并补骨架屏与错误回退。 |
| **张佳鹏**<br>后端 A | 完成 `#35` ISBN 校验识别与 Beta 接口契约（10 点）、`#40` Token 黑名单并发压测与健康端点（6 点）。 | **[`#45` 上传魔数安全校验、超限上传 400 拦截与个人资料修改接口（10 点）](https://github.com/shiguang-team/shiguang-book/issues/45)**：新增 `ImageMagicValidator` 校验 JPEG/PNG/WEBP 文件头魔数；补齐 `GlobalExceptionHandler` 对 `MaxUploadSizeExceededException`/缺参/类型错误/非法 JSON 的 400 转换；修复 `AuthService.checkLock` 成功登录后重置失败窗口；新增 `PUT /api/user/me` 与 `/api/health` 元数据；新增 3 个测试类共 12 条单测。 | **#50 生产 JWT 密钥强校验与基础接口限流中间件（8 点）**：增加弱密钥启动告警与高频登录/上传防护。 | **困难**：Spring Boot `max-file-size: 2MB` 会在进入 Controller 前抛出异常落入 500 兜底。<br>**解法**：显式捕获 `MaxUploadSizeExceededException` 返回业务码 `400`；抽出无 IO 耦合的 `ImageMagicValidator`。 |
| **杨昀博**<br>后端 B | 完成 `#36` 校园求购专区全链路与院系筛选（10 点）、`#41` 下架恢复并发边界与求购智能匹配（6 点）。 | **[`#46` 书籍收藏热度聚合、价格区间校验、求购编辑与动态院系接口（8 点）](https://github.com/shiguang-team/shiguang-book/issues/46)**：`Book` 新增 `favoriteCount` 并批量统计防 N+1；`BookService.page` 拦截 `minPrice > maxPrice`（400）；`WantBookService` 新增 `update()`、`listDepts()` 与英文缩写（如 `CSAPP`）匹配增强；`WantSquare.vue` 支持动态院系与编辑弹窗；新增 `BookAndWantGammaTest`（5 条）。 | **#51 求购智能匹配提醒与校园交易统计概览接口（6 点）**：输出在售书量、求购量与院系活跃度聚合接口。 | **困难**：给 `BookService` 加构造参数会破坏既有单测；`normalizeTitle` 删除括号会漏掉 `CSAPP`。<br>**解法**：使用 `@Autowired(required = false)` 可选注入 `FavoriteMapper`；提取 ≥3 位纯字母缩写参与加权。 |
| **陈意**<br>测试 / 部署 / 文档 | 完成 `#37` 平滑升级 SQL、双端 CI 与 60 条用例（8 点）、`#42` 66 条回归与性能基线报告（8 点）。 | **[`#47` Nginx 安全压缩加固、容器健康探针、文档勘误与 78 条用例报告（8 点）](https://github.com/shiguang-team/shiguang-book/issues/47)**：`nginx.conf` 开启 Gzip 与安全响应头；`docker-compose.yml` 为 `backend` 增加 `/api/health` 探针并让 `frontend` 等待 `service_healthy`；版本统一升级 `0.4.0`；勘误 `er-and-security.md`（5 表 → 6 表）；输出 `gamma-api.md`、`gamma-api-cases.md`（78 条）与 `gamma-test-report.md`。 | **#52 Gamma 终版端到端回归、容器重部署复测与结项验收包（8 点）**：实机验证健康探针与 2C2G 水位并整理答辩脚本。 | **困难**：既要保持容器探针轻量兼容 `eclipse-temurin:17-jre`，又要如实记录文档与代码的差异。<br>**解法**：复用免鉴权 `/api/health` 搭配 `curl -fsS`；在 `gamma-test-report.md` 闭环记录 `GAMMA-01 ~ GAMMA-04`。 |

---

## 五、本周团队复盘：困难难点与高兴的地方

### 困难和难点
1. **隐性异常路径逃逸**：上传超限异常发生在框架 Multipart 解析阶段、早于 Controller，需通过全局异常处理器和专项单测兜底。
2. **暗黑模式遗漏治理**：公共卡片抽离后，未迁移变量的独立详情页和发布页依然会出现黑字黑底对比度故障，需全站变量巡检。
3. **老契约与新功能的兼容平衡**：`BookService` 新依赖注入与 `MessageService` 书主/买家规则隔离都必须守住历史接口契约与既有 64 条单测全绿底线。

### 关于高兴的地方
1. **源码走查直接挖出高价值真问题**：本周 5 个 Issue 全部源自真实代码缺陷（假图片绕过、超限上传 500、暗黑文字不可读、登录锁定不重置、文档漏表）。
2. **安全网持续加厚**：后端测试类从 13 类扩充到 18 类（**85 条单元测试**），接口回归用例扩充到 **78 条**，前后端版本统一对齐 `v0.4.0`。
3. **燃尽曲线稳健**：第 13 周完成 42/80 点（剩余 38 点），较 14 天理想线领先 2 点，为第 14 周答辩与复测留足缓冲空间。

---

## 六、每人的代码 / 文档签入记录（100% 关联 Issue）

> 提交身份统一为 `LKL <LKL060214@gmail.com>`。

| 组员 | Commit SHA | 签入说明 | 主要变更文件 | 对应 Issue 内容与链接 |
| :--- | :--- | :--- | :--- | :--- |
| 李科霖 | ``d1003e0`` | `feat(message): 支持会话级未读精细化管理、已下架禁回联动与双向追问 (#43)` | `Message.java`, `MessageService.java`, `MessageController.java`, `MessageGammaServiceTest.java`, `Profile.vue`, `Login.vue`, `Register.vue` | [`#43` 会话级未读精细化管理、已下架禁回联动与双向追问](https://github.com/shiguang-team/shiguang-book/issues/43) |
| 李卓轩 | ``8cac7a9`` | `fix(ui): 修复详情与发布页暗黑模式对比度、补齐图片灯箱与留言防抖 (#44)` | `BookDetail.vue`, `Publish.vue`, `Home.vue`, `NavBar.vue`, `router/index.js` | [`#44` 详情页与发布页深色模式闭环修复、图片灯箱预览与交互防抖](https://github.com/shiguang-team/shiguang-book/issues/44) |
| 张佳鹏 | ``5ab9d1e`` | `fix(security): 补齐图片魔数校验、超限上传400拦截与资料修改接口 (#45)` | `ImageMagicValidator.java`, `UploadController.java`, `GlobalExceptionHandler.java`, `ProfileUpdateDTO.java`, `AuthService.java`, `UserController.java`, `HealthController.java`, `ImageMagicValidatorTest.java`, `GlobalExceptionHandlerTest.java`, `AuthGammaServiceTest.java` | [`#45` 上传魔数安全校验、超限上传 400 拦截与个人资料修改接口](https://github.com/shiguang-team/shiguang-book/issues/45) |
| 杨昀博 | ``2ab3ac0`` | `feat(book-want): 新增收藏热度聚合、价格边界校验、求购编辑与动态院系 (#46)` | `Book.java`, `BookService.java`, `WantBookService.java`, `WantBookController.java`, `WantSquare.vue`, `BookAndWantGammaTest.java` | [`#46` 书籍收藏热度聚合、价格区间校验、求购编辑与动态院系接口](https://github.com/shiguang-team/shiguang-book/issues/46) |
| 陈意 | ``2a56052`` | `chore(gamma): 加固 Nginx 与容器探针、勘误文档并归档 78 条用例报告 (#47)` | `deploy/nginx.conf`, `docker-compose.yml`, `backend/pom.xml`, `frontend/package.json`, `docs/er-and-security.md`, `README.md`, `docs/gamma-api.md`, `docs/test/gamma-api-cases.md`, `docs/test/gamma-test-report.md` | [`#47` Nginx 安全压缩加固、容器健康探针、文档勘误与 78 条用例报告](https://github.com/shiguang-team/shiguang-book/issues/47) |
