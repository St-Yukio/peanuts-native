# ADR 0022: 阶段 C 批 3n——`MainActivity` 中文化与 `GameAreas`/`GameHelp` 行标题统一切换

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3n，主页/设置页 + 游戏页区域表与行帮助：3 文件）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 用户点名清单的收尾：`MainActivity` 是全应用剩余最大文案源（设置主页/关于/游戏管理/添加游戏/启动前对话框）。
- `GameAreas` 以「行标题」为键匹配 `GameSettings`/`MainActivity.gameTab` 实际构建的行；此前 `GameSettings` 已中文化，行标题仍是英文会导致区域归组失败。`GameHelp` 在批 3i 只翻了值、键留英文，需与本批一起切换。

## 改动
- **`app/MainActivity.java`**：
  - 设置页：「敲碎的花生：」、设置/显示分区、常见问答说明、屏幕控制器与外观/手感/性能/画面/控制/高级各行与执行句、推荐卡/测试者设置/ADB 控制开关及确认（开启 ADB 控制？/全文/开启）、关于（分支与许可说明、本应用内的游戏、未包含 LSFG/ZeroFG、仅发布版、此构建中没有、系统）、文件夹/存储/屏幕常亮/就绪检查/图形自检/分享日志/peanuts-native.dev/我的报告/报告更新/发送日志等设置项（含 `项` 计数、`新列表` 折叠）。
  - 游戏管理：Add game 引导与步骤、Problem 标题与原因（存档文件夹丢失/不可用/游戏的存档文件夹不在了/游戏文件丢失/构建尚未完成/尚未构建/没有构建/构建未完成/需要着色器/着色器需要再更新一次/存档文件夹与游戏文件重叠）、构建/着色器/代码更新状态行（就绪 · …）、修复/继续准备/准备着色器/准备按钮、存档/游戏文件/游戏包/更多分区与全部行（备份存档/恢复存档/导入存档/删除存档数据/保存路径/重新准备/准备中/导出游戏包…/导入游戏包…/文件夹/添加到主屏幕/再试一次/分享日志…/报告运行情况…/标题 ID/着色器/存档/从列表移除）。
  - 添加游戏/选包流程：允许文件访问、添加游戏选项、转储/包文件夹/文件选择器提示、复制到应用、Lossless.dll 安装 toast、文件夹与 .nup 错误句、扫描结果全文、替换/保留两者、未找到游戏包/选择游戏包文件夹、包与版本/无 RomFS、移除与删除副本确认、Switch 2 版无包提示。
  - 启动前对话框：存档/包占用提示、未测试版本/缺着色器/缺 Mod 构建/包无法启动/不带 Mod 游玩/建议使用 Turnip/更换驱动、游戏分辨率/帧生成选项/Lossless.dll、日志与诊断（构建失败/构建时/构建摘要/手机/还没有日志…）、面板打开提示、屏幕旋转选项（横屏/横屏固定/反向横屏固定/自动）。
- **`ui/GameAreas.java`**：区域标签与说明全部中文化（画面/Mod 与金手指/存档/游戏选项/控制/amiibo/双屏伴侣/构建/文件/帮助/Peanuts 联机/高级）；`MORE = "更多"`；全部行键改为中文；`HEADINGS` 同时保留英文与中文 heading 以兼容未迁移调用方；分组名中文化（驱动/画面/速度/游戏选项/控制/双屏伴侣/存档/准备/游戏包/本机/帮助/高级）；`BY_VALUE` 加入 `主机模式/掌机模式` 与英文兜底。
- **`ui/GameHelp.java`**：61 个 `ALL` 键与 `ACTIONS` 集合切换为中文（与 `GameAreas` 行标题一致）。
- 测试适配：
  - `GameAreasJvmTest`：区域标签/分组/行标题/heading 与行尾句号（`。`）断言；`GameHelpJvmTest`：中文行名、动作与修剪断言；
  - `tests/test_game_page.py`：图标提取正则兼容中文标题、`BY_VALUE` 解析限定段；
  - `tests/test_game_page_online.py`：Peanuts 联机标签；
  - `tests/test_builds_page.py`：`group(BUILD, "准备", "重新准备"…)`；
  - `SettingsSections.BY_VALUE` 屏幕旋转值改中文（自动/横屏/反向横屏），`SettingsSectionsJvmTest` 同步。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**high**。上游 30 天：`MainActivity.java` 16 次、`GameAreas.java` 5 次、`GameHelp.java` 6 次；`test_game_page.py` 5 次。
- 同步预案：
  - `GameAreas` 键与 `GameSettings`/`MainActivity` 行标题严格同步：任何改行标题的批次必须同步 `GameAreas.ROWS`、`GameHelp.ALL/ACTIONS`、`GameHelpJvmTest`/`GameAreasJvmTest`。
  - `SettingsSections.BY_VALUE` 的值前缀需与 `MainActivity` 旋转选项、`ScreenMode` 返回值一致。
  - `MainActivity` 仍调用 `Ui`/`AdvancedSettings`/`ReadinessActivity`/`SettingsPage`/`Library`/`DefaultSaves` 等外部类文案；其批次需回看拼接。
  - 已有既有测试失败（`test_amiibo`、`test_smooth_experience`、`test_cheat_loader`、`test_controllers_page`、`test_peanuts_tab`、`test_issue_forms`、`test_companion_beside` 等）待单独修。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 54s，EXIT=0**（2026-12-26）。
- 相关测试：`test_game_page`、`test_game_page_online`、`test_builds_page`、`test_touch_controls`、`test_settings_sections`、`test_setup_steps` 等均通过；15 模块宽回归 **165 tests OK**。
- 覆盖率（当前脚本口径）：`GameAreas` 0→86/89、`GameHelp` 70→110/121、`MainActivity` 0→252/315；整体 3,654→**4,032/9,496（42.5%）**，文件分布 36/31/318 → **38/32/315**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（3 个源码 + 6 个测试/JVM 文件 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: MainActivity, GameAreas and GameHelp keys (batch 14)`）
