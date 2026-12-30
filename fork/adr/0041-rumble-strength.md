# ADR 0041: 每游戏「震动强度」滑块 + Vibe 振动输出重做（旧版 0.2.1 功能移植）

## 状态
active（2026-12-27）

## 批次与模块
旧 0.2.1/0.2.2.1 工作区功能移植（游戏设置 › 控制 / 游戏内菜单 › 控制 / 游戏 rumble 输出）；对应旧版 `改动总览.md` 第 6–8、11 轮「每游戏振动强度 / Vibe 曲线与占空比 / 手柄 oneShot / 滑块预览」

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）；分支 `mod/rumble-strength` 从 `mod/ingame-footbar`（已含 P5-4 与 ADR 0040）切出

## 背景与动机
- 旧 0.2.x 中文版曾为游戏自身的 rumble 做过一套每游戏强度：`Vibe`（1.5 次方曲线、占空比波形、手柄 400 ms oneShot 续发、预览走手柄）+ 两个 0–100 % 滑块（游戏设置 › 控制、游戏内叠加层 › 控制）。yukio版基线 0.2.3 的 `Rumble` 是上游重构后的新结构（40 ms envelope + sqrt + `PadSetup.RUMBLE` 档位增益），没有每游戏强度，控制器页仍保留 关/弱/标准/强。
- 本次按用户 7 条要求移植：只调游戏自身 rumble（不动屏幕虚拟按键触感 `PressHaptics`/`PressFeel`、应用菜单 `Haptics`/`MenuFeel`）；每游戏独立；默认 20 %；滑动时即时反馈（连着手柄走手柄马达）；游戏设置与游戏内菜单两处入口；游戏内菜单样式与「体感灵敏度」一致。

## 改动
- **新增 `app/Vibe.java`**（`dev.peanuts.app`）：`STEP=5`、`DEFAULT_PCT=20`、`STEP_NAMES`（0%–100%）；`curve(pct)=(pct/100)^1.5`；`phoneAmp(raw,pct)` 手机振幅缩放；`padAmp(level,pct)` 手柄线性缩放；`onMs`/`offMs`（`on=4+round(8×curve)`，`off=max(2,min(200,round(on×(100−pct)/pct)))`）；`wave(lenMs,amp,pct)`（≥95 % 连续 oneShot，否则占空比 waveform）；`preview(ctx,ms,level,pct)`（90 ms 限流；带马达手柄走 `createOneShot(400, 255×level×pct/100)`，否则手机 `pulse`；0 % 静音）；`pad`/`motor`。
- **`app/Prefs.java`**：`rumblePct(c,titleId)` 读取 `rumble_pct@<titleId>`，未设回 `Vibe.DEFAULT_PCT`（20）；`rumblePct(c,titleId,pct)`；`"rumble_pct"` 加入 `GAME_SETTINGS`（游戏页「恢复默认设置」一并重置）。
- **`app/Rumble.java`**（按 0.2.3 新结构适配旧算法）：
  - 构造函数改为 `Rumble(Context c, String titleId)`；`GameActivity` 两处构造传 `id` / `titleId()`。
  - 每 40 ms tick 重读 `Prefs.rumblePct(context, titleId)`，实时生效。
  - 手机马达：`raw=round(255×sqrt(e.out))`，`amp=Vibe.phoneAmp(raw,pct)`；相对重发门槛 `least=max(2,round(amp×0.04))`；播放 `Vibe.wave(2_000, amp, pct)`（保留 `USAGE_MEDIA`）。
  - 手柄马达（Android 手柄振动器 / USB 手柄 `UsbPad` 马达）：`amp=Vibe.padAmp(e.out,pct)`（线性）；`createOneShot(400, amp)`；`PAD_RENEW_NS=250 ms` 续发；变化门槛 `max(2,round(amp×0.04))`；0 % 停止。
  - 去掉 `PadSetup.RUMBLE` 档位增益（`gain` 表与 `route()`/`tick()` 用法移除）；`phoneMotor()` 判手机自身马达（含内置手柄走手机马达的情况）。
- **`app/GameSettings.java`**：游戏 › 控制 ›「震动」下方新增「震动强度」内联滑块（与屏幕控制器 › 手感 ›「震动强度」同款控件）：`Ui.Setting` 标题行（值 `xx%`、说明「游戏振动在手机或手柄上的强弱；不影响屏幕虚拟按键的触感」，不可点击、无 chevron）+ 卡片内紧贴其下的 `SeekBar`（20 档 = 5 %/档，`max=100/Vibe.STEP`）；无对话框、无「默认」勾选；拖动时更新值、写 `Prefs.rumblePct` 并 `Vibe.preview(a, 70, 1f, pct)`。`StepSlider` 不改动（无额外重载）。
- **`app/SidePanel.java`**：游戏内 › 控制 ›「震动」开关下方新增 `k.notches(0, "haptics", "震动强度", "游戏振动在手机或手柄上的强弱。", strengthEnds, Prefs.rumblePct(act,g)/Vibe.STEP, i -> Vibe.STEP_NAMES[i], i -> { Prefs.rumblePct(act,g,i*Vibe.STEP); Vibe.preview(act,70,1f,i*Vibe.STEP); })`；两端词「较弱/较强」，与「体感灵敏度」同控件同写法。
- **`ui/GameAreas.java`**：控制组加入「震动强度」→ `haptics`；**`ui/GameHelp.java`**：补「震动强度」说明。
- **`controllers/ControllersActivity.java`**：移除控制器页「震动」关/弱/标准/强档位行、`rumble(d)`/`test(d,i)` 与相关状态字段；**`controllers/PadSetup.java`**：移除 `RUMBLE`/`RUMBLE_NAMES`，保留 `rumble` 字段仅用于解析旧存档。
- **测试**：新增 `tests/test_rumble_strength.py`（Vibe 纯数学 + 预览路径 JVM 桩测试 + 源码断言，含内联 SeekBar 行、无对话框/无默认勾选）；更新 `tests/test_controllers_join.py`（原 `PadSetup.RUMBLE[` 断言改为不再使用档位增益且走 `Vibe.wave`）。

## 冲突风险与同步预案
- 冲突风险：**medium**。`GameActivity`（21 commits/30d）、`SidePanel`（11）、`GameHelp`（6）、`GameSettings`/`GameAreas`（5）、`ControllersActivity`（4）是上游活跃文件；`Rumble`/`Prefs`/`PadSetup` 各 0–1。新增 `Vibe.java` 无冲突。
- 锚点符号：`Vibe.DEFAULT_PCT`、`Vibe.STEP_NAMES`、`Prefs.rumblePct`、`Rumble.phoneMotor`、`Rumble.vibratePhone`、`PAD_RENEW_NS`、`GameSettings.rumbleStrength(`、`SidePanel` 的 `"震动强度"` 行、`GameSettings` 控制卡内 `SeekBar`。
- 同步预案：上游若重构 `Rumble` 的 `Motor`/`Vib`/`tick`，保留「每 tick 读强度、手机走 `Vibe.wave`、非手机走线性 oneShot 400 ms/250 ms 续发」三条语义，按上游新结构重放；上游若自带每游戏强度设置，以其 key/UI 为准并删除本批 `Prefs.rumblePct` 与滑块行；上游若恢复控制器页档位，不覆盖本批的删除决定前先对照橙子版/旧版行为。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- `bash ../run_gradle_compile.sh`：BUILD SUCCESSFUL（EXIT=0）。
- `python -m unittest tests.test_rumble_strength`：8 项 OK（含 Vibe 曲线/占空比/预览桩 JVM 运行 `ok 33`）。
- `python -m unittest tests.test_game_page tests.test_ingame_footbar tests.test_settings_search tests.test_touch_controls`：通过。
- 既有与本批无关的失败（未改动的文件/断言，JDK PATH 跑 JVM 时暴露）：`tests.test_controllers_join.Jvm.test_state_and_kinds`、`tests.test_controllers_page.Jvm.test_plain_parts`、`tests.test_ingame_menus` 5 项、`tests.test_settings_sections` 3 项、`tests.test_settings_explain.Jvm.test_jvm`。
- 真机验证由用户执行（两个入口的滑块显示/拖动预览、手柄与手机马达手感、0 %/20 %/100 % 与重启后保持每游戏值）。

## 回滚
- `git revert` 本批提交（Vibe/Prefs/Rumble/GameActivity/GameSettings/StepSlider/SidePanel/GameAreas/GameHelp/ControllersActivity/PadSetup/测试/ADR）。

## 相关提交
- feat: per-game rumble strength with Vibe output rework (old 0.2.x port)

## 上游 dev 合并记录（2026-12-30）
- 上游 `dev` 引入 `GameActivity.startRumble()`（USB 手柄 Rumble 修复），构造统一改为 `new Rumble(this, titleId())`；`Rumble` 的 Vibe 曲线/每 tick `Prefs.rumblePct`/手柄 oneShot 逻辑与 `tests/test_rumble_strength.py` 断言已同步。
