# ADR 0003: 设置页与高级设置标签中文化

## 状态
active（2026-12-26）

## 批次与模块
P1 阶段 B / 设置页标签

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 设置页（Settings 十个分区）与「高级」设置（`AdvancedTable`）的标签、分组、说明、搜索词全部来自上游英文表或 `SettingsSections`/`SettingsHelp` 的硬编码；橙子版把这些全部中文化。本批只做**标签层**（值文本如 On/Off、Docked 等留给阶段 C）。

## 改动
- `AdvancedTable`：新增 `areaLabel()`；`Row` 新增 `tryIfText/defaultText/warnText/ownerText`；`title()`/`options()` 走 `ZhNames`；`visible()` 搜索串加入 `ZhNames.searchable()`。
- `AdvancedPage`：改用上述方法与 `areaLabel()`。
- `SettingsSections`：89 个行标题、分组名、分区名与说明、`SUMMARY`/`BRIEF`/`GLANCE`/`BY_VALUE`/`HEADINGS` 中文化；`shorten()` 支持「，共 」；`startsWord()` 支持中文边界；`HEADINGS` 保留英文旧标题别名兼容旧控件名。
- `SettingsHelp`：89 条键与说明中文（键由行标题映射对齐，文本取自橙子版），`place()` 后缀改为「，对所有游戏生效」。
- `SettingsPage`：标题、搜索框/提示/空结果/「全部 N 项（在「高级」中）」、事实行（游戏/文件夹/密钥/固件/用户/手柄/已添加/缺失）、「N 颗花生已敲碎」。
- 行标题构造点：`FolderKinds`、`LibrarySettings`、`MainActivity.buildSettings` 与分区标题、`LibraryFolders`、`KitsUi`、`ScreenMode`、`ResScale`、`Popups`；常量 `SmoothItems.NAME`=顺畅体验、`DevView.NAME`=开发者视图。
- 机读映射：`fork/data/settings-labels-zh.tsv`（英中对照，供同步后重放）。
- 测试与文档：`tests/test_settings_{sections,search}.py`、4 个 JVM 测试（`SettingsSectionsJvmTest`/`SettingsHelpJvmTest`/`SettingsSearchJvmTest`/`FixFinderJvmTest`）期望中文；`packer/tests/test_android_advanced.py`、`test_android_fixfinder.py` 编译列表补 `ZhNames.java`；`CONTROL.md` 补中文分区名。

## 冲突风险与同步预案
- 冲突风险：**high**。近 30 天上游提交：`MainActivity` 16、`SettingsSections` 9、`SettingsHelp` 8、`LibrarySettings` 6、`SettingsPage` 2（但每次提交改动大）、`KitsUi` 13。
- 同步预案：
  - `SettingsSections`/`SettingsHelp` 是纯数据表：上游新增/修改条目时以**上游表为骨架**，用 `fork/data/settings-labels-zh.tsv` 重新套中文；`SettingsHelpJvmTest` 要求两表键集合完全一致，补译后跑它兜底。
  - `SettingsHelp` 的 `put` 行按 title 键匹配，勿使用位置对齐。
  - `MainActivity`/`LibrarySettings` 的标题行：只改 `new Ui.Setting/PUi.Setting(..., "标题", ...)` 第二参数，merge 时逐 hunk 冲突用“取上游新行 + 套映射”处理。
  - 若上游重构为资源化/多语言（`strings.xml`/`getString`）：本地方案转为往上游语言资源填中文，标 ADR supersede。
  - 锚点：`SettingsSections.`、`SettingsHelp.of(`、`ZhNames.`、`AdvancedTable.areaLabel`。

## 验证
- `gradle :app:compileDebugJavaWithJavac`：BUILD SUCCESSFUL（2026-12-26 15:29）。
- `python -m unittest tests.test_settings_sections tests.test_settings_explain tests.test_settings_search tests.test_library_settings_busy packer.tests.test_android_advanced packer.tests.test_android_fixfinder`（JDK17 加入 PATH，含 JVM 编译运行用例）：**33 tests OK**。
- 未跑：上游全量测试、真机 UI 验证。

## 回滚
- `git revert 108c1266b`。若只想回退某一页，可单独还原对应构造点（标题字面量）与该表的行。

## 相关提交
- 108c1266b
