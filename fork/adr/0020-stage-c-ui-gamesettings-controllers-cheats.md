# ADR 0020: 阶段 C 批 3l——`GameSettings` / `ControllersActivity` / `CheatsPage` 三页面中文化

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3l，游戏设置 / 手柄设置 / Mod 与金手指页：3 文件）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 按每批 3 文件节奏推进：本批为游戏设置页 `GameSettings`、手柄设置页 `ControllersActivity`、`CheatsPage`（Mod 与金手指）。

## 改动
- **`app/GameSettings.java`**：
  - 着色器更新卡（着色器有可用更新/说明/更新着色器）；标签（性能/游戏/存档/存储）；Switch 2 版开关与说明；`仅对此游戏生效。默认跟随“设置”。`；推荐卡（针对本机的推荐、推荐/自定义、使用推荐确认与提示、按“推荐”即可恢复/保留你自己的值…）。
  - 分区（画面/速度/游戏选项/控制/高级）与说明；全部行标题、says 说明、badge（实验性）与 note（体感/GPU 计时）；`需要重新准备：要为游戏代码打补丁（存储 › 重新准备）`、`开启来源：`、`搜索所有开关；每项初始为自动`、`N 项`、`无`/`N 行：`、`恢复默认设置`/`恢复默认 ·`/重置确认、高级折叠（收起/显示 N 项、无障碍描述）。
  - 全部选择对话框：分辨率/窗口/3D 场景/显示/画面比例/帧率上限/额外环境/GPU 计时/游戏语言/控制器布局/超分辨率/帧生成/FSR 锐度/CRT 滤镜/动态清晰度/体感灵敏度（稳定·清晰/较慢·较快/更柔和·更锐利）、推荐/默认/游戏自带/按分段·按提交、`需重新准备` 尾注、保存/清空/取消/完成。
- **`controllers/ControllersActivity.java`**：
  - `connectedShort`/`summary`（未连接/已连接 N 个/…是玩家 N）、页面标题与空状态、各提示与行（测试每个按键、手柄类型、按钮、重新设置/开始设置、摇杆、死区/范围、震动/动效、游戏中震动、所有游戏通用的按键映射等）。
  - 按钮/映射页（重置、布局、游戏里 A 键是、标着 A/最下面/最右边、无、按你想要的键、十字键/主界面/打开游戏菜单、捕获提示全文）、`WHAT`（多数游戏里是「确认」/返回/左摇杆按下/右摇杆按下）、测试页（测试每个按键/随便按一个键/按住…可以离开/这张图上没有的按键）、摇杆页（左/右摇杆、松手时停在中心/偏一点已被死区吃掉/正在推、反转右摇杆上下左右、死区/范围说明）。
  - 设置流程（设置 X、返回/跳过/它上面是符号，没有字母/取消、步骤/按 A/N / 共 N、手柄已断开/重新连接…、按键提示、全部就绪，试一下。、你按的每个键都会亮。按住 B 结束。、重新设置/完成）、结果与保存清单（Peanuts 为这只手柄保存的内容、布局/按钮/找到 N 个，跳过 N 个/摇杆各状态/十字键/震动与体感/有震动·无震动/有体感·无体感/来自手柄·来自本机·这只手柄没有、游戏里 A 键是、下次连上的「…」…、`本机`）。
  - 保留英文/内部键：`PadKind`/`PadSetup` 等返回值与 `"north"/"east"…` 部件名、`"segment"`；`motionLine().equals("来自手柄")` 与 `"震动与体感".equals(...)` 判断加 `fork-i18n-ok`。
- **`mods/CheatsPage.java`**：
  - summary（请先准备好游戏…/从本设备添加/N / 共 N 个金手指 已开启/个 Mod/来自本设备的金手指与 Mod）、`count()` 去英文复数、标签（金手指 N/Mod N）、添加按钮。
  - 游戏内显示开关与说明、空状态、`金手指是按游戏版本制作的…`、各提示（立即生效/被修改数值随存档保存、版本提示、迁移/更新准备说明、致谢、在此已关闭/不受支持、始终开启、还原代码省略、已停用、仅限它自己的版本/此处不可用/已迁移）。
  - 来源与详情（来自你的压缩包/文件夹/之前添加的/文件、来自 Mod/应用自带、制作于…查找位置/逐个查找过位置、为 … 而做…、来自 … 位于 …、这里也用/仅用于 …、关闭）、来源面板（适用于另一版本、游戏为该版本时才会生效、保存为 ZIP 及说明、停用/启用/移除、无法停用/启用/移除提示）、移除确认（移除「…」？及其下两句）、Get mods 标题。
  - Second screen 说明（在游戏中显示/Mod 与金手指/金手指与 Mod 标签页（仅本游戏）…、来源说明、开启/立即生效/停用/启用/详情/全部关闭）。
  - 保留英文：`CheatSources`/`CheatFile`/`MncfWords` 等内部键与 `fromWords` 前缀判断改为中文并标 `fork-i18n-ok`。
- 测试适配：
  - `tests/test_controllers_page.py`：所有游戏通用的按键映射/测试每个按键行/震动找手柄；
  - `tests/test_touch_controls.py`：GameSettings 的「屏幕控制器」断言；
  - `tests/test_frame_generation_choice.py`：MainActivity `pick("帧生成"…)` 与 GameSettings `choose(a, "帧生成 · …")`；
  - `tests/test_settings_sections.py`：`connectedShort` 新句。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**med**。上游 30 天：`GameSettings.java` 5 次、`ControllersActivity.java` 4 次、`CheatsPage.java` 2 次；测试 `test_cheat_loader.py` 7 次、`test_settings_sections.py` 5 次。
- 同步预案：
  - `GameSettings` 大量显示值来自 `Prefs.DISPLAY_NAMES`/`WINDOW_NAMES`/`WINDOW_SHORT`、`Recommend`、`GameUpscaler.MODES`、`DlssTune`、`CrtFilter`、`Lsfg`、`FrameGenChoice`、`GameLanguage`、`Profile`、`PadMapUi`、`KitLayouts`：这些类批次汉化后需回看拼接是否通顺并同步测试。
  - `ControllersActivity` 的 `PadView.kind`/`PadSetup.partName`/`Rumble names` 等仍英文；`test_controllers_page` 的文本规则检查（禁 `—`/`…`/`!` 等）对新译文继续生效。
  - `CheatsPage` 的 `CheatSources`/`MncfWords`/`CheatImportUi` 等类批次：`fromWords` 中文前缀判断与 `startsWith("来自")` 必须同步。
  - 既有遗留失败（`test_smooth_experience`、`test_cheat_loader` 的 SettingsSections 旧断言、`test_controllers_page` 的 Controllers 入口旧断言、`test_peanuts_tab`、`test_amiibo_host`）待单独修。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning（`ControllersActivity`/`CheatsPage` 共 4 处 `fork-i18n-ok`）。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 1m 1s，EXIT=0**（2026-12-26）。
- 相关测试：
  - `test_frame_generation_choice` + `test_touch_controls`：27 tests OK；
  - `test_controllers_page.Source.test_page/test_test_every_button/test_texts` + `test_settings_sections.Wiring.test_controls_card_counts_controllers`：OK；
  - `test_cheat_loader`、`test_game_page`、`test_mod_catalog`、`test_icons`：38 tests 中 37 通过，唯一失败为既有 `test_cheat_loader` 的 SettingsSections 旧英文断言（`new Group("In-game panel", …)`）。
- 覆盖率（当前脚本口径）：`GameSettings` 0→160/170、`ControllersActivity` 0→139/141、`CheatsPage` 0→82/128（未命中为改版新增在线获取/收藏/迁移等新功能）；整体 3,005→**3,386/9,496（35.7%）**，文件分布 33/28/324 → **35/29/321**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（3 个源码 + 4 个测试 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: GameSettings, ControllersActivity and CheatsPage (batch 12)`）
