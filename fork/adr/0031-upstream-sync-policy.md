# ADR 0031: Fork 上游同步、分支与推送约定（长期自行维护）

## 状态
active（2026-12-26）

## 批次与模块
流程/文档（长期维护约定）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）；当前 `main` 已同步上游 `075173975`（v0.2.3-2），尚未合入 `mod/p1-zh`

## 背景与动机
- 后续由用户自行维护 fork，需要定期拉取原版主线；确认保留 ADR、`scan_literals`、编译测试与 `Fork-ADR:` trailer，但简化小改动分支成本，并关闭误推原版仓库风险。

## 改动
- `git remote set-url --push upstream DISABLED`：`upstream` 只读 fetch，`git remote -v` 显示 `upstream DISABLED (push)`。
- `fork/plans/2026-12-26-replication/2026-12-26-PLAN.md` §1/§6：明确 `main` 只做上游镜像、`mod/p1-zh` 为集成/发布主线；允许长期分支按块提交；补充上游同步步骤（fetch → main 快进 → 合并进 `mod/p1-zh`，禁止 rebase/force-push）、分支清理、yukio版自有 tag、`rerere` 建议，并记录 main(v0.2.3-2) 尚未合入的待办。
- Skill `references/branch-release.md`：分支/提交/推送/发布约定同步上述规则；`references/upstream-sync.md`：同步步骤改为以 `main` + `mod/p1-zh` 为准并保留只读 upstream。
- 新增本 ADR 并在 `fork/adr/README.md` 建立索引。

## 冲突风险与同步预案
- 冲突风险：**low**（仅文档与 git remote 配置，不改代码）。
- 同步预案：上游同步时以 `fork/plans/2026-12-26-replication/2026-12-26-PLAN.md` §6 与 Skill `upstream-sync.md` 为流程；若以后启用 GitHub 默认分支或 yukio版发布 tag，再补 ADR。

## 验证
- `git remote -v`：`upstream` fetch 正常、push 为 `DISABLED`。
- `python fork/tools/check_adr.py --staged` 与 `scan_literals.py --staged` 通过（仅文档改动，无需编译）。

## 回滚
- `git revert` 本提交；需要恢复 upstream push URL 时执行 `git remote set-url --push upstream https://github.com/igawa6/peanuts-native.git`。

## 同步记录
- 2026-12-27：`main`（上游 `075173975` / v0.2.3-2）以 `--no-ff` 合入 `mod/p5-build`，无冲突；带入 6 个文件（`CONTRIBUTORS.md`/`release/contributors.tsv` 署名，`release/games.tsv`/`release/games.json`/`app/src/main/res/raw/peanuts_games.json`/`peanuts-docs/players/supported-games.md` 将《Donkey Kong Country: Tropical Freeze》`0100C1F0051B6000` 的 `companion` 标为 `yes`）；`scripts/games_catalog.py` 校验 205 游戏一致。`mod/p1-zh` 尚未合并。
- 2026-12-30（补合）：`upstream/dev` 进一步推进到 `3086b5186`（再 13 个提交：crash report 文本、Next Level Games v4 shader reader、PnkStore fpsRates、nvnSyncWait、android-pack-jni 等），以 `--no-ff` 合入 `sync/up-dev`；仅 `packer/tests/test_android_exitnotice.py` 冲突（保留中文断言 + 上游新增 crash text 循环）。
- 2026-12-30：`upstream/dev`（`1521c8b26`，较 main 多 47 个提交：remote kits feed/KitBuilds、ZAxes、ToolEnv、UE shader 内存修复、Rumble USB 修复、无手柄隐藏底栏等）以 `--no-ff` 合入 `sync/up-dev`。20 个冲突已解决：定位类冲突按上游新逻辑保留并翻译中文（PackUi `stageAndSwap/importDone/importUri`、AboutPage/GameCatalogPage `unnumbered`、GameCatalog `search(x)` 带回中文名、KitFile `then` 回调、PackImportUi URI 流程、SettingsSections 账号组移入帮助区等）；`Rail` 保留上游新结构（Game 项/action/焦点）并重放 ADR 0040 的 c442 底栏/键条/KeyWrap（不采用上游 `66f3dd106` 移除底栏说明文字的简化）；`GameActivity` 采用上游 `startRumble()` 并把 ADR 0041 的 `titleId` 传入。`scan_literals --working` 0/0、Gradle 编译 BUILD SUCCESSFUL；既有无关测试失败仍为 test_ingame_menus(5)/test_settings_sections(3)/test_settings_explain(1)/test_controllers_page(1)。上游新代码的未冲突英文 UI 文案待后续本地化补齐。
- 2026-12-30：`main` 快进到上游 `a6bf0d89b`（3 个目录/游戏表更新提交），以 `--no-ff` 合入 `mod/ubwc-advanced-row`；唯一冲突 `peanuts-docs/players/supported-games.md` 按上游新值保留《Rhythm Heaven Groove》/《Unicorn Overlord》`companion=Yes`，并保留我方 P5-2 新增的亚版行（Sangokushi 14 Asia `0100CD4012DCA000`、Unicorn Overlord (Asian release) `010054B01AD92000`）；`scripts/games_catalog.py --check` 通过。

## 相关提交
- 本提交：`docs: upstream sync and branch policy (ADR 0031)`
