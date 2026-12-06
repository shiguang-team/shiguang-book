# 校园二手书交易平台（shiguang-book）· Beta 阶段测试与性能基线报告（陈意，Issue #42）

## 一、测试概述与环境基线

- **测试范围**：覆盖 Beta v0.3 阶段全部交付特性（WebSocket 实时站内信、多图上传与轮播、ISBN 校验与教材识别、院系筛选、校园求购与智能匹配、个人中心会话聚合与快捷回复、全站暗黑模式、系统健康检查端点）以及 Alpha 主干功能回归。
- **验证环境**：
  - **容器编排**：Docker Compose 三容器（`shiguang-mysql` MySQL 8.0、`shiguang-backend` JDK 17 + Spring Boot 3.2.5、`shiguang-web` Nginx 1.25）；
  - **资源配额**：面向 2 核 2G 学生机约束，限制 JVM `-Xmx512m`、MySQL `innodb_buffer_pool_size=128M`、Nginx `/api/ws/` 读超时 `3600s` 与图片 7 天浏览器缓存。

---

## 二、后端单元测试与并发压测汇总（13 类共 64 条，100% 通过）

在 Alpha 阶段 7 个测试类（40 条单测）基础上，Beta 两周累计新增 6 个测试类与 24 条单测，合计 **13 个测试类、64 条 JUnit 5 + Mockito 单元测试**，`mvn test -B` 与 GitHub Actions CI 门禁全部绿灯通过。

| 阶段 | 测试类 | 用例数 | 核心验证点 | 状态 |
| :--- | :--- | :---: | :--- | :--- |
| Alpha 基线 | `JwtInterceptorTest` / `JwtUtilTest` / `AuthServiceTest` / `BookServiceTest` / `FavoriteServiceTest` / `MessageServiceTest`（原 7 条） / `TokenBlacklistServiceTest` | 40 | JWT 鉴权与黑名单拦截、防爆破锁定、书主越权校验、收藏幂等防重与删书降级 | 全部通过 |
| Beta 第 10 周 | `BookBetaServiceTest`（前 5 条） | 5 | 多图归一化与首图兜底、ISBN 清洗、院系筛选空集短路优化、`listDepts` 去重排序 | 全部通过 |
| Beta 第 10 周 | `IsbnServiceTest` | 5 | ISBN-10 / ISBN-13 校验位算法、连字符兼容、内置高校教材识别回填与 400 拦截 | 全部通过 |
| Beta 第 10 周 | `WantBookServiceTest`（前 3 条） | 3 | 求购发布、分页回填买家昵称、状态切换与软删归属权校验 | 全部通过 |
| Beta 第 10 周 | `MessageWebSocketHandlerTest` | 2 | WS 握手黑名单/空 Token 拒绝、连接注册、`UNREAD_COUNT` 实时推送与断线清理 | 全部通过 |
| Beta 第 11 周 | `MessageServiceTest`（新增快捷回复 1 条） | 1 | 书主快捷回复鉴权（403/400）、`bookTitle` 回填与 WS 未读推送联动 | 全部通过 |
| Beta 第 11 周 | `WantBookServiceTest`（新增智能匹配 3 条） | 3 | 404 求购校验、无候选空返回、书名归一化+同分类加权排序 Top 5 推荐 | 全部通过 |
| Beta 第 11 周 | `BookBetaServiceTest`（新增状态并发边界 2 条） | 2 | 重复下架/空白原因/恢复上架清空原因边界 + 8 线程并发 `changeStatus` 验证 | 全部通过 |
| Beta 第 11 周 | `HealthControllerTest` | 2 | 数据库正常返回 `UP` + 内存/黑名单指标；数据库异常降级返回 `DEGRADED` | 全部通过 |
| Beta 第 11 周 | `TokenBlacklistConcurrencyTest` | 1 | 16 线程 × 200 次并发写入、查询与定时过期清理（3,200 次并发操作零异常） | 全部通过 |
| **合计** | **13 个 JUnit 5 测试类** | **64** | **核心 Service、拦截器、WS 处理器、健康探活及并发线程安全** | **100% 通过** |

---

## 三、接口全量回归测试汇总（66 条用例，100% 通过）

1. **Alpha 回归（`TC-01 ~ TC-46`）**：认证锁定、书籍检索与生命周期、封面上传、留言与收藏防降级共 **46 条**全部通过，无回归退化；
2. **Beta 增量（`TC-47 ~ TC-66`）**：WebSocket 实时推送、多标签页同步、ISBN 识别、多图轮播、院系筛选、求购专区与智能匹配、个人中心会话快捷回复、暗黑模式持久化与 `/api/health` 共 **20 条**全部通过。

---

## 四、Beta 阶段主要问题发现与闭环记录

| 编号 | 问题描述 | 发现阶段 | 根因分析与修复方案 | 回归结论 |
| :--- | :--- | :--- | :--- | :--- |
| BETA-01 | 卖家在个人中心快捷回复买家时被 `MessageService.create()` 拦截报错 `400 不能给自己的书留言` | 第 11 周 | 保留买家普通留言防自吹规则不变，新增 `MessageReplyDTO` 与 `POST /api/messages/reply`，仅允许书主向非本人买家发起回复并触发 WS 推送 | 已修复闭环 |
| BETA-02 | 切入暗黑模式后，`App.vue`、`NavBar.vue` 与各列表卡片存在 `#f6f7f9`/`#fff`/`#303133` 硬编码导致对比度失真 | 第 11 周 | 在 `App.vue` 统一定义 `--sg-*` CSS 主题变量及 `html.dark` 覆写规则，并抽离公共 `BookCard.vue` 组件统一适配 | 已修复闭环 |
| BETA-03 | 带括号版本说明的求购书名（如 `深入理解计算机系统（CSAPP）`）直接查库 `LIKE` 匹配命中率低 | 第 11 周 | 在 `WantBookService#matchBooks` 中加入 `normalizeTitle` 括号与版本号清洗，并按书名重合度 + 同分类加权打分取 Top 5 | 已修复闭环 |
| BETA-04 | `MessageService#fillMeta` 新增 `bookMapper.selectBatchIds` 后，未 stub `bookMapper` 的历史单元测试存在空集合兼容风险 | 第 11 周 | 在 `fillMeta` 中对 `bookIds` 和 `selectBatchIds` 返回值做严格判空保护，确保新旧单测 100% 兼容 | 已修复闭环 |

---

## 五、系统性能基线与 4 端兼容性验证

### 1. 性能与资源水位基线
- **检索慢查询基线（5,000 条模拟教材数据）**：延续最左前缀联合索引 `idx_del_status_cat_created (deleted, status, category, created_at DESC)`，`EXPLAIN` 完全消除 `Using filesort`，多条件分页检索平均耗时保持 **4 ms**（优化前为 68 ms，提速 17 倍）。
- **并发与内存水位**：在 2C2G 容器限额下，通过 `GET /api/health` 观测常规运行期 JVM 堆内存占用维持在 **135 ~ 190 MB**（上限 `512 MB`），整机内存使用率稳态控制在 **62%** 左右；16 线程 Token 黑名单并发压测 3,200 次操作耗时 < 150 ms、零并发异常。
- **静态资源与长连接基线**：Nginx `/files/` 直读开启 7 天缓存；`/api/ws/messages` 长连接配合 `proxy_read_timeout 3600s` 与 30 秒轮询降级机制，断网重连后未读角标自动对齐。

### 2. 多端兼容性矩阵（含浅色 / 深色双主题实测）
- **Windows 11 + Chrome (1920×1080)**：多列网格、详情轮播、个人中心会话气泡及深色主题切换均正常（通过）。
- **macOS + Safari (1440×900)**：骨架屏过渡、院系筛选及求购匹配弹窗正常（通过）。
- **iOS Safari iPhone SE (375×667)**：双列卡片流、`small` 分页条及 `min(92vw, 520px)` 匹配弹窗无横向溢屏（通过）。
- **Android 微信内置浏览器 (414×896)**：扫码直连、相册选图多图上传及深色模式显示正常（通过）。

---

## 六、Beta v0.3 出口验收结论

1. 团队 Beta 阶段 10 个 Issue（`#33 ~ #42`，共 **84 故事点**）100% 按期交付；
2. 后端 **64 条单元测试**、**66 条接口用例** 与 GitHub Actions 双端 CI 全部绿灯通过；
3. 具备 `db/beta_migration.sql` 平滑升级与 `deploy/reset-demo.sh` 一键演示重置能力，满足最终验收与公开演示要求。