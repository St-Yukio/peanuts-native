# ADR 0029: 阶段 C 批 3u（次级 2）——`LogChoice` / `BuildLogUi` / `PadMapUi` / `AdvancedPage` / `AmiiboTab` 界面中文化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（次级批 2：日志选择、构建日志分享、按键映射编辑器、高级开关页、游戏内 amiibo 页：5 文件）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 次级第 1 批完成后，继续处理剩余组件与面板文案；本批聚焦日志/分享链路、手柄映射、高级设置与 amiibo 面板。

## 改动
- **`ui/LogChoice.java`**：步骤词（检查游戏文件/转换游戏代码/查找着色器/为本手机生成着色器/收尾）、旧日志步骤词兼容中英、时间句（今天/昨天/M 月 d 日/yyyy 年 M 月 d 日）、耗时（秒/分钟/小时）、运行结束状态（已停止/崩溃/已结束/以错误结束/已关闭）、构建进度与失败句（已停止/已停止响应/空间不足/未经测试版本/需要 DLC/文件缺失/无法读取/无法使用等）、job.json 状态句；日志解析前缀保持英文并兼容中文前缀（`fork-i18n-ok`）。
- **`ui/BuildLogUi.java`**：构建日志面板标题/内容说明/错误句/按钮（分享/保存到文件夹/取消/确定）、分享 Subject 与选择器标题、保存与读取错误、分享日志选择（最新一次游戏运行/最新构建/更旧的一次构建）、游戏停止/图形自检名称；日志与内部异常保持英文。
- **`app/PadMapUi.java`**：默认/本游戏编辑范围说明、未按键提示、按键映射标题与保存/恢复默认/取消、按下/已是/互换/已设置/已更改句、按键显示名（＋/－/无/上/下/左/右/摇杆按下/十字键/请按）与无障碍描述。
- **`app/AdvancedPage.java`**：高级页头/全部重置/说明、搜索提示、实验性/开发者开关、空态提示、自动/保存/已改/实验性/适用情况/设置于/来自设置、数值范围提示与不接受值提示。
- **`amiibo/AmiiboTab.java`**：搜索提示、当游戏寻找 amiibo 时选项（推荐我的一个/只让这个标签页亮起/立刻放上上次用的那个）、说明、状态句（游戏正在寻找/选一个来放置/在台座上/已就绪/尚未请求）、取下动作、分区头（你的/适用于此游戏/全部 amiibo）、空态与卡片描述、无支架提示。
- 测试适配：`LogChoiceJvmTest`、`test_share_log_choice.py`。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**med**。上游 30 天：`LogChoice` 5 次、`BuildLogUi` 6 次、`PadMapUi` 4 次、`AdvancedPage` 5 次、`AmiiboTab` 4 次。
- 同步预案：
  - `LogChoice` 的日志解析依赖英文状态码与进度前缀（Trying anyway/Paused/Checking/Finishing graphics setup 与旧英文步骤词），保持中英双匹配；`Prepare.STEP_TEXT` 与 `BuildListener` 失败码改动需同步。
  - `LogChoiceJvmTest` 断言的是中文句，英文旧日志兼容由实现侧的 `OLD_STEP_TEXT_EN` 覆盖。
  - `PadMapUi` 的按键字符（SWITCH_NAMES 的 +/− 等）保持符号比较，仅显示文案中文化；`PadMap.label` 的英文摘要待 PadMap 批次。
  - `AdvancedPage` 的 `AdvancedSettings` 行名称/含义/选项标签多来自高级表，待其批次统一。
  - 既有遗留失败仍在：`test_amiibo_host`（MainActivity 旧英文断言）、`test_smooth_experience`、`SavesFolderJvm` 等。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 50s，EXIT=0**（2026-12-26）。
- 相关测试：`test_share_log_choice`（含 LogChoiceJvmTest）、`test_amiibo`、`test_controllers_page`、`test_ingame_menus`、`test_first_import`、`test_settings_search`、`packer.tests.test_android_build_log`、`test_cheat_loader` 共 104 tests，仅既有 `test_amiibo_host` 失败；适配后相关 86 tests 全部通过。
- 覆盖率（同文件口径）：`LogChoice` 9→56/57、`BuildLogUi` 0→27/28、`PadMapUi` 0→26/26、`AdvancedPage` 0→26/32、`AmiiboTab` 0→25/28；整体 5,637→**5,788/9,496（61.0%）**，文件分布 54/45/286 → **57/46/282**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（5 个源码 + 2 个测试/JVM 测试 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: LogChoice, BuildLogUi, PadMapUi, AdvancedPage and AmiiboTab (secondary batch 2)`）
