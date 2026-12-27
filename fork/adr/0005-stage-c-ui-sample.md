# ADR 0005: 阶段 C 样板——ui 包 11 个文件的界面文案汉化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（阶段 C 第一批，ui 样板）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 阶段 C 要把原版 0.2.3 既有文件里橙子版的中文界面文案（385 文件约 9500 条）按包分批移植。
- 本批先取 `ui/` 包中 11 个**字面量可与橙子版一一对齐**的文件做样板，确立可复制的提取—应用—验证流程，覆盖：主题页、套件导入与报告、快捷按钮、底栏、统计配置、布局选择、Mali 驱动提示、自定义主题、公共 UI 助手。

## 改动
- 界面文案（11 个 ui 文件，233 处字面量自动替换 + 8 处手工处理）：
  - `ThemePage.java`、`KitImportUi.java`、`QuickButton.java`、`BottomPanel.java`、`ModKitUi.java`、`StatsConfig.java`、`CustomTheme.java`、`KitReport.java`、`LayoutChoice.java`、`MaliDriver.java`、`PUi.java`
- 手工处理项：
  - `ThemePage`："Glass" 一词两译（行标题→玻璃质感；磨砂/玻璃分段选项→玻璃），按上下文分别替换；
  - `KitImportUi` / `QuickButton`：仓库源码里长句被拆成多行 `+` 拼接，整句替换为橙子版合并译文；
  - `CustomTheme`：`"larger than " + n + " MB"` → `"超过 " + n + " MB"`（橙子版 dex 中常量折叠为“超过 40 MB”）；
  - `MaliDriver.advice()`：三段多行拼接整段替换为橙子版译文（其中第三段括号不配对为橙子版原文，保持原样复刻）；
  - `ThemePage` 导出建议文件名 `Peanuts 自定义主题.zip` 保留并标 `fork-i18n-ok`（橙子版同样翻译，REQ_EXPORT 的 EXTRA_TITLE）。
- **跨文件状态串刻意保留英文**：`BottomPanel` 第 927 行 `!"Build needed".equals(k.state) && !"Kit available".equals(k.state)` 未翻译（加 `fork-i18n-ok` 注释）。这些 `state` 串的产出方（`KitsUi`/`BottomScreen`/`Library` 等）不在本批，若只改比较侧会让危险高亮逻辑失效；等产出方批次一起改。`k.state` 的显示文本本批仍是英文，属预期。
- 测试适配（本地化文案导致断言过期，更新为中文期望；保留原断言结构）：
  - `tests/test_builds_page.py`、`test_dialogs.py`、`test_home_views.py`、`test_ingame_menus.py`、`test_kits.py`、`test_mod_kits.py`、`test_peanuts_cracked.py`、`test_play_time.py`、`test_settings_explain.py`（其中后两项中的设置页断言为 0003 的滞后修正）；
  - `DriverMatchJvmTest.java`：断言 MaliDriver 文案从 `"did not load"` 改为 `"未能加载"`。
- 工具：`fork/tools/scan_literals.py` 增加“中文在 `equals` 左侧”的比较检测（原规则只看 `.equals("中文")`）；`fork/upstream-map.tsv` 登记本批 21 个文件（`ui-strings` / `tests`，ADR 0005）。
- 方法（后续批次复用）：对原版与橙子版 dex 反编译源码按文件抽取字符串序列，同长度且非中文差异全为译文时生成 `英文→中文` 对（同词多译的记录为冲突转人工）；应用到仓库源码时遇到多行拼接/动态串需人工对照；每个文件改完必须跑相关测试并处理过期断言。

## 冲突风险与同步预案
- 冲突风险：**med**（本批文件上游 30 天提交数：`KitImportUi` 6、`KitReport` 4、`BottomPanel` 3；其余 1–2；测试文件 `test_ingame_menus` 14 为 high，但仅测试适配）。
- 同步预案：
  - 上游改这些文件的新文案时：保留上游新英文串，按本批同一“反编译对齐/上下文”方法补译；若上游把文案资源化，则转往资源文件填中文；
  - `MaliDriver.advice()` / `KitImportUi` 长句：以上游最新结构为骨架重放中文（或直接替换整段返回/消息常量）；
  - `BottomPanel` 状态比较：若上游改了 `k.state` 取值或产出方，等产出方批次统一翻译时一起核对；
  - 测试断言：每次同步后跑本批测试集；上游新增断言时按新结构补，不反向改回英文。
  - 锚点：`PUi.java`（Details/Back/OK 等通用按钮）、`BottomPanel.java` 的 `k.state` 比较、`MaliDriver.advice(`。

## 验证
- `gradle :app:compileDebugJavaWithJavac`：BUILD SUCCESSFUL（2026-12-26 15:43）。
- `tests.test_builds_page test_dialogs test_driver_page test_home_views test_ingame_menus test_kits test_mod_kits test_peanuts_cracked test_play_time test_pnk_ui test_settings_sections test_settings_explain test_settings_search test_library_settings_busy packer.tests.test_android_advanced packer.tests.test_android_fixfinder`（JDK17 在 PATH，含 JVM 编译运行）：**168 tests OK**。
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning（`ThemePage` zip 名与 `BottomPanel` 状态比较已标 `fork-i18n-ok`）。
- 未跑：上游全量测试、真机 UI 验证。

## 回滚
- `git revert` 本批提交（21 个文件，含测试适配与 ADR/upstream-map 登记）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: ui sample batch`）
