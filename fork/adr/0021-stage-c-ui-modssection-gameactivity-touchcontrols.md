# ADR 0021: 阶段 C 批 3m——`ModsSection` / `GameActivity` / `TouchControls` 三处界面中文化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3m，Mods 区 / 游戏运行时 / 屏幕控制器视图：3 文件）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 每批 3 文件节奏：本批为游戏设置里的 Mods 区、`GameActivity` 的运行时提示与就绪检查、`TouchControls` 的编辑器与对话框文案。

## 改动
- **`settings/ModsSection.java`**：Mods 行/空状态、chips（未读取/下次启动/已构建/需要构建）、Mod 套件、获取 Mod、正在安装/删除提示、更改顺序、安装 Mod…、文件应用到（游戏本体/DLC/未安装）、`what()`（文件/ DLC 文件/ SD 卡文件/金手指/代码：需要带 Mod 的构建/空/添加到了游戏无法读取的位置…）、启用/停用 toast、Mod 顺序与上移/下移、保存/删除确认、删除中/删除失败提示、安装/更改/转换/更新/再次添加的确认与等待提示、variantProblem 两个版本提示、无法构建/没有可构建内容/钩子模块、构建含 Mod 版本状态与按钮、失败/完成 toast。
- **`app/GameActivity.java`**：游戏内面板把手/暂停提示/后台被停提示/副屏恢复与隐藏提示、就绪检查（检查 GPU 行、缺少/黑屏/警告句、Android 12 说明、详情/不再显示/返回/就绪检查/关闭/复制报告、GPU/内存行）、prod.keys 缺失、无法启动、正在运行提示、存档占用、`capLabel`/`capNote`（游戏自带、重启应用、实验性、切换生效）、`当前：`、面板提示（手柄/菜单）、主机模式 note、存档相关错误与 toast（恢复未完成、无法创建、存档文件夹不可用、复制成功/失败、更新前后首次启动备份失败）。
- **`app/TouchControls.java`**：编辑器工具栏 `TOOL`/`BAR`、`MODE_NAMES`/`STICK_NAMES`/`PRESS_NAMES`、控件名（左右摇杆/十字键/主界面/截图）、按压方式（默认/保持/连发/宏）、连发速率与对话框、空间不足提示、宏步骤列表与步骤对话框（按住/等待/毫秒/按键/移除）、布局列表（所有游戏通用布局/要编辑的布局/另存为/移除/保存）、外观/颜色/形状/按钮对话框、重置布局确认、`试一试`/此游戏/所有游戏/编辑提示、十字/圆形/按键/删除、配色标题与关闭。
- 测试适配：`test_mod_play_gate`（等待句）、`test_touch_controls`（编辑器标签/另存为/配色/布局提示/色板）、`test_save_folder`（GameActivity 存档文件夹错误前缀）。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**high**。上游 30 天：`GameActivity.java` 21 次、`TouchControls.java` 17 次、`ModsSection.java` 5 次；`tests/test_touch_controls.py` 17 次。
- 同步预案：
  - `GameActivity` 大量日志/原生 note 保持英文（`[nxlaunch]`、`Native.note`、`saveNote`/`saveHow` 诊断值），只翻译玩家可见句；`DefaultSaves.NOT_STARTED` 等外部常量待各自批次切换。
  - `Readiness`、`MaliDriver`、`ReadinessActivity` 等外部类文案未汉化：其拼接句后续批次需回看。
  - `TouchControls` 的 `ControlsDoc`/`Presets`/`Colors`/`BottomScreen` 等依赖保持原样；`test_touch_controls` 的文本规则（禁 `—`/`…`/`!` 等）继续适用。
  - `ModsSection` 的 `ModStore`/`ModKitUi`/`ModImportUi`/`ModCatalogUi`/`ModdedBuild` 返回值仍英文；`ModKitUi` 批次需同步 Mod 套件的值格式。
  - 既有遗留失败仍待单独处理（`test_smooth_experience`、`test_cheat_loader`/`test_controllers_page` 的旧 SettingsSections 断言、`test_peanuts_tab`、`test_amiibo_host`、`test_issue_forms`、`test_companion_beside` 等）。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：首次因 `ModsSection` 注释吞掉 `{` 失败，修复后 **BUILD SUCCESSFUL in 49s，EXIT=0**（2026-12-26）。
- 相关测试：`test_mod_play_gate`、`test_touch_controls`、`test_save_folder.ThirdReview...` 共 34 tests OK；`test_touch_controls` 21 tests OK；13 模块回归 131 tests 中 4 failures，除 `test_save_folder`（已修）外为既有遗留（`test_save_folder.Jvm` 环境、`test_save_folder.Words` FolderKind 英文断言、`test_companion_beside` Companion beside 旧断言）。
- 覆盖率（当前脚本口径）：`ModsSection` 0→110/128、`GameActivity` 0→66/102、`TouchControls` 0→92/98；整体 3,386→**3,654/9,496（38.5%）**，文件分布 35/29/321 → **36/31/318**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（3 个源码 + 3 个测试 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: ModsSection, GameActivity and TouchControls (batch 13)`）
