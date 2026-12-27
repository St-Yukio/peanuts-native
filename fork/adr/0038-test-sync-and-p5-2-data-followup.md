# ADR 0038: 测试与数据收尾：P5-2 两游戏完整 profile/套件说明、check_game_ids 名称表豁免、P1 汉化后测试同步

## 状态
active（2026-12-27）

## 批次与模块
收尾修复（P5-2 遗留 + P1 汉化/中文名测试同步；无新功能）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- P5-2 只从 c450 打包 profile 反推了两个新游戏的 `game.tsv`、未导入完整数据；9 个 P5-2 新游戏没有 `kits/games` 版本记录；`test_first_import` 的 JVM 编译清单缺 `RegionalResolver.java`；P5-1 在 `GamePagePort` 直接引用 `PackImport` 触发 upstream 文件约束测试。
- P1 汉化 / 中文名批次后多处既有测试仍断言英文原串（`showSettings(a, "Folders"/"Builds")`、`t.name`、`"1 of 2"`、`BuildReuse` 英文句子、`PnkFeedClient`/`PnkTrust`/`KitRun`/`ModKits`/`PortInstall` 英文错误串等）；P1 手写 `GameNames.java` 的标题 ID 使 `check_game_ids` 把相关游戏判成 L3，`test_game_ids` 两项与 `game_levels` 期望不一致。
- `test_pnk_ui` 3 项与 P5-3 的 `KitVersions` 换行、`KitsPage.updateAll` 重写、`GamePage` 汉化文案不匹配（测试未随 P5-3 同步）。

## 改动
- **P5-2 数据补全**
  - `games/0100CD4012DCA000/`、`games/0100FC60185AE000/`：导入 c450 `tools.zip` 的完整 profile 文件与 `game.tsv`（含 `0100FC60185AE000/patches.py`；保留仓库重写的 `README.md`，不引入 `README.nx2android.md`）；两游戏的大表随后按 `scripts/tables.py sweep --base HEAD` 移出 `games/` 写入 `kits/tables/` manifest 与本地 store。
  - 删除 P5-2 移除火影美版后遗留的 `kits/tables/0100D2D0190A4000.tsv`（无对应 profile，`tables.py check` 报红）。
  - 两游戏 `README.md` 补 `games table row` 行（`sdk=10.4.1 | engine=Koei Tecmo KTGL`；`name=Mario + Rabbids Sparks of Hope, Asian release | sdk=13.3.5 | engine=Ubisoft Snowdrop`），并运行 `scripts/games_table.py` 重生成 `games/README.md`（补两行、移除已删的火影美版行）；`tests/test_games_table.py` 恢复通过。
  - `kits/games/<ID>.tsv`：9 个 P5-2 新游戏补 `1.0.0` 版本与摘要（`scripts/kits.py next` 草稿 + `kit_digest`）；`01003D100E9C6000`（巫师3 欧版）`1.0.3` 摘要更新为含 4.05 构建行的树并补说明「Builds version 4.05 too.」；`kits.py next --check` 全绿。
  - `packer/docs_patches.py`：`PATCH_LEDGER` 为 `0100FC60185AE000` 的两条 Snowdrop 补丁登记 `compat` 分类与证据说明。
- **约束与测试同步**
  - 新增 `app/src/main/java/dev/peanuts/pack/ImportGuard.java`（`busy(titleId)` 转调 `PackImport.busy`）；`GamePagePort` 改用它，保持 upstream 文件不出现 `PackImport`。
  - `scripts/check_game_ids.py`：`NOT_SHARED` 豁免 `app/src/main/java/dev/peanuts/GameNames.java`（本地化名称数据表，非共享决策代码）。
  - `tests/test_first_import.py`：JVM 清单加入 `build/RegionalResolver.java`，STUBS 补 `Context.getAssets()` 与 `AssetManager.open` 桩。
  - `app/src/main/java/dev/peanuts/build/PnkFeedClient.java`：`readBoundedStream` 流式超限错误统一为「响应超过了大小上限。」（与声明长度分支一致）。
  - `app/src/main/java/dev/peanuts/ui/KitVersions.java`：`e.run` 条件表达式恢复单行形式（保持 `i.have == null ? () -> KitAsk.get(` 测试断言）。
  - 测试断言同步：`tests/test_builds_page.py`（文件夹/构建）、`tests/test_build_queue.py`（`t.shown()`）、`tests/test_pnk_ui.py`（获取套件、`updateAll` 跳过 ownChange）、`tests/test_pnk_feed_client.py`（`KitRun.words` 中文化、`PnkTrust` 保存错误、`fetchKitToStage` 需要更新应用、feed 关闭/地址无效、大小上限）、`tests/test_mod_kits.py`（Mod 保持原样），`BuildQueueJvmTest`（`n / 共 m`）、`BuildReuseJvmTest`（中文句）、`ModKitsJvmTest`（Mod 套件错误串）、`PortInstallJvmTest`（中文错误前缀）。

## 冲突风险与同步预案
- 冲突风险：**low–med**。`games/` 新增 profile 数据来自 c450 包；`scripts/check_game_ids.py` 与 `packer/docs_patches.py` 是上游维护脚本，合并上游后保留 `GameNames.java` 豁免与 `0100FC60185AE000` ledger 条目；其余为测试同步。`GamePagePort` 的 `ImportGuard` 保持 upstream 文件零 `PackImport` 引用。
- 同步预案：上游若修正 `check_game_ids` 对数据表的处理，可去掉 yukio版 豁免；`0100CD4012DCA000`/`0100FC60185AE000` 进入上游正式游戏表时以完整 profile 为准并迁移大表 manifest。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- `bash run_gradle_compile.sh`：BUILD SUCCESSFUL。
- `python scripts/kits.py next --check`：no game changed since its newest version。
- `python engine/peanuts/profile/gen_runtime_profile.py check-all`：283 profiles 通过。
- `python scripts/tables.py check`：798 tables of 280 games 大小校验通过；`python scripts/kits.py next --check` 无待更新游戏。
- `tests.test_kits tests.test_kits_tools tests.test_tables tests.test_mod_kits`：163 OK；`tests.test_game_ids`、`tests.test_first_import`、`tests.test_build_queue`、`tests.test_builds_page`、`tests.test_build_percent`、`tests.test_build_reuse`、`tests.test_pnk_feed_client`、`tests.test_pnk_ui`、`tests.test_p5_build` 通过。
- `test_profile_fpslocker` 仍因本机无 `cc` 跳过/报错（环境限制）。

## 回滚
- `git revert` 本批提交（两游戏完整 profile、9 个 kits notes、Witcher 1.0.3 摘要、docs_patches ledger、check_game_ids 豁免、ImportGuard、测试同步、ADR）。

## 相关提交
- 收尾：P5-2 数据补全与既有测试同步
