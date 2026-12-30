# 拾光小组 Gamma 冲刺 Scrum Meeting（第 14 周：终版收口与结项验收）

> **项目名称**：拾光 · 校园二手书交易平台（`shiguang-book`）  
> **冲刺阶段**：Gamma 阶段第 2 周 / 结项周（`2026-12-21 ~ 2026-12-27`）  
> **团队成员**：李科霖（组长 / 前端 A）、李卓轩（前端 B）、张佳鹏（后端 A）、杨昀博（后端 B）、陈意（测试 / 部署 / 文档）

---

## 一、相关网站与系列博客链接

| 类别 | 名称 | 链接 |
| :--- | :--- | :--- |
| 代码仓库 | GitHub 仓库主页 (`shiguang-book`) | https://github.com/shiguang-team/shiguang-book |
| 任务看板 | GitHub Issues 看板 (`#1 ~ #47`) | https://github.com/shiguang-team/shiguang-book/issues |
| Alpha 博客 | Alpha 阶段第一篇（第 6 周 Scrum Meeting） | https://blog.csdn.net/2401_85209787/article/details/170199992 |
| Alpha 博客 | Alpha 阶段第二篇（第 7 周 Scrum Meeting） | https://blog.csdn.net/2401_85209787/article/details/170556232 |
| Alpha 博客 | Alpha 阶段第三篇（第 8 周总结与测试报告） | https://blog.csdn.net/2401_85209787/article/details/170872535 |
| Beta 博客 | Beta 阶段第一篇（第 10 周 Scrum Meeting） | https://blog.csdn.net/2401_85209787/article/details/171610202 |
| Beta 博客 | Beta 阶段第二篇（第 11 周 Scrum Meeting） | https://blog.csdn.net/2401_85209787/article/details/171944737 |
| Beta 博客 | Beta 阶段第三篇（第 12 周总结与验收） | https://blog.csdn.net/2401_85209787/article/details/172377504 |
| Gamma 第 13 周 | Gamma 阶段第一篇（第 13 周 Scrum Meeting） | https://blog.csdn.net/2401_85209787/article/details/172794305 |
| Gamma 第 14 周 | Gamma 阶段第二篇（本文 CSDN 链接） | https://blog.csdn.net/2401_85209787/article/details/173154261 |
| 终版接口文档 | Gamma 接口增量契约 (`docs/gamma-api.md`) | https://github.com/shiguang-team/shiguang-book/blob/main/docs/gamma-api.md |
| 终版测试报告 | Gamma 终版验收报告 (`docs/test/gamma-test-report.md`) | https://github.com/shiguang-team/shiguang-book/blob/main/docs/test/gamma-test-report.md |

---

## 二、团队成员工作进展、后续计划与困难复盘

### 2.1 每位成员工作详情（含 Issue 内容与链接）

| 成员 | 之前已完成的工作（Gamma 第 13 周 `#43~#47`） | 本周已完成的工作（Gamma 第 14 周 `#48~#52`，共 38 点） | 计划完成的工作（结项答辩与后续维护） | 工作中遇到的困难与解法 |
| :--- | :--- | :--- | :--- | :--- |
| **李科霖**<br>（组长 / 前端 A） | 完成 [#43 站内会话级已读与状态回填](https://github.com/shiguang-team/shiguang-book/issues/43)，实现按 `(bookId, peerId)` 标为已读与买家个人中心继续追问 | 完成 [#43 站内会话交易意向确认卡与消息清理交互](https://github.com/shiguang-team/shiguang-book/issues/43)（8 点）：新增 `DELETE /api/messages/conversations` 会话清理接口，在 `Profile.vue` 落地结构化【面交意向卡】发送/确认、卖家一键成交下架及单条撤回交互 | 完成答辩现场脚本排练与最终演示环境重置，保留后续 v1.0 校内实名认证扩展接口 | **困难**：面交卡片若用 Popover 在 375px 小屏易裁剪遮挡，且单独建表会破坏存量库平滑升级。<br>**解法**：改用响应式弹窗 `min(92vw, 440px)` + 结构化文本前缀协议复用原有消息表，零数据库破坏实现卡片渲染。 |
| **李卓轩**<br>（前端 B） | 完成 [#44 BookDetail 与 Publish 深色变量迁移及图片灯箱](https://github.com/shiguang-team/shiguang-book/issues/44)，修复路由同页切换状态未刷新缺陷 | 完成 [#44 个人中心移动端卡片适配与无障碍对比度巡检](https://github.com/shiguang-team/shiguang-book/issues/44)（8 点）：改造个人中心“我发布的书籍”在 ≤640px 自动切换移动端卡片流消除 375px 横向溢屏，新增编辑个人资料弹窗，定义 `--sg-accent` 提升深色对比度并补 `:focus-visible` | 协助录制全端双主题演示录屏并维护学生机前端 Nginx 静态缓存策略 | **困难**：原有 `#c0392b` 朱红色在 `#1d1e1f` 深色卡片背景上对比度仅约 `3.1:1`，不满足 WCAG AA 可读性。<br>**解法**：在 `App.vue` 定义 `--sg-accent` 语义变量并在 `html.dark` 覆写为 `#f2746b`（对比度 > `6.1:1`），全站统一替换硬编码色值。 |
| **张佳鹏**<br>（后端 A） | 完成 [#45 图片魔数校验、登录锁窗口重置、PUT /api/user/me 与异常收敛](https://github.com/shiguang-team/shiguang-book/issues/45)，消除超限上传返回 500 问题 | 完成 [#45 生产 JWT 密钥强校验与基础接口限流中间件](https://github.com/shiguang-team/shiguang-book/issues/45)（8 点）：在 `JwtUtil` 加入启动弱密钥检测与 `strict-secret` 拦截模式，落地无 Redis 依赖的 `RateLimitInterceptor` 对高频登录/注册/上传按 IP 限流返回 429 | 整理生产环境变量注入清单（`JWT_SECRET` / `JWT_STRICT_SECRET=true`）并配合安全审计答辩 | **困难**：单测中直接 `new JwtUtil()` 不走 `@PostConstruct`，且限流桶若使用全局锁或忘记清理会在 2C2G 容器引发内存增长。<br>**解法**：利用 `ConcurrentHashMap.compute` 细粒度原子计数 + `@Scheduled` 定时清理过期窗口，并向单测暴露可控时间戳方法实现零 `sleep` 确定性测试。 |
| **杨昀博**<br>（后端 B） | 完成 [#46 书籍收藏热度聚合、价格反序校验与求购编辑/别名匹配](https://github.com/shiguang-team/shiguang-book/issues/46)，增强英文缩写召回率 | 完成 [#46 求购智能匹配提醒与校园交易统计概览接口](https://github.com/shiguang-team/shiguang-book/issues/46)（6 点）：新增 `GET /api/stats/overview` 校内统计概览与 Top 6 院系活跃榜、`GET /api/wants/my-matches` 买家求购匹配汇总及新书上架 WebSocket `WANT_MATCH` 实时提醒 | 持续观察 5,000 条级教材表联合索引命中率，确保复杂检索稳定在毫秒级 | **困难**：直接往 `BookService` 构造函数注入 `WantBookMapper` 会导致历史 3 个测试类的 `@InjectMocks` 依赖变动甚至循环引用。<br>**解法**：抽离无状态静态评分方法 `WantBookService.scoreCandidate`，在 `BookService` 以 `@Autowired(required=false)` 可选注入并加 `try/catch` 隔离，零破坏兼容全部历史单测。 |
| **陈意**<br>（测试 / 部署 / 文档） | 完成 [#47 Nginx Gzip/安全头、docker-compose 健康探针、文档勘误与 78 条用例归档](https://github.com/shiguang-team/shiguang-book/issues/47) | 完成 [#47 Gamma 终版端到端回归、容器重部署复测与结项验收包](https://github.com/shiguang-team/shiguang-book/issues/47)（8 点）：新增 4 个后端测试类与 2 类增强共 14 条单测（全库 **22 类 99 条** 100% 通过），扩容至 88 条接口与安全回归用例并完成终版验收报告 | 归档最终提交包、答辩 PPT 测试指标截图与 `deploy/reset-demo.sh` 现场演示重置 | **困难**：`HealthControllerTest` 直接使用双参构造器，`RateLimitInterceptor` 指标若写进构造器会导致原有测试编译失败。<br>**解法**：同样采用可选字段注入并在 JSON 响应中判空兜底，同时借助脚本直接解析 Maven Surefire XML 确保所有报告数据真实零误差。 |

### 2.2 团队感悟与值得肯定的地方
- **严格对齐需求与历史测试兼容**：第 14 周涉及多处核心服务和拦截器扩展，团队始终遵循“不动已有构造契约、先行编写单元测试验证”的纪律，使累计 **99 条 JUnit 5 单元测试** 与前端 Vite 生产构建保持一次性全绿通过。
- **从“功能能跑”走向“体验与安全兜底”**：本周补齐了 375px 手机个人中心卡片、深色无障碍对比度、弱密钥防呆以及面交闭环，真正达到了可直接交付校内同学试用的产品水准。

---

## 三、Gamma 阶段两周全景燃尽图（12/13 ~ 12/27）

![Gamma 阶段两周总燃尽图](assets/gamma-week14-burndown.png)

| 日期 | 冲刺天数 | 当日完成 / 收敛里程碑 | 剩余故事点（实际） | 剩余故事点（理想） |
| :--- | :---: | :--- | :---: | :---: |
| 12/13 | Day 0 | Gamma 冲刺启动，冻结 `#43 ~ #52` 共 10 个 Issue（80 故事点） | 80 | 80.0 |
| 12/14 ~ 12/20 | Day 1 ~ Day 7 | 第 13 周完成 `#43 ~ #47`（共燃烧 42 点，详细日记录见第 13 周博客） | 38 | 40.0 |
| 12/21 | Day 8 | `#50` JWT 强校验告警方案与限流窗口设计；`#49` 375px 表格溢出排查 | 34 | 34.3 |
| 12/22 | Day 9 | `#50` `RateLimitInterceptor` 落地；`#48` 后端会话清理接口与单测完成 | 26 | 28.6 |
| 12/23 | Day 10 | `#49` `Profile.vue` 移动端卡片与 `--sg-accent` 对比度改造；`#51` 统计概览接口完成 | 18 | 22.9 |
| 12/24 | Day 11 | `#48` 前端面交意向卡模板落地；`#51` 求购智能匹配汇总与 WS 提醒联调 | 10 | 17.1 |
| 12/25 | Day 12 | Gamma 功能冻结，`mvn test -B` 全量单测与 `npm run build` 双端过关 | 4 | 11.4 |
| 12/26 | Day 13 | `#52` 88 条接口与安全回归核验、容器构建复测与性能基线确认 | 1 | 5.7 |
| 12/27 | Day 14 | `#52` Gamma 终版验收报告、演示脚本与第 14 周 Scrum 博客归档 | **0** | **0.0** |

> **实测验收摘要**：后端 `22` 个测试类共 `99` 条单元测试 100% 通过（失败 `0` / 错误 `0`）；Docker 三容器实机巡检 `GET /api/health` 返回 `status=UP`、`database=UP`，JVM 堆内存实时占用 `34 MB / 512 MB`，`GET /api/stats/overview` 统计当前在售教材 `11` 本、求购 `2` 条。

---

## 四、每人的代码 / 文档签入记录（关联真实 Commit 与 Issue）

| 成员 | Commit SHA（点击直达） | 签入说明 | 主要变更文件 | 对应 Issue 内容与链接 |
| :--- | :--- | :--- | :--- | :--- |
| 李科霖（组长 / 前端 A） | [`fbfbdb2`](https://github.com/shiguang-team/shiguang-book/commit/fbfbdb29f08f71370580b602083fab7d36f7a59a) | feat(message): 新增站内会话面交意向卡、会话清理与单条撤回交互(#43) | `backend/src/main/java/com/shiguang/book/service/MessageService.java` , `backend/src/main/java/com/shiguang/book/controller/MessageController.java` , `backend/src/test/java/com/shiguang/book/service/MessageWeek14ServiceTest.java` | [#43 站内会话交易意向确认卡与消息清理交互](https://github.com/shiguang-team/shiguang-book/issues/43) |
| 李卓轩（前端 B） | [`8f464a6`](https://github.com/shiguang-team/shiguang-book/commit/8f464a6af35f5c6ae404d0b062f7b7cbfd8b0396) | fix(ui): 适配个人中心375px移动端卡片、资料编辑与深色对比度(#44) | `frontend/src/App.vue` , `frontend/src/components/BookCard.vue` , `frontend/src/components/NavBar.vue` , `frontend/src/views/BookDetail.vue` , `frontend/src/views/Home.vue` , `frontend/src/views/WantSquare.vue` , `frontend/src/views/Profile.vue` | [#44 个人中心移动端卡片适配与无障碍对比度巡检](https://github.com/shiguang-team/shiguang-book/issues/44) |
| 张佳鹏（后端 A） | [`033d871`](https://github.com/shiguang-team/shiguang-book/commit/033d87188bdf3714fd86201408dc0bdd7b5e8d1e) | feat(security): 新增JWT弱密钥启动告警与高频登录上传限流拦截(#45) | `backend/src/main/resources/application.yml` , `backend/src/main/java/com/shiguang/book/util/JwtUtil.java` , `backend/src/main/java/com/shiguang/book/interceptor/RateLimitInterceptor.java` , `backend/src/main/java/com/shiguang/book/config/WebMvcConfig.java` , `backend/src/main/java/com/shiguang/book/controller/HealthController.java` , `backend/src/test/java/com/shiguang/book/util/JwtUtilTest.java` , `backend/src/test/java/com/shiguang/book/interceptor/RateLimitInterceptorTest.java` | [#45 生产 JWT 密钥强校验与基础接口限流中间件](https://github.com/shiguang-team/shiguang-book/issues/45) |
| 杨昀博（后端 B） | [`c836410`](https://github.com/shiguang-team/shiguang-book/commit/c836410d8aad05e37c1fe1c3365dad5c0f67c253) | feat(stats): 新增校园交易统计概览与求购智能匹配提醒接口(#46) | `backend/src/main/java/com/shiguang/book/service/StatsService.java` , `backend/src/main/java/com/shiguang/book/controller/StatsController.java` , `backend/src/main/java/com/shiguang/book/websocket/MessageWebSocketHandler.java` , `backend/src/main/java/com/shiguang/book/service/WantBookService.java` , `backend/src/main/java/com/shiguang/book/controller/WantBookController.java` , `backend/src/main/java/com/shiguang/book/service/BookService.java` , `backend/src/test/java/com/shiguang/book/websocket/MessageWebSocketHandlerTest.java` , `backend/src/test/java/com/shiguang/book/service/StatsServiceTest.java` , `backend/src/test/java/com/shiguang/book/service/WantMatchAlertGammaTest.java` | [#46 求购智能匹配提醒与校园交易统计概览接口](https://github.com/shiguang-team/shiguang-book/issues/46) |
| 陈意（测试 / 部署 / 文档） | [`599fdcc`](https://github.com/shiguang-team/shiguang-book/commit/599fdcc6ff4e22ddba4fa8f3b063810238403998) | docs(gamma): 完成Gamma终版全量单测与88条用例回归验收归档(#47) | `docs/gamma-api.md` , `docs/test/gamma-api-cases.md` , `docs/test/gamma-test-report.md` , `README.md` | [#47 Gamma 终版端到端回归、容器重部署复测与结项验收包](https://github.com/shiguang-team/shiguang-book/issues/47) |

---

> 本文为 **拾光小组（shiguang-team）** 软件工程 Gamma 阶段第二篇 Scrum Meeting 博客，至此 Alpha、Beta、Gamma 三个阶段所有计划功能与工程规范已全部交付闭环。
