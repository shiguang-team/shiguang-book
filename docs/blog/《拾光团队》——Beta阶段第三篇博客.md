# 拾光小组（拾光团队）Beta冲刺阶段博客目录

> **团队名称**：拾光小组（`shiguang-team` / 拾光团队）  
> **项目名称**：拾光 · 校园二手书交易平台（`shiguang-book`）  
> **冲刺阶段**：Beta 阶段（第 10 周 `2026-11-23 ~ 2026-11-29`、第 11 周 `2026-11-30 ~ 2026-12-06`、第 12 周总结验收）  
> **交付版本**：Beta v0.3  
> **代码仓库**：[https://github.com/shiguang-team/shiguang-book](https://github.com/shiguang-team/shiguang-book)  

---

## 一、Scrum Meeting

    1. [第10周会议记录](https://blog.csdn.net/2401_85209787/article/details/171610202)
    2. [第11周会议记录](https://blog.csdn.net/2401_85209787/article/details/171944737)

### 1.1 博客及相关网站链接汇总

| 类别 | 名称 / 说明 | 链接地址 |
| :--- | :--- | :--- |
| 代码仓库 | GitHub 主仓库（`shiguang-book`） | https://github.com/shiguang-team/shiguang-book |
| 任务看板 | GitHub Issues（Beta `#33 ~ #42`） | https://github.com/shiguang-team/shiguang-book/issues |
| Beta 第 10 周博客 | Beta 阶段第一篇 Scrum Meeting | https://blog.csdn.net/2401_85209787/article/details/171610202 |
| Beta 第 11 周博客 | Beta 阶段第二篇 Scrum Meeting | https://blog.csdn.net/2401_85209787/article/details/171944737 |
| Beta 第 12 周博客 | 《拾光团队》——Beta阶段第三篇博客（本文） | 待 CSDN 发布后替换为本篇博客链接 |
| Alpha 第 6 周博客 | Alpha 冲刺第一篇（第 6 周 Scrum Meeting） | https://blog.csdn.net/2401_85209787/article/details/170199992 |
| Alpha 第 7 周博客 | Alpha 冲刺第二篇（第 7 周 Scrum Meeting） | https://blog.csdn.net/2401_85209787/article/details/170556232 |
| Alpha 第 8 周博客 | Alpha 阶段目录与 Alpha 测试报告 | https://blog.csdn.net/2401_85209787/article/details/170872535 |
| Beta 接口契约 | `docs/beta-api.md`（Beta v0.3 增量契约） | https://github.com/shiguang-team/shiguang-book/blob/main/docs/beta-api.md |
| Beta 测试报告 | `docs/test/beta-test-report.md`（性能与回归报告） | https://github.com/shiguang-team/shiguang-book/blob/main/docs/test/beta-test-report.md |
| Beta 测试用例 | `docs/test/beta-api-cases.md`（`TC-47 ~ TC-66`） | https://github.com/shiguang-team/shiguang-book/blob/main/docs/test/beta-api-cases.md |

### 1.2 组内各成员所做的工作（Beta 阶段 10 个 Issue / 84 故事点 100% 完成）

| 成员 | 角色 | 第 10 周完成工作（50 点） | 第 11 周完成工作（34 点） | 合计点数 | 核心交付物（代码 / 文档） |
| :--- | :--- | :--- | :--- | :---: | :--- |
| **李科霖** | 组长 / 前端 A | `#33` WebSocket 实时站内信推送与多标签页登录态同步（10 点） | `#38` 个人中心消息会话聚合与快捷回复交互 + 团队例会/燃尽跟踪与博客汇总（6 点） | **16 点** | `WebSocketConfig.java`、`MessageWebSocketHandler.java`、`MessageReplyDTO.java`、`NavBar.vue`、`Profile.vue`、`deploy/nginx.conf` |
| **李卓轩** | 前端 B | `#34` 书籍多图上传（最多 5 张）与详情页轮播展示 + 列表骨架屏优化（12 点） | `#39` 全站暗黑模式主题切换与公共书籍卡片组件 `BookCard.vue` 抽离（8 点） | **20 点** | `App.vue`、`main.js`、`BookCard.vue`、`Publish.vue`、`BookDetail.vue`、`Home.vue`、`Favorites.vue` |
| **张佳鹏** | 后端 A | `#35` 书籍 ISBN 字段支持、校验与高校教材识别回填 + Beta 接口契约冻结（10 点） | `#40` Token 黑名单并发压测与轻量级系统健康检查监控端点（6 点） | **16 点** | `IsbnService.java`、`IsbnController.java`、`HealthController.java`、`docs/beta-api.md`、`TokenBlacklistConcurrencyTest.java`、`HealthControllerTest.java` |
| **杨昀博** | 后端 B | `#36` 校园求购专区（发布、状态管理、软删除）与首页卖家院系 `dept` 筛选（10 点） | `#41` 下架恢复并发边界补测与求购-在售书籍智能匹配推荐（6 点） | **16 点** | `WantBook.java`、`WantBookService.java`、`WantBookController.java`、`WantSquare.vue`、`BookService.java`、`WantBookServiceTest.java`、`BookBetaServiceTest.java` |
| **陈意** | 测试 / 部署 / 文档 | `#37` Beta v0.3 数据库平滑迁移脚本、双端 CI 门禁与 60 条接口用例扩充（8 点） | `#42` Beta 全量回归测试（66 条用例）、并发基线汇总与测试报告编写（8 点） | **16 点** | `db/beta_migration.sql`、`db/reset_demo_data.sql`、`docs/test/beta-api-cases.md`、`docs/test/beta-test-report.md` |

- **李科霖（组长 / 前端 A）**：负责 `#33` 与 `#38`。引入 `spring-boot-starter-websocket` 构建 `/api/ws/messages` 端点与黑名单/Token 握手鉴权，改造 `NavBar.vue` 实现 WS 实时角标推送、断线重连、30 秒轮询兜底及多标签页 `storage` 登出同步；第 11 周补充 `GET /api/messages/conversations` 与 `POST /api/messages/reply`，将 `Profile.vue` 升级为按「书籍 + 买家」聚合的会话气泡并支持书主快捷回复；同步负责每周 Scrum 协调、燃尽图跟踪与冲刺博客编撰。
- **李卓轩（前端 B）**：负责 `#34` 与 `#39`。扩展 `Publish.vue` 支持最多 5 张实拍图上传与封面标记，`BookDetail.vue` 升级为 `el-carousel` 多图轮播，`Home.vue` 加入骨架屏过渡；第 11 周引入 Element Plus 暗黑变量 `dark/css-vars.css` 并在 `App.vue` 建立 `--sg-*` CSS 主题变量体系与 `localStorage.theme` 持久化，抽离公共 `BookCard.vue` 组件消除重复代码并完成全站深浅双主题适配。
- **张佳鹏（后端 A）**：负责 `#35` 与 `#40`。实现 `IsbnService` 的 ISBN-10 / ISBN-13 校验位算法与本地高校常用教材元数据识别回填，冻结 `docs/beta-api.md`；第 11 周为适配 2C2G 内存约束放弃重型 Actuator，新增 `HealthController`（`GET /api/health`）实时探活 MySQL 并监控 JVM 堆内存与黑名单规模，同时编写 16 线程 Token 黑名单并发压测用例。
- **杨昀博（后端 B）**：负责 `#36` 与 `#41`。建表 `book_want` 并打通求购专区全链路接口与 `WantSquare.vue`，扩展 `BookService` 按卖家院系 `dept` 动态筛选；第 11 周在 `WantBookService#matchBooks` 实现书名括号/版本号归一化清洗、同分类加权、预算过滤与成色排序的 Top 5 智能匹配，并在 `BookBetaServiceTest` 补齐重复下架清空原因与 8 线程并发上下架单元测试。
- **陈意（测试 / 部署 / 文档）**：负责 `#37` 与 `#42`。编写不破坏 Alpha 存量数据的 `db/beta_migration.sql` 平滑升级脚本与演示数据重置脚本 `db/reset_demo_data.sql`；扩充接口测试用例至 66 条（`TC-01 ~ TC-66`）并完成 100% 回归，汇总 13 个测试类 64 条单测与 4 端兼容性/2C2G 水位数据，输出 `docs/test/beta-test-report.md`。

### 1.3 仓库近期签入记录（Git 追溯）

| Commit Hash | 提交日期 | 提交信息 |
| :--- | :--- | :--- |
| 1291a59 | 2026-12-06 | feat(monitor): 新增系统健康检查端点与 Token 黑名单并发压测(#40) |
| 6d190a7 | 2026-12-06 | test(beta): 完成66条接口全量回归并归档 Beta 测试与性能基线报告(#42) |
| 78ef4f4 | 2026-12-06 | feat(want): 实现求购-在售书籍智能匹配推荐及并发边界补测(#41) |
| 6e1c4c6 | 2026-12-06 | feat(theme): 支持全站暗黑模式切换并抽离公共 BookCard 组件(#39) |
| 4290324 | 2026-12-06 | feat(message): 实现个人中心消息会话聚合与卖家快捷回复(#38) |
| ef952a9 | 2026-12-02 | fix: support clearing book fields, fix profile pagination & 401 handling, load depts dynamically |
| 334581b | 2026-12-02 | fix(docker): configure Asia/Shanghai timezone for backend and update README |
| 9989131 | 2026-11-29 | chore(beta): 新增 Beta 数据库迁移脚本、双端 CI 门禁与 60 条接口用例 (#37) |
| bad327e | 2026-11-29 | feat(want): 实现校园求购专区前后端全链路及单元测试 (#36) |
| 257adc2 | 2026-11-29 | feat(ui): 支持多图上传与详情轮播、首页骨架屏加载与院系筛选 (#34) |
| c344339 | 2026-11-29 | feat(isbn): 支持 ISBN 校验识别回填、多图与院系字段扩展及 Beta 接口契约 (#35) |
| 47a0358 | 2026-11-29 | feat(ws): 实现 WebSocket 实时站内信推送与多标签页登录态同步 (#33) |

---

## 二、测试报告

- [alpha阶段测试报告](https://blog.csdn.net/2401_85209787/article/details/170872535)（CSDN Alpha 阶段第三篇博客，14 个 Alpha Bug 回归均保持闭环无复发）
- [Alpha 阶段测试报告（GitHub 源码文档）](https://github.com/shiguang-team/shiguang-book/blob/main/docs/test/alpha-test-report.md)
- [Beta 阶段测试与性能基线报告（GitHub 源码文档）](https://github.com/shiguang-team/shiguang-book/blob/main/docs/test/beta-test-report.md)
- [Beta v0.3 接口增量测试用例集（66 条全过）](https://github.com/shiguang-team/shiguang-book/blob/main/docs/test/beta-api-cases.md)

### 2.1 Version 0.3 (Beta) Bug List

Beta 冲刺期间累计暴露并闭环 4 项核心缺陷与 2 项持久化/并发边界加固（Alpha 阶段 `BUG-01 ~ BUG-14` 全量回归均未复发）：

| Bug 编号 | 现象描述 | 发现阶段 | 严重度 | 根本原因与最终修复方案 | 状态 |
| :--- | :--- | :---: | :---: | :--- | :---: |
| **BETA-01** | 卖家在个人中心快捷回复买家时，被原 `MessageService.create()` 拦截报错 `400 不能给自己的书留言` | 第 11 周 | **高** | 保留买家普通留言防自刷规则不变，新增 `MessageReplyDTO` 与 `POST /api/messages/reply`，校验仅书主可向非本人买家发起回复并触发 WS 实时推送 | 已修复 |
| **BETA-02** | 切换暗黑模式后，`App.vue`、`NavBar.vue`、`Profile.vue` 与卡片存在 `#f6f7f9`/`#fff`/`#303133` 硬编码，导致部分文字对比度失真 | 第 11 周 | **中** | 在 `App.vue` 统一定义 `--sg-*` CSS 变量与 `html.dark` 覆写规则，引入 Element Plus 暗黑变量，并抽离 `BookCard.vue` 公共卡片统一适配 | 已修复 |
| **BETA-03** | 带括号版本说明的求购书名（如 `深入理解计算机系统（CSAPP）`）直接用 SQL `LIKE` 匹配在售书籍命中率偏低 | 第 11 周 | **中** | 在 `WantBookService#matchBooks` 中增加 `normalizeTitle` 正则清洗括号/版本号/空格，按书名重合度 + 同分类加权（+20）+ 成色次序打分取 Top 5 | 已修复 |
| **BETA-04** | `MessageService#fillMeta` 新增 `bookMapper.selectBatchIds` 后，未 stub `bookMapper` 的历史单元测试存在空集合兼容风险 | 第 11 周 | **中** | 在 `fillMeta` 中对 `bookIds`、`userIds` 及 `selectBatchIds` 返回值增加严格判空保护，确保新旧测试 100% 兼容 | 已修复 |
| **BETA-05** | 编辑书籍清空作者、ISBN、图片或恢复上架清空下架原因时，MyBatis-Plus 默认策略忽略 `null` 字段导致旧值残留 | 第 10~11 周 | **中** | 在 `Book.java` 对 `description`、`cover`、`images`、`isbn`、`author`、`offShelfReason` 显式标注 `@TableField(updateStrategy = FieldStrategy.ALWAYS)`，并由 `BookBetaServiceTest` 验证通过 | 已修复 |
| **BETA-06** | 多标签页/并发状态下退出登录与 WebSocket 推送若缺乏同步控制，可能出现角标状态滞后或并发推送异常 | 第 10 周 | **低** | `NavBar.vue` 监听 `storage` 与 `auth-changed` 事件联动清态并关闭 WS；`MessageWebSocketHandler` 使用 `ConcurrentHashMap` + `synchronized (session)` 保障线程安全 | 已修复 |

### 2.2 Beta 阶段典型用户场景测试（Scenario Testing）

#### 场景测试 1：大三求购者“李同学”——求购发布、智能匹配与多图鉴赏
1. **典型用户**：软件学院大三学生“李同学”（买家测试账号 `13800000002`）。
2. **用户的需求/迫切需要解决的问题**：
   - a）下学期专业课急需《深入理解计算机系统（CSAPP）》，在首页翻页检索未立即看到满意成色，希望发一条带心理预算（`<= 45 元`）的求购帖；
   - b）希望系统能自动匹配预算内现有在售教材，并通过多张实拍图确认书籍内部批注成色后再决定询价。
3. **场景描述**：
   - a）李同学进入首页点击顶部导航栏「求购专区」，未登录状态直接点击「发布求购」时由前端引导跳转 `/login`（携带 `redirect=/wants`），使用 `13800000002 / 123456` 登录后自动回跳；
   - b）点击「发布求购」，填写书名 `深入理解计算机系统（CSAPP）`、分类 `教材`、最高预算 `45.00`、院系 `软件学院` 后提交（`POST /api/wants`）；
   - c）在求购卡片点击「匹配在售」，弹窗调用 `GET /api/wants/{id}/matches` 返回按书名归一化重合度与同分类加权排序的 Top 5 在售教材；
   - d）点击匹配的书籍进入详情页 `/book/1`，通过 `el-carousel` 左右切换查看多张实拍图，确认批注较少后在底部发送自提询价留言（`POST /api/messages`），状态流转与回显完全正常（通过）。

#### 场景测试 2：大四毕业生“张学长”——ISBN 智能回填上架、WS 实时提醒与会话快捷回复
1. **典型用户**：计算机学院大四毕业生“张学长”（卖家测试账号 `13800000001`）。
2. **用户的需求/迫切需要解决的问题**：
   - a）毕业季需要出清多本教材，逐项手打书名和作者效率低，希望通过输入书背 ISBN 自动补全信息；
   - b）希望买家一发留言顶部导航就能实时亮起角标，且能在个人中心直接按会话回复买家，不用再点回每一本书的详情页。
3. **场景描述**：
   - a）张学长登录 `13800000001` 后点击「发布书籍」，在 ISBN 栏输入带连字符的 `978-7-111-54493-7`，点击「智能识别」（`GET /api/isbn/978-7-111-54493-7`），页面自动回填书名、作者与分类；
   - b）上传 3 张实拍图（首张自动标记「封面」），填写成色与价格发布后成功入库；
   - c）当买家发送询价留言时，后端 `MessageWebSocketHandler` 通过 `/api/ws/messages` 毫秒级推送 `UNREAD_COUNT`，张学长顶部导航用户名旁角标实时更新并弹出消息预览；
   - d）进入「个人中心 -> 消息会话与回复」，页面自动调 `PUT /api/messages/read-all` 清零未读数，按「书籍 + 买家」聚合展示历史气泡；张学长输入“周六下午图书馆一楼面交”并点击「快捷回复」（`POST /api/messages/reply`），买家端随即收到实时未读提醒；退出登录或跨标签页登出时，原 Token 写入服务端黑名单且其它标签页同步跳转（通过）。

#### 场景测试 3：夜间浏览与运维压测用户“陈同学”——暗黑模式、院系筛选与 2C2G 健康探活
1. **典型用户**：信息工程学院“陈同学”及系统运维测试人员（账号 `13800000003`）。
2. **用户的需求/迫切需要解决的问题**：
   - a）宿舍夜间熄灯后浏览手机网页版白底刺眼，需要全局深色模式且刷新页面不重置；
   - b）希望在首页按“计算机学院 / 软件学院”精确筛选同院系卖家书籍，同时运维端需能免重型组件快速确认容器数据库与 JVM 内存水位。
3. **场景描述**：
   - a）陈同学在顶部导航栏点击「深色模式」，全站平滑切换至 `html.dark` 主题并写入 `localStorage.theme`，刷新页面后分别浏览首页卡片、`BookDetail.vue`、`Favorites.vue` 与 `WantSquare.vue`，公共 `BookCard.vue` 与状态蒙层对比度清晰无错位；
   - b）在首页通过「全部院系」下拉框选择 `软件学院`（数据源自 `GET /api/books/depts`），精准过滤出同院系卖家在售教材；
   - c）运维端直接请求 `GET /api/health`，返回 `status="UP"`、`database="UP"`、黑名单计数及 JVM 堆占用（实测 135~190 MB / 上限 512 MB）；使用浏览器手机模拟器（`375x667` iPhone SE 与 `414x896` Android）实测双列网格、`small` 分页条及 `min(92vw, 520px)` 弹窗均无横向溢屏（通过）。

### 2.3 单元测试、接口回归与性能基线汇总

1. **后端 JUnit 5 + Mockito 单元测试（13 个测试类共 64 条，100% 通过）**：
   - 覆盖鉴权拦截（`JwtInterceptorTest`、`JwtUtilTest`、`AuthServiceTest`）、书籍核心与 Beta 并发边界（`BookServiceTest`、`BookBetaServiceTest`）、ISBN 算法（`IsbnServiceTest`）、收藏防重降级（`FavoriteServiceTest`）、留言与快捷回复（`MessageServiceTest`）、WebSocket 握手推送（`MessageWebSocketHandlerTest`）、求购与智能匹配（`WantBookServiceTest`）、健康检查（`HealthControllerTest`）及 Token 黑名单线程安全（`TokenBlacklistServiceTest`、`TokenBlacklistConcurrencyTest` 16 线程 × 200 次共 3,200 次并发操作 < 150 ms 零异常）。
2. **接口全量回归（66 条用例，100% 通过）**：
   - Alpha 回归集 `TC-01 ~ TC-46`（46 条）与 Beta 增量集 `TC-47 ~ TC-66`（20 条）全部通过，GitHub Actions 双端 CI（Maven 单测 + Vite Build）全绿。
3. **2C2G 容器性能与多端兼容性基线**：
   - **SQL 查询性能**：延续 `idx_del_status_cat_created (deleted, status, category, created_at DESC)` 最左前缀联合索引，5,000 条模拟教材多条件分页消除 `Using filesort`，平均耗时保持 **4 ms**（优化前 68 ms，提速 17 倍）。
   - **容器资源水位**：Docker Compose 三容器（MySQL 8.0 `128M` 缓冲池 + Spring Boot `-Xmx512m` + Nginx 1.25）下，JVM 堆占用维持在 **135 ~ 190 MB**，2C2G 整机内存稳态控制在 **62%** 左右。
   - **多端兼容矩阵**：Windows Chrome (`1920x1080`)、macOS Safari (`1440x900`)、iOS Safari iPhone SE (`375x667`)、Android 微信内置浏览器 (`414x896`) 在浅色/深色双主题下均实测通过。

### 2.4 BETA 版本的出口条件（Exit Criteria 动态演进）

结合《构建之法》“木桶短板效应”与实际冲刺中遇到的硬件和进度约束，我们的 Beta 出口条件随 Deadline 逼近经历了三次动态收敛：

1. **初期设想（Beta 启动期）**：功能与体验全面拉满——不仅要实现 WebSocket 实时推送、多图轮播、求购专区和暗黑模式，还计划对接外部实时图书爬虫抓封面、引入 Spring Boot Actuator + Redis 监控与实时推送。
2. **第一次调整（第 10 周中期，应对 2C2G 内存与外部依赖不稳定风险）**：实测外部免费 ISBN/图书 API 频繁超时限流，且 2C2G 学生机内存紧俏。团队果断调整策略，将出口条件收束为**“核心增量链路稳定、容器内不依赖高耗内存中间件且零外部超时单点”**——改用 `IsbnService` 标准校验位算法 + 高校高频教材本地库替代外网接口，WebSocket 配合 30 秒轮询降级兜底，保留轻量级内存 Token 黑名单。
3. **第二次调整（第 11 周功能冻结前，发现交互与样式冲突）**：进入整合联调后，集中暴露出 `BETA-01`（书主无法快捷回复留言）、`BETA-02`（深色模式硬编码白底对比度失真）及 `BETA-05`（空字段更新忽略）等问题。随即将出口条件明确为**“消灭所有阻塞性流程缺陷与线程安全隐患，确保已有功能 0 回归退化”**，于周五 22:00 严格执行 Feature Freeze。
4. **最终 BETA 版本出口条件（已 100% 达成）**：
   - Beta 规划 10 个 Issue（`#33 ~ #42`，共 84 故事点）全部关闭交付；
   - 后端 13 类 **64 条 JUnit 5 单元测试**（含多线程并发压测）与 **66 条接口全量回归用例** 100% 通过，CI 流水线全绿；
   - Alpha 14 项与 Beta 6 项已知缺陷全部闭环，无遗留高/中危 Bug；
   - 2C2G 环境内存稳态 ≤ 65%，浅/深双主题 4 端排版无溢屏；
   - 具备 `db/beta_migration.sql` 平滑升级与 `deploy/reset-demo.sh` 一键演示重置能力。

---

## 三、习得的软工原理/方法/技能？

1. **契约先行与增量式平滑演进（Contract-First & Schema Migration）**  
   Beta 启动时由后端率先冻结 `docs/beta-api.md`（仅在 Alpha `docs/api.md` 基础上增量扩展），第 11 周新增 `#38` 会话回复与 `#41` 智能匹配前亦先对齐 DTO 契约，前后端并行开发几乎无等待浪费。同时用 `db/beta_migration.sql`（`ALTER TABLE` + `CREATE TABLE IF NOT EXISTS`）替代“删库重建”，真正体会到线上迭代中数据向后兼容的重要性。

2. **测试金字塔向“并发安全与边界防御”升级**  
   Alpha 阶段我们关注“正常路径和单线程越权能拦住”；到了 Beta 阶段，团队开始把单元测试写进真实并发与框架暗坑里：用 `TokenBlacklistConcurrencyTest`（16 线程 3,200 次操作）验证高并发读写与清理不触发 `ConcurrentModificationException`，用 `BookBetaServiceTest` 验证 8 线程并发上下架及 MyBatis-Plus `FieldStrategy.ALWAYS` 清空可选字段的边界，彻底告别“本地手点一遍就算测完”。

3. **在痛点出现时果断执行 DRY 抽象重构**  
   第 10 周为了赶进度，`Home.vue` 与 `Favorites.vue` 复制了两套相似的书籍卡片模板；第 11 周实现全站暗黑模式（`#39`）时立刻体会到“改一处配色要同时改多处文件”的维护成本，于是果断抽离 `BookCard.vue` 公共组件并建立 `--sg-*` CSS 变量体系。我们深刻理解了“先让核心链路跑通，在重复修改成本显现时及时重构抽象”的务实工程节奏。

4. **资源受限下的架构权衡与优雅降级（Graceful Degradation）**  
   面对 2 核 2G 服务器限制，没有盲目堆砌重型技术栈，而是以业务可靠性为中心做权衡：用 40 行的 `HealthController` 替代 Spring Boot Actuator 节省百兆内存；WebSocket 断开时自动退避重连并由 30 秒轮询无缝兜底；求购匹配优先使用数据库预算过滤 + 书名归一化本地评分而非引入重型搜索引擎。学会了**“适合当前规模和资源约束的简单方案，往往比炫技式架构更工程化”**。

5. **动态出口条件管理与功能冻结（Feature Freeze）纪律**  
   面对第 10~11 周课业与开发并行的压力，团队坚持周五 22:00 冻结新需求，把周末留给全量回归、并发测试与 Bug 清零（`BETA-01 ~ BETA-06`），并依木桶短板效应动态收缩非核心外部依赖，最终保质保量按时交付 Beta v0.3。

6. **全链路可追溯性与自动化 CI 门禁**  
   严格执行“无 Issue 不编码”，10 个 Issue 与故事点通过燃尽图持续校准；Commit 信息规范关联 Issue 编号；`backend/Dockerfile` 镜像打包与 GitHub Actions 流水线强制执行 `mvn test -B` 与 `npm run build`，用自动化工具守住了团队协作的底线质量。