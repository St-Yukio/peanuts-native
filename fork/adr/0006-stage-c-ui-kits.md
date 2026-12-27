# ADR 0006: 阶段 C 第二批——套件（KitsUi 组）界面文案汉化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（阶段 C 第二批，套件组）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 继续阶段 C：把 `ui/` 里「构建套件 / Mod 套件」这一组页面（套件页、套件导入、套件卡片、版本历史、安装记录、套件测试）的中文文案移植过来；同时按 ADR 0005 的约定，评估 `BottomPanel` 状态串能否在本批一起翻。
- 结论：`Build needed` / `Kit available` 的产出方除 `KitsUi` 外还有 `Library`/`GameSheet`/`BottomScreen`（未在本批），**状态串继续保留英文**；`KitsUi` 里的 `"Kit available"` 标注 `fork-i18n-ok` 不翻，等 Library/GameSheet 批次一起切换。

## 改动
- 7 个逐字面量对齐的套件文件（约 373 处）：`KitFile`、`KitAsk`、`KitVersions`、`KitShelf`、`KitRow`、`KitTests`、`KitWork`。
- `KitsUi.java`（约 157 处）：其中 120 条通过「原版 dex ↔ 橙子版 dex 字面量序列对齐」自动映射，其余手工逐方法处理：
  - `offerFeedOnFirstStart`、`syncButton`/`startManualSync`（同步状态拼句按橙子版结构改写：`已检查 N 个套件。`/`其中 N 个套件可以安装或更新。`/`所有套件都是最新的。`/`其中 N 个套件需要更新版本的应用。`）、`cachedRowLine`、`pnkImpactBadge`/`pnkImpactDetail`（`Kit available` 状态串保留英文）、`fetch`、`sheetRow`、`history`、`heading`、`day`（日期格式改 `M 月 d 日` / `yyyy 年 M 月 d 日`，`Locale.CHINA`）、`modRow`/`modSheet`、`syncPnkFeed`、`UNSIGNED_WARNING` 长文本、`unsignedRows`、`progress`（按橙子版重写各分支的 head 文案与按钮：`收起/停止/完成/这次使用移动数据/等 Wi-Fi/重试/继续/仅我的游戏/关闭`）。
  - `KitFile`：2 处长句与仓库源码的多行拼接手工对齐；`"Cancel"` 按钮统一为「取消」（橙子版用 `NextendoText.CANCEL`）。
  - `KitTests`：`", "` 一词多译（`String.join` 用「、」，其余用「，」）按上下文手工处理。
- **重要教训/工具约束**：逐词元整文件 `replace()` 会把源码里相邻字面量之间的 `", "`（如 `Log.w("peanuts", "x")`）也替换成全角逗号而破坏语法（本次在 `KitFile`/`KitAsk` 实际发生，已回退重做）。之后统一改为**按 Java 字符串字面量分词替换**（只替换字符串 token 内部），该规则写入 `SKILL/references/i18n-rules.md`。
- 测试适配：`tests/test_pnk_ui.py`（KitFile 六类出口按钮中文、impact 文案中文、同步 token 中文、`这是 Mod 套件` 等）、`tests/test_dialogs.py`（`Sheet.title(d, on ? "正在下载构建套件"`）。
- `fork/upstream-map.tsv`：新增 8 个文件（`ui-strings`/`tests`，ADR 0006），`KitsUi.java` 的 ADR 列改为 `0003,0006`。

## 冲突风险与同步预案
- 冲突风险：**med–high**。`KitWork` 近 30 天 9 次（high）、`KitShelf`/`KitVersions`/`KitRow`/`KitAsk` 6–7 次（med）、`test_pnk_ui` 8 次。
- 同步预案：
  - 合并上游后先跑 `tests.test_pnk_ui tests.test_kits tests.test_mod_kits tests.test_dialogs`；上游新增断言里出现英文 UI 文案时按中文更新（保留结构）。
  - `KitsUi` 里橙子版重排过拼接顺序的几处（同步消息、下载进度、`history` 的 `自 … 起`、`here` 文案）必须**以橙子版中文句子结构**为准，不能逐片段机械对齐；
  - `KitsUi` 的 `"Kit available"` 与 `BottomPanel` 的 `"Build needed"/"Kit available"` 比较：待 `Library`/`GameSheet`/`BottomScreen` 批次一起翻并同步改 `BottomPanel`，届时一并移除 `fork-i18n-ok` 标记；
  - 若上游改 `KitsUi` 的 `UNSIGNED_WARNING` 文案或 `pnkImpact*` 返回值，按上游新文案重译并跑 `test_pnk_ui.UpdateBadges`。
  - 锚点：`KitsUi.pnkImpactBadge(`、`KitsUi.pnkImpactDetail(`、`UNSIGNED_WARNING`、`"Kit available"`（2 处）、`Sheet.title(d, on ?`。

## 验证
- `gradle :app:compileDebugJavaWithJavac`：BUILD SUCCESSFUL（2026-12-26 15:52 左右最终一次）。
- 回归测试集（16 个 Python 模块，含 JVM 编译运行用例，JDK17 在 PATH）：`tests.test_kits test_mod_kits test_pnk_ui test_dialogs test_ingame_menus test_builds_page test_driver_page test_home_views test_peanuts_cracked test_play_time test_settings_explain test_settings_sections test_settings_search test_library_settings_busy packer.tests.test_android_advanced packer.tests.test_android_fixfinder`：**168 tests OK**。
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning（`KitsUi` 的 `"Kit available"` 状态串、`KitShelf` 的“旧版 .zip”展示串、`KitVersions` 的 `startsWith("来自文件")` 已确认并标 `fork-i18n-ok`）。
- 全角标点误入代码检查（8 个文件字符串外）：0 行。
- 未跑：上游全量测试、真机 UI 验证。

## 回滚
- `git revert` 本批提交（8 个 ui 文件 + 2 个测试 + ADR/upstream-map）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: kit pages batch`）
