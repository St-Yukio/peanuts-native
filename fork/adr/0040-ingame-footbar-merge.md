# ADR 0040: 游戏内菜单底栏合并（修复原版 0.2.3 空白遮挡，接线 `KeyWrap`）

## 状态
active（2026-12-27）

## 批次与模块
c442 UI 修复补漏（P1-C / 游戏内菜单；顺带完成 ADR 0037 留下的 `KeyWrap` 接线）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）；已合入 `main` `075173975`（v0.2.3-2）

## 背景与动机
- 原版 0.2.3 的快捷菜单底部固定栏（`Rail.foot`）在触屏/无手柄时始终可见，`help.setLines(2)` 固定两行高度且无内容，形成一大块深色空白遮挡（截图为原版英文界面的 Peanuts 页底部）。橙子版 c442 修复了此问题并把上游底栏（行说明 + 手柄 选择/返回）与橙子版自己的按键提示合并为一条、高度随内容走；同时让手柄提示在连着手柄时一直显示（手点后不再消失），并把金手指/Mod 页的按键说明（A 切换、Y 详情、X 全部关闭、L R 切页、B 关闭）放入固定底栏并自动换行（`KeyWrap`）。
- 仓库基线仍是原版旧 `Rail`（无 `keysBar`/`Rail.keys`，`KeyWrap` 只入库未接线），本批补齐。

## 改动
- **`ingame/Rail.java`**
  - 底栏改为随内容：`help` 初始 `GONE`，`help()` 按空/非空切换 `VISIBLE/GONE`；`foot` 初始 `GONE`，`buttons()` 只在有内容（手柄提示、页签自有键条、行说明）时显示，去掉 `help.setLines(2)` 造成的固定空白（保留两行高度上限避免抖动）；去掉“触屏时隐藏手柄按钮”的 `touch.getAsBoolean()` 判定（连着手柄即常显，对齐 c442）。
  - 新增内部 `keysBar`（底栏内、说明行下方）与 `Rail.keys(String[][])`：按 c450 样式绘制键帽 + 文案（等宽/高度随字长），用 `KeysFlowLayout` + `KeyWrap.layout(...)` 自动换行并垂直居中；`own()` 判定页签自有键条，显示时隐藏 选择/返回 按钮并让底栏按内容撑开。
  - 底栏布局采用 c450 的 `beside`/`stack`/`place`/`gap`：说明与 选择/返回 单行且放得下时并排，否则竖排（说明在上、按钮/键条在下）。
- **`app/SidePanel.java`**：每次 `build()` 开始调用 `InGamePanel.keys(this, null)` 清空上一页签的键条。
- **`app/InGamePanel.java`**：新增 `static void keys(SidePanel p, String[][] keys)`，转发到 `Rail.keys`。
- **`app/ModsPanel.java`**：两处 `ModsTab.Host` 匿名实现接入 `keys(...)`。
- **`mods/ModsTab.java`**：`Host` 增加 `default void keys(String[][] keys) {}`；去掉原来插入滚动内容的 `box.addView(keys(...))`，改 `host.keys(keyLegend(cheats > 0))`；原键条绘制改为 `keyLegend(boolean)`（文案沿用仓库中文：切换/详情/全部关闭/切页/关闭，无金手指时仅 切换/切页/关闭）。
- **测试**：新增 `tests/test_ingame_footbar.py`（底栏可见性/无固定高度/`keysBar`/`KeysFlowLayout`/`KeyWrap`/接线）；更新 `tests/test_ingame_menus.py` 的 `test_the_foot_names_the_buttons` 断言为新行为。

## 适配说明（与 c450 的差异）
- 仓库 `Rail` 为上游重排后的结构（无 `SidePanel` 传入的旧 `foot`），因此 `keysBar` 在 `Rail` 内部创建并加入新 `foot`，无需改 `SidePanel` 构造签名；行为对齐 c450。
- 键条文案沿用仓库现有「X 全部关闭」（c450 该位置为「X 收藏」，那是 c450 侧另有的收藏功能，不在本批范围）。

## 冲突风险与同步预案
- 冲突风险：**medium**。`Rail`/`SidePanel`/`InGamePanel`/`ModsPanel`/`ModsTab` 是上游 UI 高频文件；`test_ingame_footbar` 与 `test_ingame_menus` 保护关键行为。
- 同步预案：合并上游后保留底栏按内容显隐（空说明/无手柄按钮时 `foot=GONE`）、手柄按钮常显、`keysBar` 与 `KeyWrap` 换行；若上游自带键条/底栏实现，以其结构为准并确保「不再出现原版空黑块」。

## 验证
- `scan_literals --working`：0 error / 0 warning。
- `run_gradle_compile.sh`：BUILD SUCCESSFUL。
- `tests.test_ingame_footbar`、`tests.test_ingame_menus.Rows.test_the_foot_names_the_buttons`、`tests.test_p5_build` 通过。
- 真机验证由用户执行（release 包构建并安装后检查 Peanuts 页底部黑块消失、金手指/Mod 页底栏键条显示与换行、手柄提示常显）。

## 回滚
- `git revert` 本批提交（Rail 底栏与键条、SidePanel/InGamePanel/ModsPanel/ModsTab 接线、测试/ADR）。

## 相关提交
- ui: merge in-game menu foot bar and wire KeyWrap (c442)

## 上游 dev 合并记录（2026-12-30）
- 上游 `dev` `66f3dd106` 采取另一种简洁修法（无手柄隐藏底栏、暂时停用底栏说明文字）；本次合并保留本 ADR 的 c442 方案（说明行 + 手柄提示常显 + 键条 `keysBar`/`KeyWrap`），并将其重放到上游新 `Rail` 结构（Game 项、action、焦点逻辑）之上；`help`/`buttons`/`keys`/`KeysFlowLayout` 与 `tests/test_ingame_footbar.py`、`test_ingame_menus.py` 的底栏断言继续生效。
