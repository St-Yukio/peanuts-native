# ADR 0033: P5-1 卸载安全 + 原始文件识别（模块 J `GameUninstall` + 模块 F `Originals`）

## 状态
active（2026-12-26）

## 批次与模块
P5-1（卸载安全 + 原始文件识别）/ 模块 J（卸载）+ 模块 F（`Originals` 原始文件识别/可删判定）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 官方 0.2.3 只有「从列表移除」：只删列表条目，不清理构建产物/原始文件/存档，也没有安全卸载流程。
- 改版 c443–c450 新增完整的卸载流程（`ui/GameUninstall` 1205 行）与原始文件识别/可删判定（`build/Originals` 546 行）：
  - 卸载确认框单独列出原始游戏文件（本体原件/升级包/DLC），默认不勾；不勾只删构建产物，源文件保留；完成后提示释放空间与保留文件。
  - 合集/共用源文件/共用 pack 目录/公共存档容器/前缀同名存档/SD 卡 Mod 数据等防误删；支持“同时清理存档”、默认清理在线下载金手指来源；构建后询问删原件（`afterBuild`）。
  - `Originals` 同时为 `LibrarySettings` 释放空间/构建后清理提供原件分类；`NoMedia` 提供 `.nomedia`/公共存档容器判定（`NoMedia` 为 P5-4 的底层工具，本批先移植其纯工具部分，`NoMediaGuard` 主体仍属 P5-4）。
- 本批按 `fork/plans/2026-12-26-replication-and-p5/2026-12-26-P5-build-uninstall-pure-builtin.md` 的 P5-1 实施。

## 改动
- **新增类**：
  - `ui/GameUninstall`（c450 版；卸载确认/原件清单/存档与下载金手指清理/构建后删原件提示/卸载执行与结果提示）
  - `build/Originals`（c450 版；原始文件识别、可删判定、共用检测、存档兄弟/容器判定、构建产物分类）
  - `NoMedia`（c450 版纯工具部分：`.nomedia` 写入、公共存档容器名、受保护根判断等；`NoMediaGuard` 待 P5-4）
- **适配（改版依赖未移植模块时的处理）**：
  - `GameUninstall`/`Originals` 去掉 `SyncHub` 引用：不再显示“两版共用构建产物”提示、不调用 `SyncHub.buildGame/tombstone`（构建目录清理仅按 `PeanutsPrefs.buildGameDirs`），`Originals` 用 `".build.lock"` 常量替代 `SyncHub.BUILD_LOCK`。
  - `GameUninstall` 重写反编译损坏的 `deleteGame`（清除重复/不可达分支，保持原件/共用/存档/构建产物/缓存/日志/图标清理与结果提示逻辑）；简化 `clearDownloads`：删除 `origin=fetch` 的在线来源并记录清理数量/失败（未移植 `CheatsBridge.keepToggles` 的逐条开关重算，现有开关残留无对应来源时不影响使用）。
  - `GamePagePort` 新增卸载辅助方法：`saveFolders`、`sharingGames`、`busyWhy`（省略同步锁/StorageUi 检查）、`removeListed`、`forgetTitle`、`isNup`、`appSaveFolder`、`appVariantPacks`；`removeListed` 不调用未移植的 `Aliases.forget`/`SyncHub.tombstone`。
  - `PeanutsPrefs` 新增 `uninstallAskSave`/`uninstallSaveDefault`/`buildDoneAskOriginal`/`buildDoneOriginalDefault`（默认值与 c450 一致）与 `forgetTitle`（清 `t.<TITLE>.` 前缀设置）。
  - `CheatSources`：`addFetched` 写 `origin=fetch`，新增 `fetchedSources`/`removeFetched`（只清理在线/一键载入来源，手动导入保留）。
- **接入**：
  - `MainActivity.gameTab`（Storage 区底部）新增「卸载游戏」危险按钮 → `GameUninstall.ask(this, titleId, name, gameDir, packDir, () -> page(false))`；保留官方「从列表移除」。
  - `GamePage.storage()`：识别「卸载游戏」按钮（原逻辑只挂载最后一个 Button，导致新增按钮被丢弃），在文件区底部依次挂载「卸载游戏」「从列表移除」。
  - `Library.listener.done` 构建成功时延迟调用 `GameUninstall.afterBuild(a, titleId, name)`（构建后询问删原件/默认策略；`Originals.afterBuildMode`）。
  - `LibrarySettings` 设置页加入「卸载时询问存档 / 不再询问时清理存档」「构建后询问删原件 / 不再询问时删除原件」四个开关（默认值与 c450 相同）。
- **测试**：新增 `tests/test_uninstall.py`（入口/原始文件/NoMedia/偏好/设置/GamePagePort/CheatSources 接入断言）。

## 冲突风险与同步预案
- 冲突风险：**medium-high**。`MainActivity`/`Library`/`LibrarySettings`/`GamePagePort` 是上游高频文件；`GameUninstall`/`Originals`/`NoMedia` 为新增文件（低）。
- 同步预案：
  - 上游合并后保留新增类；检查 `MainActivity.gameTab` 的「卸载游戏」按钮与 `Library.done` 的 `afterBuild` 调用是否仍在；`GamePagePort` 的卸载辅助方法若上游已有同名/等价方法则合并。
  - 后续模块 C（SyncHub）移植后：补回 `GameUninstall` 的两版共用构建产物提示/`buildGame` 清理/`tombstone` 与 `Originals.BUILD_LOCK`；模块 F（Aliases）移植后在 `GamePagePort.removeListed` 补 `Aliases.forget`。
  - `NoMedia` 已提前移植工具部分；P5-4 实现 `NoMediaGuard` 时直接复用并仅跳过已暂缓的 `companionRoot()` 隐藏分支（见 DEFERRED 文档 §1.4）。
  - 测试中不要实际执行卸载；实机需用确认框验证默认保留原件/存档、取消不删任何内容。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- `run_gradle_compile.sh`：BUILD SUCCESSFUL in 46s，EXIT=0。
- `python -m unittest tests.test_uninstall`：5 tests OK。
- 既有测试：`test_save_folder test_user_saves test_library_settings_busy test_game_page` 56 tests OK（1 skipped）。
- 实机（`adb` 1200x2608，`dev.yukio.peanuts` native 包）：
  - 游戏页 → 文件区底部显示「卸载游戏」与「从列表移除」两个按钮（`GamePage` 挂载修复后确认）；
  - 点击「卸载游戏」弹出确认框：列出原始游戏文件（马里奥奥德赛.xci 5.6 GB，默认不勾）、存档路径、两个默认未勾选的清理选项文字、取消/卸载按钮；点「取消」退出，无任何删除；
  - 设置 › 游戏库（向下滚动）显示「卸载时询问存档 / 不再询问时清理存档（保留存档）」「构建后询问删原件 / 不再询问时删除原件（保留原件）」四个开关；
  - 未执行真实卸载确认（避免删除用户数据）。

## 回滚
- `git revert` 本批提交（新增 3 类 + 辅助方法/接入/测试/ADR/docs）。

## 相关提交
- P5-1：`uninstall: port safe game uninstall (GameUninstall) and originals (P5-1)`
