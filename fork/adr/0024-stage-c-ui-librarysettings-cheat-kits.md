# ADR 0024: 阶段 C 批 3p——`LibrarySettings` / `CheatImportUi` / `KitsPage` 界面中文化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3p，设置 › 游戏库 / Mod 与金手指导入 / 构建套件页：3 文件）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 用户点名清单完成后继续按每批 3 文件推进剩余高可见页面：设置 › 游戏库（`LibrarySettings`）、Mod 与金手指 › 添加（`CheatImportUi`）、构建套件页（`KitsPage`）。

## 改动
- **`ui/LibrarySettings.java`**：`KEYS_FIRMWARE_GUIDANCE`（固件与密钥应为同一版本）、行说明（仅充电时/夜间构建/释放空间/跟随主屏亮度/Mod 标签页/更新日志/测试版更新/amiibo/amiibo 图片/顺畅体验/音效/触感/动效/互换屏幕/电视/下屏/无伴侣的游戏/游戏旁与电视上的双屏伴侣/直接加载 NSP/XCI/开发者副屏读数）、Companions 行标题改「双屏伴侣」、Miis 说明；`companionsValue`/`refreshRows` 全部状态值；重扫描与密钥/固件行说明；密钥与固件选择对话框、文件夹/zip 选择、`askAlarms`/`askAccess`；密钥载入/拒绝/无法放入、固件状态机（正在读取/正在等待文件访问权限/固件未添加/正在复制固件 zip 及进度）、释放空间确认与删除结果、错误框标题；日志与内部异常保持英文。固件状态比较串同步改中文并加 `fork-i18n-ok`。
- **`mods/CheatImportUi.java`**：添加金手指/Mod 面板（单个文件/文件夹），文件选择器缺失、未保存/保存结果、重新打开页面、读取结果判定（未添加/已经添加过/请先构建游戏/另一个版本或游戏/没有标明版本/里面没有金手指）、对话框（添加金手指/仍然保留/确定）与 toast；`CheatsPage.count` 用中文量词（个金手指/个文件/个分组）。
- **`ui/KitsPage.java`**：页头/搜索/双屏伴侣/构建套件、四个 tile（立即检查/下载/导入文件/全部更新）、`work()` 状态、`checked()` 相对时间、`modeWord()`、检查选项对话框、搜索提示、过滤词、计数、分组头、空态六组、`banner()`（无网络/无法下载/需要移动数据/空间不足）；`.pnk 或旧版 .zip` 加 `fork-i18n-ok`。
- 跨文件同步：`SetupPage` 对 `LibrarySettings.firmwareState()` 的 4 组前缀判断改中文并加 `fork-i18n-ok`；`SettingsSections` 的 `r("Companions")` 与 `SettingsHelp` 的 `put(m, "Companions")` 同步为「双屏伴侣」；`SettingsSections.BY_VALUE` 中「下屏 / 无伴侣的游戏 / 互换屏幕」的值前缀随本次值文案切中文，`SettingsSectionsJvmTest` 同步样例值。
- 测试适配：`tests/test_kits.py`、`tests/test_pnk_ui.py`、`tests/test_library_settings_busy.py`、`tests/test_keys_check.py`、`tests/test_rescan_row.py`、`tests/test_builds_page.py`、`tests/test_amiibo.py`、`tests/test_companion_beside.py`、`tests/test_cheat_loader.py`。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**med**。上游 30 天：`LibrarySettings` 6 次、`SetupPage` 3 次、`SettingsSections` 9 次、`SettingsHelp` 8 次、`KitsPage` 6 次、`CheatImportUi` 1 次；`tests/test_pnk_ui.py` 8 次。
- 同步预案：
  - `LibrarySettings.fontsState` 是跨文件显示状态串，`SetupPage` 用前缀判断（正在读取/正在复制/正在等待文件访问权限/固件未添加）；上游新增固件状态时需两处同批更新。
  - `SettingsSections`/`SettingsHelp` 的键必须与 `LibrarySettings` 行标题一致（「双屏伴侣」）；`BY_VALUE` 值前缀需随对应行值文案同步。
  - `CheatImportUi` 复用 `CheatsPage.count(n, 量词)`，量词保持中文；`CheatSources.FROM_*` 常量保持英文，仅显示用 `kind` 文案为中文。
  - 既有遗留测试失败仍待单独处理（`test_smooth_experience`、`test_popups`、`test_tv_screens`、`test_ui_sounds`、`test_home_views`、`test_controllers_page`、`test_peanuts_tab`、`test_amiibo_host`、`test_issue_forms` 等）。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 56s，EXIT=0**（2026-12-26）。
- 相关测试：涉及本批文件的 27 模块 303 tests，仅既有遗留失败（`test_smooth_experience` 5F1E、`test_popups` 2F、`test_tv_screens` 1F、`test_ui_sounds` 1F、`test_home_views` 1E）；本批直接相关模块 `test_kits`、`test_pnk_ui`、`test_library_settings_busy`、`test_keys_check`、`test_rescan_row`、`test_builds_page`、`test_amiibo`、`test_companion_beside`、`test_settings_sections` 全部通过。
- 覆盖率（同文件口径）：`KitsPage` 0→76/79、`LibrarySettings` 32→122/167、`CheatImportUi` 0→67/83、`SetupPage` 87→93/98；整体 4,245→**4,486/9,496（47.2%）**，文件分布 39/34/312 → **41/34/310**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（6 个源码 + 1 个 JvmTest + 9 个测试文件 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: LibrarySettings, CheatImportUi and KitsPage (batch 16)`）
