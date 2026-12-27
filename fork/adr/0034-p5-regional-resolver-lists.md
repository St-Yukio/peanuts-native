# ADR 0034: P5-2 区域版解析与游戏列表合并（模块 F `RegionalResolver`/`Aliases`/`GameListMerge`/`Sync*`/`ThreeWay`）

## 状态
active（2026-12-27）

## 批次与模块
P5-2（区域版解析与游戏列表合并）/ 模块 F（区域版解析、别名与同步数据层）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 原版 0.2.3 只按唯一 Title ID 识别游戏；同一款游戏的美版/欧版/亚版/日版是不同 Title ID，区域版 dump 没有自己的 profile 时显示「暂不支持构建」，金手指/Mod/网盘分享/套件也不能共享。
- 橙子版 c443–c450 引入区域版解析与别名表：`RegionalResolver`（familyIndex/matchByName/hasBuild/resolveScan/kinIndex/regionalShaderVerdict）、`Aliases`（Title ID → profile Title ID 的持久别名表，区分构建验证/按名猜测）、`GameListMerge`、`SyncKeys`/`SyncMerge`/`ThreeWay`（双机同步数据层）；c450 追加火影亚版 `0100D010190A8000 → 01005A20190A6000` 的同构建已验证映射，并把火影美版从游戏表移除。
- 本批按 `fork/plans/2026-12-26-replication/2026-12-26-P5-build-uninstall-pure-builtin.md` 的 P5-2 实施；用户确认：构建/扫描链路别名回落一起做、对齐 c450（连 `games/0100D2D0190A4000` 源目录一起删）、暂不引入内置封面包与 `GamePictures` 内置封面别名回落；`INVENTORY.md` 移入计划目录并改名 `2026-12-26-INVENTORY.md`（commit `a78735713`）。

## 改动
- **新增类（c450 版，6 个）**：
  - `build/RegionalResolver`：`sameBuild`/`hasBuild`/`mainSupported`/`sameGeneration`、`normKey`（繁简折叠/去括号/地区词/罗马数字）、`knownSource`/`verifiedSource`、`resolveScan`（同代 profile 按名称匹配：先要求观测版本与 profile 版本有交集，第二轮按名称兜底；同名歧义用 dump 的 main build 消歧）、`buildFamilyIndex`/`keyIndex`/`kinIndex`、`regionalShaderVerdict`/`missingShadersText`。重写反编译损坏的 `matchByName`（用 `dexdump` 核对版本交集判断）与 `tsvRows` 资源关闭。
  - `build/Aliases`：`peanuts/profile-aliases.tsv` 持久别名表（含 `0 = by name alone` 标记）、`source`/`isAlias`/`remember`/`verified`/`forget`、反射读取 `Profile.all/strict`、测试钩子；修正反编译的 `Files.write` 调用。
  - `build/GameListMerge`：带 `removed` 名单的游戏列表合并（同键取最近使用）。
  - `build/ThreeWay`：三方合并决策（`noBase`/`resolve`/`byKey`）。
  - `build/SyncKeys`：同步的 prefs key 过滤。`build/SyncMerge`：prefs 文件/键与游戏列表的三方合并（`KEEP_BASE`/`NO_BASE` 记录、无 base 合并）。`Sync*` 只落纯 Java 数据层，不接尚未移植的 `SyncHub`（模块 C）。
- **档案与名称**：
  - `app/Profile`：`of` 支持别名回落，新增 `strict`/`aliasSource`/`aliasVerified`/`served`/`forBuild`（按 main build 反查 profile + 平台过滤）/`samePlatform`/`assetId`/`assetLayer`/测试钩子，`reload` 清 `byMainBuild`。
  - `ui/Upstream.hasProfile` 识别别名；`GameNames.of` 接 `viaAlias`（反射 `Aliases.source`），手写表火影美版 `0100D2D0190A4000` 改为亚版 `0100D010190A8000` 并删除美版英文名行；`NxApp` 启动 `Aliases.attach`。
- **库识别与区域归并**：
  - `ui/LibraryScanner`：`Title` 增加 `aliasOf`/`profileMains`/`mainBuilds`；新增 `registerRegional`（先按 dump main build 查 `Profile.forBuild`，再按名称 + 版本 + 同代 profile 走 `RegionalResolver.resolveScan` 并 `Aliases.remember`）、`probeMainBuilds`/`probeMainBuild`/`profileByBuild`/`mainSupported`/`aliasByNameOnly`；`versionInfo` 反射 `Profile.of` 得到别名与主构建，`versionState` 用 `mainSupported` 校验区域版主构建。
  - `ui/GameSheet`：版本状态/「仍然构建」确认框接入 `mainSupported`；按名猜测别名时显示「本应用只是按名字猜测它是这款游戏的另一个区服版本，没有用游戏代码核实过。」提示；跨区不同程序给出「这个区服的游戏程序与已测试的不是同一份」文案。
  - `ui/ShareLinks.kinIndex`：替换 P4 临时 `GameNames.siblings` 方案为 `RegionalResolver.kinIndex(context, GameCatalog names)`；`app/GamePagePort.removeListed` 恢复 P5-1 暂缺的 `Aliases.forget`。
  - `ui/GameCatalog.regions`；`ui/GameCatalogPage` 增加「区域版本」区（区域名 + 版本 + 标题 ID，中文名显示）；`ui/AboutPage` 按 `GameNames.groupKey` 合并同款游戏卡片（版本行带区域名，如「1.10（美版）, 1.00（亚版）」），副屏说明列出各区域标题 ID。
- **构建/扫描别名回落（最小改动）**：
  - `app/DumpLayout`：`strict → forBuild/assetId → of` 的别名解析与 `sameAs`；`mainSupported`/`supportedBuild` 辅助。
  - `build/Kits.served`（反射 `Profile.served`）；`Prepare.needsShaderRepair`、`RuntimeShaders`、`PackCheck` 按 served 的 profile 查 kit/tables；`build/RuntimeShaderMap` 增加 `missing`/`missingStatic` 的别名重载并在库归属校验中接受 alias/served 两种 Title ID；`ondevice/PackService.splitMatchesProfile` 对区域别名 dump 使用 `RegionalResolver.regionalShaderVerdict`；`ondevice/Ondevice` 与 `build/BuildService` 的缺失着色器提示对别名使用 `RegionalResolver.missingShadersText`（BuildService 同时补 `shaders_missing` 计数读取）。
- **中文名搜索修复（c450 `GameSearch` 中文分支）**：`ui/GameSearch` 增加 `Why.ZH`、`Game.zh/zhCompact`（5 参构造传中文名）、`fold` 保留 CJK 并在中英边界分词、`zh()` 把「和/与」当分隔符、`hasHan` 中文查询分支（单字只匹配名称/词首，两字以上可匹配词中，多字支持词首；命中按名称起始/词首/包含排序）；`GameCatalog.all` 用 `GameNames.catalog(titleId, name)` 传入中文名；`ui/AboutPage.why` 对 `ZH` 显示「由中文名找到」。修复「搜索 三 不出三国志14、无中文名提示」。
- **数据/资产（对齐 c450）**：
  - `release/release-titles.txt`、`release/games.tsv`、`app/gradle.properties` `nxGames` 198→206：新增 9 个目录条目（空之轨迹 FC 亚版、空之轨迹 the 2nd 亚版、圣兽之王 亚版、P5R 亚版、十三机兵亚版、疯兔希望之星美版/亚版、三国志14 亚版、异度神剑2 日版），移除火影美版 `0100D2D0190A4000`；删除 `games/0100D2D0190A4000/` 源目录；用 `scripts/games_catalog.py` 重新生成 `release/games.json`、`app/src/main/res/raw/peanuts_games.json`、`peanuts-docs/players/supported-games.md`（与 c450 目录 JSON 语义完全一致：205 条、顺序一致）。
  - 对齐构建行：巫师3 欧版加 4.05（`v589824`, main `c0ad3cc6…`, package `v589824`）；异度神剑2 日版加 2.1.0（`v983040`, main `feee7afa…`）。新增缺失游戏目录 `games/0100CD4012DCA000`（三国志14 亚版）与 `games/0100FC60185AE000`（疯兔希望之星亚版）的最小 `game.tsv` + README：运行时字段由 c450 包内 `profile.bin` 反推，9 个新 profile 与 2 个改动 profile 经 `gen_runtime_profile.py` 生成后与 c450 逐字节一致（`check-all` 283 profiles 通过）。
  - **未做（按确认）**：`assets/covers/` 内置封面包不引入，`GamePictures`/`LibraryScanner.builtin` 的封面别名回落不做。
- **测试**：新增 `tests/test_p5_regional.py`（类/接入/数据断言 + JVM 编译运行纯逻辑测试 `P5RegionalJvmTest`：构建/代数、名称键、verified 映射、resolveScan 版本/名称/歧义/探针、kinIndex、shader verdict、GameListMerge、ThreeWay、SyncKeys）；放宽 `tests/test_update_found.py` 的源码正则以容纳 `LibraryScanner` 的别名块。
- **文档**：`fork/analysis/INVENTORY.md` → `fork/plans/2026-12-26-replication/2026-12-26-INVENTORY.md`，更新 README/PLAN/P5 计划/ADR/Skill 引用；本 ADR 与进度表、`upstream-map.tsv`、Skill `references/inventory.md`、memory 日志同步。

## 冲突风险与同步预案
- 冲突风险：**high**。`Profile`、`LibraryScanner`、`GameSheet`、`GameCatalogPage`、`AboutPage`、`GameCatalog`、`GameNames`、`DumpLayout`、`PackCheck`、`Prepare`、`RuntimeShaders`、`RuntimeShaderMap`、`BuildService`、`PackService`/`Ondevice` 都是上游活跃或高频文件；新增 6 类与两个游戏目录风险低。
- 同步预案：
  - 上游合并后保留 6 个新增类与 `Profile` 别名方法；`LibraryScanner.scan` 的别名块保持位于 `profileBuilds` 之后、`if (t.status == Status.BUILD)` 之前；`GameSheet` 保留 `mainSupported` 与按名猜测提示；`AboutPage` 保留 `Shown.all` 分组与 `versionsLine(Shown)`。
  - `SyncHub`（模块 C）移植后直接调用 `SyncMerge`/`ThreeWay`/`SyncKeys`/`GameListMerge`，并将 `GameUninstall`/`GamePagePort` 的 `SyncHub.tombstone` 等联动补回。
  - 未来若引入 `assets/covers/` 内置封面包，再把 `Aliases.source` 回落到 `LibraryScanner.builtin`/`GamePictures.builtin`/AboutPage 封面查找（c450 的 `Aliases.source` 用法）。
  - 上游更新 `games/0100D2D0190A4000` 时不要恢复：按 c450 已并入欧版卡片，亚版用 VERIFIED 映射；两个由 c450 profile 反推的最小 `game.tsv` 若上游提供完整源文件，应以其覆盖并重新跑 `gen_runtime_profile.py profile` 对比。
  - 上游新增构建/着色器逻辑时，保留 `Kits.served` 与 `RuntimeShaderMap` 的别名重载调用。
- 已知既有测试失败（与本批无关）：`test_first_import` 的 `GamePagePort` `PackImport` 引用（P5-1 已存在）、`test_game_ids` 对 P1-1 手写游戏名表的 L3 统计；本环境缺 C 编译器使 `test_profile_fpslocker` 跳过/报错。

## 验证
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- `run_gradle_compile.sh`：BUILD SUCCESSFUL（50s，EXIT=0）。
- `python engine/peanuts/profile/gen_runtime_profile.py check-all`：283 profiles 全部通过；`python scripts/games_catalog.py --check`：up to date；10 个对齐 profile 与 c450 包内 `profile.bin` 逐字节一致。
- 测试：
  - `python -m unittest tests.test_p5_regional`：8 tests OK（含 JDK PATH 下的 JVM 纯逻辑测试；无 JDK 时该项 skip）。
  - `tests.test_p4_online`、`tests.test_uninstall`、`tests.test_cheat_names`、`tests.test_update_found`、`tests.test_profile_pairs` 等：通过（部分在无 JDK/无 C 编译器时 skip）。
  - `tests.test_game_search`：5 tests OK（新增中文搜索 JVM 用例：fold/zh、单字「三」起始命中、两字词中、多字词首、不命中；AboutPage「由中文名找到」与 GameCatalog 5 参构造断言）。
- Native Debug APK：`assembleDebug -PnxPackEngine=native -PnxPackStage=<workspace>/packer-stage` BUILD SUCCESSFUL（229 MB，含 206 个 profile 资产与两个新 profile）；无线 adb `adb install -r` Success，启动无崩溃。
- 实机（1200x2608，`dev.yukio.peanuts`）：
  - 关于 › 游戏：205 条目录合并为 198 张卡片；十三机兵防卫圈卡片合并显示「1.10（美版）, 1.00（亚版）」；搜索标题 ID 可命中合并卡；进入详情页显示「区域版本」区（亚版 1.00、标题 ID `01008D7016438000`、说明「同一款游戏的另一区域 dump，目录列表上与本页这一版并作一款」），网盘分享区正常。
  - 应用启动、首页、设置、关于页均无 FATAL 异常。

## 回滚
- `git revert` P5-2 提交（6 个新增类、接入改动、数据/目录调整、测试与文档/ADR）；INVENTORY 改名可单独 `git revert a78735713` 恢复至 `fork/analysis/INVENTORY.md`。

## 相关提交
- 文档移动：`fork: move INVENTORY.md into plans directory with date prefix`（`a78735713`）
- P5-2：`build/ui/regional: port regional resolver, aliases, list merge and catalog data (P5-2)`（本提交）
