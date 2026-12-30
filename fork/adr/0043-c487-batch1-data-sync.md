# ADR 0043: c487 第 1 批同步（数据/资源/小补丁：DQ7 亚版、歧路旅人0 港台版、封面、工具修复）

## 状态
active（2026-12-30）

## 批次与模块
c487 增量同步第 1 批（低风险数据与资源）：游戏档案/目录/套件说明/分享链接/中文名、区域构建支持、内置封面、工具脚本小补丁

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）；上游 `dev` 已合入 `sync/up-dev`（至 `3086b5186`）；本分支 `mod/c487-data` 从 `sync/up-dev` 切出

## 背景与动机
- c450→c469→c487 的更新中，一部分是数据/资源与可安全搬运的脚本补丁：勇者斗恶龙7 重制版亚洲版（官方简中/繁中，`0100505021440000`）、歧路旅人0 港台版（`01001300232F4000`，1.0.5 60 帧）、《巫师3》4.05 的 sdk/多版本 shader 行、c487 压缩后的封面包（438 张 webp，info.json 与现有相同）、以及 `games/game.py`、`vk_android_delta.py`、`vk_android_upgrade.py`、`patch_nso.py`、`docs_patches.py` 的小修。
- c487 的完整版 `classes.dex`/`libnxhost.so` 及自研模块（第三方套件/存档插件/中文状态五类/同步云等）不在本批，留待第 2/3 批按源码移植。

## 改动
- **DQ7 亚洲版 `0100505021440000`**
  - `games/0100505021440000/`：从 c469/c487 `tools.zip` 导入 `game.tsv`、`bf_want.tsv`、`shader_facts.tsv`、`shader_facts_manual.tsv`、`shader_map.tsv.conflicts.tsv`；新增 `README.md`（含 games table 行）。大表与旧版 DQ7（`0100A9D01C446000`）逐字节相同，新增 `kits/tables/0100505021440000.tsv`（同一份 blob 清单，不重复入库大表）。
  - `kits/games/0100505021440000.tsv`：套件说明 1.0.0（2026-12-26，0.2.3，摘要由 `scripts/kits.py build/stamp --only` 生成）；`app/src/main/assets/kits/own-versions.tsv` 加 `0100505021440000 1.0.0`。
  - `release/release-titles.txt`、`release/games.tsv`、`app/gradle.properties`（nxGames）加入该游戏；`scripts/games_catalog.py` 重新生成 `release/games.json`、`app/src/main/res/raw/peanuts_games.json`、`peanuts-docs/players/supported-games.md`（206 游戏）；`scripts/games_table.py` 重新生成 `games/README.md`（284 行）。
  - `GameNames.java`：`id("0100505021440000", "勇者斗恶龙7 重制版")`、`region("0100505021440000", "亚版")`；`assets/cheats/zh-game-ids.tsv` 按 c487 更新 DQ7 亚版与 OT0 港台版行；`assets/quark.json` 按 c487 更新 DQ7 亚洲版分享（旧版 `0100A9D01C446000` 与亚版同挂亚版夸克链接）。
- **歧路旅人0 港台版 60 帧 + 区域构建解析**
  - `games/01005270232F2000/game.tsv`：按 c487 增加港台版 1.0.5（main `e3e401c28d9fd3b1f9e033bb7bb31d42`）两条 `fpslocker` 行（`0x6c546e8 zero_i32`、`0x7c768e0 target_f32`）。
  - `build/RegionalResolver.java`：新增 `REGIONAL_BUILDS`（`01001300232F4000` → 档案 `01005270232F2000`，版本/构建 327680，main/subsdk0/sdk 模块 build ID）与 `RegionalBuild`、`regionalBuild`、`regionalMains`、`regionalBuildIs`、`regionalProfile`。
  - `ui/LibraryScanner.java`：`VersionInfo.mains` 并入 `RegionalResolver.regionalMains(titleId, aliasOf)`，让港台版 main 通过已验证检查。
  - `app/DumpLayout.java`：档案解析时 `regionalProfile` 兜底；构建匹配失败时用 `regionalBuild` 的模块 build ID 匹配版本并采用其 `buildIds`。
  - `GameNames.java`：`id("01001300232F4000", "歧路旅人0")`、`region("01001300232F4000", "港台版")`。
  - `games/01003D100E9C6000/game.tsv`：按 c487 补《巫师3》4.05 的 sdk build ID 与 `shader_versions v458752 v589824`。
  - `tests/test_p5_regional.py`：目录/发行清单计数 205→206、206→207；`P5RegionalJvmTest.java` 增加区域构建断言。
- **封面**：`app/src/main/assets/covers/` 用 c487 的 438 张压缩 webp 覆盖/补充（原 200 张，info.json 不变）。
- **工具脚本**：`games/game.py`（`os.pathsep`、UTF-8 写头文件，来自 c487/Fix-I7）、`packer/vk_android_delta.py`、`packer/vk_android_upgrade.py`（显式 UTF-8）、`packer/patch_nso.py`（新增 `spill_loop_sites`/`site_spill_loop`，Pokémon Legends: Arceus 独占循环栈溢出修复）、`packer/docs_patches.py`（`0100FC60185AE000` 两条 Snowdrop 补丁由 compat 改为 enhance 及说明）。
- **未搬运（留待后续）**：`packer/shader_split.py`（c487 版本基于较旧 dev，会回退上游的 SARC 空项/新修复，且含大量自研扫描改动，需手工挑选）、`packer/log_digest.py`（c487 缺上游 RAM saver 新特性，不能倒退）、`Turnip_Gen8_V41*.zip` 驱动（仓库尚无 `assets/builtin` 内置资产框架，归 P5-5 内置资产）、`thirdparty_kits`、中文状态五分类 UI、存档插件、跨包同步/云、按需下载伴侣（第 2/3 批）。
- **测试**：新增 `tests/test_c487_batch1.py`。

## 冲突风险与同步预案
- 冲突风险：**low–med**。新增游戏目录与封面为纯数据；`RegionalResolver`/`LibraryScanner`/`DumpLayout`/`GameNames` 为本地 fork 改动文件，上游若继续改区域解析需按 `VERIFIED`/`REGIONAL_BUILDS` 锚点重放；`patch_nso.py` 改写了补丁表逻辑，上游更新需保留 `spill_loop_sites` 并重跑重写器测试。
- 锚点：`REGIONAL_BUILDS`、`regionalMains`、`regionalBuild`、`regionalProfile`、`0100505021440000`（游戏档案/目录/套件）、`01001300232F4000`、`kits/tables/0100505021440000.tsv`。

## 验证
- `scan_literals --working`：0 error / 0 warning。
- Gradle 编译：BUILD SUCCESSFUL。
- `tests.test_c487_batch1`（新增）、`tests.test_p5_regional`、`tests.test_p5_build`、`tests.test_game_page`、`tests.test_game_search`、`tests.test_rumble_strength`、`tests.test_ingame_footbar`：57 项通过。
- `scripts/games_catalog.py --check`、`scripts/games_table.py --check`、`scripts/kits.py next --check --only 0100505021440000`、`scripts/check_game_ids.py` 通过（games_table 仅既有 2 条 README 警告）。
- `packer.tests.test_patches` 等受本机缺 `capstone`/`lz4` 与既有 P5-2 `games/0100FC60185AE000/patches.py`（CUTS 数据）影响，未通过（既有/环境问题，与本批无关）。

## 回滚
- `git revert` 本批提交（游戏档案/目录/套件说明/区域解析/封面/工具补丁/测试/ADR）。

## 相关提交
- data: sync c487 batch 1 (DQ7 Asian, Octopath HK 60fps, covers, tool fixes)
