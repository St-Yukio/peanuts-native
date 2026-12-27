# ADR 0012: 阶段 C 批 3d——依赖常量与小组件界面文案

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3d，依赖常量与小组件）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- ADR 0011 完成 `Library.java` 自身文案后，`Library`/`GameSheet` 仍通过若干小组件与常量类显示英文：`UpdateFound.what/ask`、`LibrarySort.LABELS/HINTS`、`HomeViews.NAMES/played/playLine/playShort`、`DeviceScreens`（Kind/分组常量/画面框与说明句）、`Kits.fixStep`、`PnkStore.KIT_CHANGED`。
- `DeviceScreens` 的分组常量（`SECOND/COMPANION/TV/DISPLAY`）必须与 `SettingsSections` 中 Screens 分组标题一致，因此本批顺带把该文件残留的 4 个屏幕分组标题对齐为中文（`副屏/双屏伴侣/电视/显示`），使 `ScreensCard` 的框跳转有对应分组。
- 本批只做上述依赖常量与小组件；生产构建错误消息的 `Prepare`/`Compressed`/`BuildService`/`PrepareText` 与 `MainActivity`、`NextendoText`/`LocalText` 仍留后续批次。

## 改动
- `build/UpdateFound.java`：`what()` 改「发现更新 名字 [和 N 个 DLC]」/「发现 N 个 DLC」；`ask()` 改为改版整句（在 … 的游戏文件旁发现了尚未包含的新内容。…）。
- `ui/LibrarySort.java`：`LABELS` 改 `最近游玩 / 名称 A–Z / 最近添加 / 游玩时长`；`HINTS` 改 `最近添加的在前 / null / 媒体库中新增的在前 / 游戏时长最长的在前`。
- `ui/HomeViews.java`：`NAMES` 改 `网格 / 单行 / 紧凑 / 轮播 / 封面`；`played()` 改 `未游玩 / 今天玩过 / 昨天玩过 / N 天前玩过 / 上次游玩：日期`；`playShort` 改「未游玩」；`playLine` 追加「 已游玩」与「（上次）」。
- `ui/DeviceScreens.java`：`SECOND/COMPANION/TV/DISPLAY` 改 `副屏/双屏伴侣/电视/显示`；`Kind` 名称与名词改 `双屏/折叠屏/掌机/平板/手机` 与 `设备/折叠屏设备/掌机/平板/手机`；`builtInIs/secondIs` 改 `顶部/底部`；`picture()` 的框标签、分组与说明句全部中文化（`游戏/双屏伴侣/关闭/安卓/无电视`，`顶部屏`/`底部屏` 等）；`line()` 与 `missing()` 按改版整句改写。
- `build/Kits.java`：`fixStep()` 三组按钮/说明改 `更新着色器 / 重建代码 / 立即重建` 及各自说明句。
- `build/PnkStore.java`：`KIT_CHANGED` 改「构建套件已更换：需要重新构建游戏。」（纯显示常量，无比较逻辑）；`Library.askKitFix` 拼接去掉多余空格。
- `ui/SettingsSections.java`：Screens 分组标题 `Second screen/Companion/TV/Display` 改 `副屏/双屏伴侣/电视/显示`，与 `DeviceScreens` 常量一致。
- 测试适配：`UpdateFoundJvmTest`、`LibrarySortJvmTest`、`HomeViewsJvmTest`、`DeviceScreensJvmTest`、`KitsJvmTest`、`SettingsSectionsJvmTest`（JVM 期望改中文）；`tests/test_pnk_importer.py`（KIT_CHANGED 中文）、`tests/test_screens_page.py`（分组中文与行标题中文）、`tests/test_tv_screens.py`（电视行与分组中文）。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**high**。`PnkStore.java`（12 次/30d）与 `SettingsSections.java`（9 次/30d）上游活跃；`Kits.java` 7 次（med）；其余小组件上游很少改。
- 同步预案：
  - `DeviceScreens.SECOND/COMPANION/TV/DISPLAY` 的值是 `SettingsSections` Screens 分组标题的契约（`test_screens_page.test_groups_are_screens_groups`），上游改分组标题时两处同批改。
  - `Kits.fixStep`、`PnkStore.KIT_CHANGED` 被 `Library`/`GameSheet`/`Ondevice` 显示引用，但无逻辑比较；若上游改文字，按改版重译并跑 `KitsJvmTest`/`test_pnk_importer`。
  - `UpdateFound` 的 `key()` 与 `takesWhatItNamed()` 未改（只改显示文案）；`HomeViews` 的 KEYS 未改；`LibrarySort` 的 MODES 未改。
  - 锚点：`UpdateFound.what/ask`、`LibrarySort.LABELS/HINTS`、`HomeViews.played/playLine`、`DeviceScreens.picture/line/missing`、`Kits.fixStep`、`PnkStore.KIT_CHANGED`、`SettingsSections` 的 `new Section("screens"`。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 54s，EXIT=0**（2026-12-26）。
- 回归测试：58 个相关 Python 模块（含 JVM 用例，JDK17 在 PATH，`JAVA_TOOL_OPTIONS=-Dfile.encoding=UTF-8` 用于 Windows 下 UTF-8 源码编译与输出），共 **533 tests**：527 通过、4 skipped、2 失败；2 个失败仍为 Windows 环境问题（`tests.test_reimport.Logic.test_missing_dumps_are_named_with_where_it_looked` 路径分隔符、`tests.test_compressed.Logic.test_no_ticket_in_a_players_words` 控制台 `™` 编码）。
- 覆盖率（改版 jadx 源口径）：UpdateFound 0→6/6、DeviceScreens 0→26/26、LibrarySort 0→7/7、HomeViews 0→11/13；整体约由 1,483/9,496（15.6%）增至 **1,533/9,496（16.1%）**，文件分布 24/12/349 → **27/13/345**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（8 个源码文件 + 9 个测试/JVM 文件 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: dependency constants and small UI classes (core batch part 4)`）
