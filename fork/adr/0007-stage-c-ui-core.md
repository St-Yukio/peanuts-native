# ADR 0007: 阶段 C 第三批——core（状态串统一 + BottomScreen + GameSheet/Library 对齐部分）

## 状态
active（2026-12-26）

## 批次与模块
P1-C（阶段 C 第三批，core 第 1 部分）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- `BottomPanel` 的「需要构建 / 套件可用」危险高亮比较与 `Library`/`GameSheet`/`KitsUi` 的 `state` 产出方一直保留英文（ADR 0005/0006 的 `fork-i18n-ok`）。本批把状态词统一到中文并更新所有消费方（`BottomPanel`、`GameCatalogPage`）。
- 同时开始 `GameSheet`、`Library`、`BottomScreen` 的界面文案。这两个大文件在橙子版里有大量**功能新增**（分享链接、内置资产等，yukio版尚未移植）且橙子版重排了拼接片段，不能整文件机械对齐；本批只做：`BottomScreen` 全部（2 串）+ `GameSheet`/`Library` 中「完整句/独立标签」的对齐映射 + 状态词与工具条/chips，其余留待后续人工批次。

## 改动
- **状态词统一**（对照表见 `fork/data/state-words-zh.tsv`）：`Build needed→需要构建`、`Kit available→套件可用`、`Ready→就绪`、`File gone→文件丢失`、`Wrong version→版本不符`、`Build stopped→构建已停止`、`Building/构建中`、`Build needed, the build kit changed→需要构建，构建套件已更换`、`A fix is ready→修复已就绪`。
  - 产出方：`Library`（`homeState`/`cardState`/`stepWords`/`buildCard`）、`GameSheet`（`pnkBadge`/`primary`）、`KitsUi`（`pnkImpactBadge`）。
  - 消费方：`BottomPanel` 第 927 行比较改回中文并去掉 `fork-i18n-ok`；`GameCatalogPage` 的 `Ready`/`Build needed`/`Wrong version` 比较改中文；`KitsUi`/`GameSheet` 的 `Kit available` 标记清理。
- **BottomScreen**：`Starting the game→正在启动游戏`（2 处）。
- **GameSheet**（+130 条独立句/标签，约 202 处；剩余大量片段/功能文案未翻）：安全映射只接受「非片段」英文串（无首尾空格、长度≥3、不以标点开头、同词多译跳过）；另手工处理 `Kit available`、`Get kit`、`quietWay("Import again…")→重新导入…`、`Import pack→导入游戏包…`、`primary` 标签等。
- **Library**（+59 条独立句/标签，约 117 处；剩余更多，因该文件橙子版新增功能多）：工具条 `Find→查找`、`Sort→排序`、`View→视图`、`Build all→全部构建`，筛选 chips `All/Ready/Build needed/Building→全部/就绪/需要构建/构建中`，`askPnkInstall` 标题「<游戏>」有可用套件，以及状态词。
- **回退的误配**（索引对齐把片段配错，已确认并还原英文）：
  - `Library`：`"import"`（`b.step`/`i.step` 的技术 token）曾被换成 `"仍然尝试"`（按钮文案），4 处还原为 `"import"`；`first.contains("Resume")` 曾被换成中文长句，还原 `"Resume"`（错误消息产出方在 build 批次，未翻译时不能改）。
  - `GameSheet`：`"1 found"` 曾被换成 `" / 共 "`，还原。
- 测试适配：`test_kits.py`、`test_home_filters.py`、`test_builds_page.py`、`test_pnk_ui.py`（断言改为中文 state/标题/按钮/chips）。

## 冲突风险与同步预案
- 冲突风险：**high**。`GameSheet`（上游 8 次/30d）、`Library`（7 次/30d）、`BottomScreen` 3 次、`KitsUi` 13 次、`BottomPanel` 3 次。
- 同步预案：
  - 合并上游后先跑 `tests.test_kits tests.test_pnk_ui tests.test_home_filters tests.test_builds_page tests.test_game_page tests.test_home_views` 等 24 个模块（231 tests）。
  - **状态词**：任何上游新增/改名状态词时，同步查 `fork/data/state-words-zh.tsv` 并更新产出方 + 消费方（BottomPanel/GameCatalogPage）；新增比较必须以 `fork-i18n-ok` 注释说明来源，避免漏改。
  - **两大文件**：本批没有全量翻译 `GameSheet`/`Library`（各约 130/59 条已翻，剩余大量拼接片段与新增功能文案）。后续批次按方法逐段人工对照橙子版工程，**不要**直接对 dex 字面量做索引配对（已证明会把 `import`/`1 found`/`and` 等片段配错）；建议先做 `GameSheet` 未翻部分，再做 `Library` 未翻部分与 `MainActivity`。
  - `Library` 里 `first.contains("Resume")`、`b.step.equals("import")` 等英文比较：等 build 错误消息/Queue 步骤批次翻译时再一起切换并删除临时例外。
  - 锚点：`BottomPanel` 的 `danger =`、`GameCatalogPage` 的 `equals("就绪")`/`equals("需要构建")`/`equals("版本不符")`、`Library.homeState(`、`Library.cardState(` 附近的 `k.state =`、`GameSheet.pnkBadge(`。

## 验证
- `gradle :app:compileDebugJavaWithJavac`：BUILD SUCCESSFUL（2026-12-26 16:06）。
- 24 个测试模块（含 JVM 编译运行用例，JDK17 在 PATH）：**231 tests OK**（`test_game_page test_home_views test_home_filters test_builds_page test_kits test_pnk_ui test_dialogs test_ingame_menus test_peanuts_cracked test_play_time test_home_more test_home_redraw_idle test_launch_lift test_bottom_screen_peanuts test_ctl test_driver_page test_game_page_online test_settings_explain test_settings_sections test_settings_search test_library_settings_busy test_separators test_access_row test_file_card_height`）。
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning（所有状态比较与同文件标签比较已加 `fork-i18n-ok` 说明）。
- 字符串外全角标点检查：0。
- 未跑：上游全量测试、真机 UI 验证；`GameSheet`/`Library` 仍有大量英文（见下）。

## 未完成（明确遗留）
- `GameSheet` 剩余约 130+ 条（拼接片段、按钮/字段标签、橙子版新增功能文案）；`Library` 剩余约 140+ 条（大段提示、新建/分享/内置资产等新增功能文案与部分片段）；`MainActivity`、`NextendoText`/`LocalText`（常量类，含 ON/OFF）等未动。

## 回滚
- `git revert` 本批提交（6 个 ui 文件 + 4 个测试 + ADR/map/data）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: core batch part 1 (state words, BottomScreen, GameSheet/Library slices)`）
