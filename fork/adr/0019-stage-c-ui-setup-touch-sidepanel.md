# ADR 0019: 阶段 C 批 3k——`SetupPage` / `TouchPage` / `SidePanel` 三大页面中文化（每批 3 文件）

## 状态
active（2026-12-26）

## 批次与模块
P1-C（批 3k，首次引导 / 屏幕控制器 / 游戏内面板：3 文件）/ 模块 A（界面文案）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 按「每批 3 个文件」节奏推进剩余 UI 文案，本批选三张完整页面：首次引导 `SetupPage`、屏幕控制器设置 `TouchPage`、游戏内面板 `SidePanel`。

## 改动
- **`ui/SetupPage.java`**：
  - 欢迎/全部就绪、问题句（允许文件访问/添加你的密钥/添加你的固件/你的游戏放在哪？/让你的游戏保持更新？/找到 N 款游戏/正在查找你的游戏/你的游戏已设置好）、说明句（五小步、各步说明、完成句）。
  - 各步按钮（开始设置/允许访问/选择其他文件/选择/换一个/选择 prod.keys/前往密钥/稍后/继续）、状态芯片（已允许文件访问/已添加 prod.keys/固件已添加/请先添加密钥…/允许文件访问…/未读取…/稍后再添加密钥/固件…）、选项目录与 zip 说明、游戏文件夹芯片（添加文件夹/使用 Download 文件夹/使用或新建 Games 文件夹/更新和 DLC 链接）、构建套件开关与说明、正在设置 Peanuts Native。
  - Second screen 说明（欢迎/文件访问/密钥/固件/你的游戏/全部就绪的标题、当前/已允许/尚未允许/已添加/尚未添加/用途/构建游戏/查找你的游戏/游戏文件夹/更新与 DLC 文件夹/找到的游戏/密钥/固件/已添加/稍后/选择/返回等）；`place()` → `第 %d 步，共 %d 步`；`shortPath` 手机/SD 卡；`holds` 计数（个更新/个更新和/个 DLC）；`count()` 改中文量词格式。
  - 保留英文：`firmwareState()` 的 `startsWith("Reading"/"Copying"/"Firmware not added…"/"Waiting for file access")` 判定（`LibrarySettings` 尚未汉化，待其批次切中文并同步这里）；内部键与参数。
- **`app/TouchPage.java`**：
  - 页头/预览/布局卡（屏幕控制器、适用于所有游戏、本游戏自己的设置、点预览图…、编辑布局说明、有独立布局的游戏、显示哪些按钮、对齐网格/网格大小/取消/编辑器背景、分享卡 导出布局/导入布局）；显示卡（显示、自动/开/关说明、无操作后隐藏/秒/关、显示/隐藏按钮）；外观卡（大小/不透明度/适应屏幕/间距与偏移/配色/皮肤）；手感卡（按下时震动/震动/震动强度/按钮旁边的区域也可点/左右摇杆与模式说明/反转右摇杆上下左右/滑动灵敏度）；此游戏/重置卡（改用所有游戏的设置/重置控制器确认句）；摇杆与布局弹窗（右摇杆/左摇杆、空白/重置/关闭/请先启动一个游戏）；`SHIFT_WORDS`（左右间距/上下间距/左右偏移/上下偏移、更靠拢/更分开/左/右/上/下）、横屏/竖屏、间距与偏移/完成；震动弹窗（自定义：/短脉冲说明/震动/完成/自定义震动/最多 N 步/第 N 步/类型/强度/播放前等待/移除第 N 步/添加一步/试一试/保存）；背景、导出、导入（失败/确认全文、皮肤/配色/项目未导入、替换/使用/保存/使用皮肤）、`keep`/`keepKitControls` 备注（其皮肤/你自己的/其控制器设置未保留/此游戏没有或有 N 个控制器布局/保持原样/无法读取等）与 `room` 存储提示。
  - 保留英文：`PressFeel`/`EditorBackdrop`/`TouchSkins`/`Colors`/`Pnc`/`SkinZip` 等尚未汉化类的返回值；`from` 字段名、prefs 键。
- **`app/SidePanel.java`**：
  - `TAB_NAMES` → 性能/显示/控制/常规；标签无障碍「… 标签页，第 N / 共 M，已选中」、关闭面板描述；`TAB_NAMES` 与 `PanelLook`/`TouchControls.MODE_NAMES` 等外部名称保持调用。
  - 性能页（帧率/上限/游戏自带 N 帧/由游戏决定/低帧率时保持完整游戏速度/保持 60 帧/各 help 与说明、热限制/重启短语/「帧在此实际以 N fps…」/无上限/暂保持/下次启动/拖动上限等）；画面页（画面质量/主机模式/动态分辨率/分辨率 Preset 与自定义/高级/窗口/默认/同设置/超分辨率/动态清晰度/锐度与最强/帧生成 方式/目标/固定/显示帧数/运动细节）；游戏选项（此游戏/默认/下次启动）；显示页（性能监视器/显示项/样式与位置/画面/形状/适应·拉伸·填满/重启应用或退出填充/大小/位置 顶部·居中·底部/排列屏幕/滤镜/屏幕滤镜/同时应用到下屏）；控制页（手柄/按键映射/默认/N 项已改/震动/体感灵敏度 较慢·较快/虚拟按键/显示/不透明度/大小/编辑布局/在游戏上显示日志/玩家 1/无/自动/优先使用已连接的手柄…）；常规页（菜单/大小/文字/手感/每步震动/菜单音效/减弱动态效果/此游戏/启动时暂停/菜单作者：davdxpx）；刷新行 `当前：`。
  - 保留英文：`Native.fpsCapStatus` 解析串、`Prefs.*NOTE`/`HEAT_TEXT`/`DRS_NAMES`/`WINDOW_*`/`SCREEN_*` 等依赖未来批次的值、prefs 键与资源 id。
- 测试适配：
  - `tests/test_setup_steps.py`：`Setting up Peanuts Native` → `正在设置 Peanuts Native`；
  - `tests/test_touch_controls.py`：编辑器背景/屏幕控制器/皮肤/震动/震动强度/自定义震动/由更新版本创建等断言改中文；
  - `tests/test_ingame_menus.py`：每步震动/菜单音效/减弱动态效果。
- `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`、`fork/adr/README.md`、`fork/upstream-map.tsv`、Skill `references/inventory.md` 同步更新。

## 冲突风险与同步预案
- 冲突风险：**med–high**。上游 30 天：`SidePanel.java` 11 次（high）、`TouchPage.java` 6 次（med）、`SetupPage.java` 3 次（med）；测试 `test_touch_controls.py` 17 次、`test_ingame_menus.py` 14 次（high），合并时优先保留上游断言再改中文。
- 同步预案：
  - `SetupPage` 的 `firmwareState()` 英文前缀与 `LibrarySettings` 绑定：`LibrarySettings` 批次切中文后必须同步改这里的 `startsWith`，并同步 `test_setup_steps`。
  - `SidePanel` 大量显示值来自 `Prefs`/`TouchControls`/`DlssTune`/`GameUpscaler`/`PanelLook`/`CrtFilter`/`HudSettings` 等类：后续汉化这些类时，需一并检查 `SidePanel` 的 help/默认值拼接是否通顺（如 `noFill`、`screenRunsNote`、`MODE_NAMES`、`STYLE_NAMES`）。
  - `TouchPage` 的 `PressFeel`/`Pnc`/`SkinZip`/`TouchSkins`/`Colors`/`EditorBackdrop` 未汉化：这些类批次需注意 `TouchPage` 与其确认句/备注拼接（如 `PressFeel.describe`、`Skins.check`、`Pnc.read` 错误消息）。
  - `Lsfg.summary`、`FrameGenChoice.name`、`GameLanguage.label`、`PadMapUi.label`、`KitLayouts.label` 等仍为英文值（各自批次处理）。
  - 上游新增面板行/步骤时：保留其英文键与逻辑，仅补中文显示串，并按本文句法翻译。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 工作区根 `run_gradle_compile.sh`：**BUILD SUCCESSFUL in 57s，EXIT=0**（2026-12-26；首次编译因 `SetupPage.line` 替换多出一个大括号失败，已修正）。
- 相关测试（`test_setup_steps`、`test_touch_controls`、`test_ingame_menus`、`test_builds_page`）：**75 tests OK**。
- 12 模块宽回归共 200+ tests：发现 8 failures + 1 error，其中仅 `test_ingame_menus` 的 3 处英文断言属本批（已修）；其余 `test_smooth_experience`/`test_cheat_loader`/`test_controllers_page`/`test_peanuts_tab` 的失败来自此前 P1-B/3d 批次（Smooth Experience/Controllers/Learn shaders 等中文标签），为既有遗留，不属本批。
- 覆盖率（当前脚本口径）：`SetupPage` 0→87/98、`TouchPage` 0→162/164、`SidePanel` 0→141/150；整体 2,615→**3,005/9,496（31.6%）**，文件分布 31/27/327 → **33/28/324**。
- 未跑：上游全量测试（`discover`）、真机 UI 验证。

## 回滚
- `git revert` 本批提交（3 个源码 + 3 个测试 + ADR/PLAN/upstream-map/Skill）。

## 相关提交
- 本批提交（`launcher: Chinese UI strings: SetupPage, TouchPage and SidePanel (batch 11)`）
