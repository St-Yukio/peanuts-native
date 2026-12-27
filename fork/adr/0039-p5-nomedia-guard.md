# ADR 0039: P5-4 无媒体防护（`NoMediaGuard`；`PureMode` 移入暂缓）

## 状态
active（2026-12-27）

## 批次与模块
P5-4 / 模块 H（无媒体防护；`PureMode`/纯净版暂缓）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）；已合入 `main` `075173975`（v0.2.3-2）

## 背景与动机
- c450 在 `NoMedia`（P5-1 已提前移植工具部分）之上增加 `NoMediaGuard`：把应用存档/工作目录/构建产物/共享存档容器写 `.nomedia`，并通知 `MediaScannerConnection` 让相册/媒体库不再收录；同时在每进程启动后台保护外部 files/cache，主进程按本机设置与游戏列表全量扫描。
- 按用户确认：P5-4 **只做 `NoMediaGuard`**，`PureMode`/纯净版（开关、三种变体、`PadChannel`/`PadHaptics` 的 `PureMode.on()` 分支、`peanuts_pad_rumble` 打包）移入暂缓；同时把 `CheatGuard`/`Pchtxt` 也移入暂缓。

## 改动
- **新增 `app/src/main/java/dev/peanuts/NoMediaGuard.java`**（按 c450 逻辑重写）：
  - `hide(Context, File)` / `hideSaveContainer(Context, File)`：调用 `NoMedia` 写 `.nomedia` 后 `MediaScannerConnection.scanFile` 重扫；
  - `protectApp(Context)`：daemon 低优先级线程；保护 `getExternalFilesDir(null)`/`getExternalCacheDir()`；仅主进程（`Application.getProcessName()` 不含 `:`）执行 `sweepKnown`：
    - `PeanutsPrefs.buildDirs` 下 16 位标题 ID 目录；
    - `Games.load(context)` 各游戏：父目录 `save-backups`，以及游戏 home 的 `mods`/`save-backups`/`<ID>-work`/`<ID>-work/peanuts`；
    - launcher prefs（`SyncKeys.LAUNCHER`）中 `folder_save_*` 公共存档容器与 `folder_pack_*` 的 `peanuts` 目录；
    - `PeanutsPrefs.gameDirs` 下 `sweepPeanutsSubdirs`（`save-backups`/`mods`/含 `NspDirect.MANIFEST` 的 `direct`/各 `-work` 与 `-work/peanuts`）及其一级非隐藏子目录。
  - **暂缓的伴侣分支**：不调用 `Games.Entry.companionRoot()` 隐藏伴侣目录；不修改 `companion/Installer` 的安装提取流程。
- **`companion/Games.java`**：按 c450 将 `Games`、`Entry`、字段（`titleId/name/gameDir/packDir`）、`companionRoot()`、`load(Context)` 由包内可见改为 `public`，供 `NoMediaGuard` 读取启动器游戏列表（不改行为）。
- **接入点（对齐 c450）**：
  - `app/NxApp.java`：`onCreate()` 每次进程启动调用 `NoMediaGuard.protectApp(this);`；
  - `app/SaveGuard.java`：游戏保存自动备份成功后调用 `hideSaveContainer(a, to)`；
  - `app/SaveUi.java`：备份存档成功、删除存档成功两处调用 `hideSaveContainer(a, to)`；
  - `build/BuildService.java`：直接 NSP/XCI 导入完成后 `hide(this, directDir)` 与目标目录 `hide(this, destination)`；`stepPrepare` 后 `hide(this, work)`（`Upstream.workOf`，含反射异常兜底）与目标目录 `hide(this, destination)`。
- **暂缓文档**：
  - `2026-12-26-DEFERRED-companion-kits.md` 标题/状态扩展为暂缓功能归档；新增 §5「PureMode / 纯净版」（`PureMode`、三变体/签名、`PadChannel`/`PadHaptics` 6 处 `PureMode.on()`、`peanuts_pad_rumble` 打包、入口隐藏）与 §6「CheatGuard / Pchtxt」（c450 中未完整接线/无引用，仓库已有 `ModImporter`/`ModBuild`/`packer/ips.py` 替代）；
  - `2026-12-26-P5-build-uninstall-pure-builtin.md`：P5-4 改为只做 `NoMediaGuard`，分支/排期改 `mod/p5-nomedia`，§6 纯净版决策标暂缓；
  - `2026-12-26-PLAN.md`：模块 B/H 行、P4/P5 行、进度总表与暂缓条目更新；
  - `fork/adr/0032-p4-b-i-online-cheats-mods-share.md`：追加 `CheatGuard`/`Pchtxt` 移入暂缓说明。
- **测试**：新增 `tests/test_nomedia_guard.py`（`NoMediaGuard` 方法/依赖、`companion/Games` 可见性、`NxApp`/`SaveGuard`/`SaveUi`/`BuildService` 调用点、`Installer`/`companionRoot` 暂缓边界、文档暂缓记录、`NoMedia` 工具契约）。

## 适配说明（与 c450 的差异）
- 跳过 `NoMediaGuard.sweepKnown` 的 `hideInto(entry.companionRoot(), set)` 与 `companion/Installer.extractAndActivate` 的 `NoMediaGuard.hide(context, file2)`（双屏伴侣分支暂缓，DEFERRED §1.4）；其余路径与 c450 一致。
- c450 计划的 `Library`/`MainActivity`/`GameActivity`/`Folders`/`SettingsPage` 经核对没有直接 `NoMediaGuard` 调用，本批不改；`NoMediaGuard` 在 c450 中仅有 `NxApp`/`SaveGuard`/`SaveUi`/`BuildService`/`companion/Installer` 五处引用。

## 冲突风险与同步预案
- 冲突风险：**medium**。`NxApp`/`SaveGuard`/`SaveUi`/`BuildService` 为上游高频文件；`NoMediaGuard` 为新增文件；`companion/Games` 仅可见性变化。
- 同步预案：合并上游后保留 `NoMediaGuard.protectApp` 在 `NxApp.onCreate` 的调用与 4 个接入点；上游若自带媒体防护以其实现为准并保留 `NoMedia`/`NoMediaGuard` 的 `.nomedia` + 重扫语义；伴侣分支恢复时再补 `entry.companionRoot()` 与 `Installer` 两处隐藏。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- `bash run_gradle_compile.sh`：BUILD SUCCESSFUL。
- `tests.test_nomedia_guard`、`tests.test_uninstall` 通过；相关既有测试通过。
- 真机验证由用户手动执行（native 包路径见交付说明）：应用/构建/存档目录出现 `.nomedia`，相册媒体库不收录；伴侣包目录按暂缓保持现状。

## 回滚
- `git revert` 本批提交（`NoMediaGuard` 新类、`companion/Games` 可见性、4 个接入点、暂缓文档调整、测试/ADR）。

## 相关提交
- P5-4：无媒体防护 `NoMediaGuard`（`PureMode`/`CheatGuard`/`Pchtxt` 移入暂缓）
