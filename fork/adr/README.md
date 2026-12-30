# ADR — yukio版的架构决策记录

> 术语（模块 A–J、阶段 P0–P7、P1-A/B/C、批 N）与当前进度见 [`../plans/2026-12-26-replication/2026-12-26-PLAN.md`](../plans/2026-12-26-replication/2026-12-26-PLAN.md)；新 ADR 的「批次与模块」一律用那里的写法（如 `P1-C 批4 / 模块 A`）。

## 规则

1. 每次改动**上游受管文件**（即 `fork/` 以外的任何文件）的提交，必须：
   - 新增（`NNNN-slug.md`，四位递增编号，小写短横线 slug）或更新一条 ADR，并且该 ADR 文件也在同一次提交里；
   - 在 commit message 末尾写 trailer：`Fork-ADR: fork/adr/NNNN-slug.md`。
2. 只改 `fork/` 内部文件（文档、工具、数据）时，可写 `Fork-ADR: none (原因)`。
3. 纯更新已有 ADR 的“同步记录/状态”同样适用。
4. `pre-commit`（检查暂存区中有无 ADR 改动）与 `commit-msg`（检查 trailer 与 ADR 是否配对）会强制校验；`pre-push` 会对范围内每个提交复查。
5. 校验：`python fork/tools/check_adr.py --staged`；手工检查某个提交：`python fork/tools/check_adr.py --range <rev>..HEAD`。

## 模板

```markdown
# ADR NNNN: 标题
## 状态
active | superseded by ADR-XXXX | rejected   （最后更新 YYYY-MM-DD）
## 批次与模块
P?-? 批N / 模块 X（术语见 ../plans/2026-12-26-replication/2026-12-26-PLAN.md §2）
## 上游基线
tag 与 commit（fork/baseline.txt 中的基线，或注明基于哪个基线）
## 背景与动机
为什么做；对应橙子版更新日志的版本/条目
## 改动
- 文件/目录（新增/修改/删除）与要点
- 关键设计决策（为什么这样改、放弃了什么）
## 冲突风险与同步预案
- 冲突风险：high / med / low，并写清上游哪些文件最活跃、我们的锚点符号是什么
- 上游版本更新时的处理：保留上游逻辑再重放 / 上游已实现则 supersede / 重命名或迁移步骤
## 验证
实际跑过的命令与结果（构建、测试、JVM 冒烟）；没跑的写清楚
## 回滚
怎么撤销（revert commit / 删除新类 / 还原资源）
## 相关提交
commit 短 hash 列表
```

## 索引

| 编号 | 标题 | 状态 | 批次 |
|---|---|---|---|
| [0001](0001-package-id-override.md) | 包名属性覆盖（`-PnxApplicationId`）与共存包构建 | active | P0 |
| [0002](0002-zh-names-and-tables.md) | 汉化基础设施：中文资源、中文名表与 GameNames 系列类 | active | P1（A） |
| [0003](0003-settings-page-labels.md) | 设置页与高级设置标签中文化 | active | P1（B） |
| [0004](0004-fork-process-and-skill.md) | 采用渐进式披露 Skill + ADR 管理复刻开发 | active | 流程 |
| [0005](0005-stage-c-ui-sample.md) | 阶段 C 样板：ui 包 11 个文件界面文案汉化 | active | P1-C |
| [0006](0006-stage-c-ui-kits.md) | 阶段 C 第二批：套件（KitsUi 组）界面文案汉化 | active | P1-C |
| [0007](0007-stage-c-ui-core.md) | 阶段 C 第三批（部分）：状态词统一 + BottomScreen + GameSheet/Library 对齐片段 | active | P1-C |
| [0008](0008-plan-and-progress-doc.md) | 计划、术语表与进度总表入库（fork/plans/2026-12-26-replication/2026-12-26-PLAN.md） | active | 流程/文档 |
| [0009](0009-analysis-artifacts-in-repo.md) | 复刻分析产物完整入库（fork/analysis/） | active | 流程/文档 |
| [0010](0010-stage-c-ui-core2-gamesheet.md) | 阶段 C 批 3b：GameSheet 剩余文案补完 | active | P1-C |
| [0011](0011-stage-c-ui-core3-library.md) | 阶段 C 批 3c：Library 剩余文案补完 | active | P1-C |
| [0012](0012-stage-c-ui-const.md) | 阶段 C 批 3d：依赖常量与小组件（UpdateFound/LibrarySort/HomeViews/DeviceScreens/Kits/PnkStore） | active | P1-C |
| [0013](0013-stage-c-ui-text.md) | 阶段 C 批 3e：NextendoText 与 LocalText 常量文案类（按字段名批量映射） | active | P1-C |
| [0014](0014-stage-c-build-prepare-compressed.md) | 阶段 C 批 3f：Prepare 与 Compressed 构建消息中文化，切换 Library 失败卡判断串 | active | P1-C |
| [0015](0015-stage-c-build-preparetext-buildservice.md) | 阶段 C 批 3g：PrepareText 与 BuildService 构建消息中文化，Library 失败卡判断串全部切中文 | active | P1-C |
| [0016](0016-stage-c-builds-page-ondevice.md) | 阶段 C 批 3h：BuildQueue/BuildTime/BuildSteps/BuildsPage/Ondevice 构建与准备界面中文化 | active | P1-C |
| [0017](0017-stage-c-ui-gamehelp.md) | 阶段 C 批 3i：GameHelp 游戏页行帮助文案中文化（键保持英文，待 GameAreas 批次） | active | P1-C |
| [0018](0018-stage-c-ui-saveui.md) | 阶段 C 批 3j：SaveUi 存档备份/恢复/导入/删除界面中文化 | active | P1-C |
| [0019](0019-stage-c-ui-setup-touch-sidepanel.md) | 阶段 C 批 3k：SetupPage / TouchPage / SidePanel 三页面中文化（每批 3 文件） | active | P1-C |
| [0020](0020-stage-c-ui-gamesettings-controllers-cheats.md) | 阶段 C 批 3l：GameSettings / ControllersActivity / CheatsPage 三页面中文化 | active | P1-C |
| [0021](0021-stage-c-ui-modssection-gameactivity-touchcontrols.md) | 阶段 C 批 3m：ModsSection / GameActivity / TouchControls 界面中文化 | active | P1-C |
| [0022](0022-stage-c-ui-mainactivity-gameareas-gamehelp.md) | 阶段 C 批 3n：MainActivity 中文化，GameAreas/GameHelp 行标题统一切换中文 | active | P1-C |
| [0023](0023-stage-c-ui-readiness-catalog-about.md) | 阶段 C 批 3o：ReadinessActivity / GameCatalogPage / AboutPage 界面中文化 | active | P1-C |
| [0024](0024-stage-c-ui-librarysettings-cheat-kits.md) | 阶段 C 批 3p：LibrarySettings / CheatImportUi / KitsPage 界面中文化 | active | P1-C |
| [0025](0025-stage-c-ui-core1-mods-peanuts-mii.md) | 阶段 C 批 3q（核心 1）：ModsTab / PeanutsTab / InGamePanel / Mii 系列界面中文化 | active | P1-C |
| [0026](0026-stage-c-ui-core2-ctl-pages.md) | 阶段 C 批 3r（核心 2）：Ctl / GameLive / StatsView / DriverActivity / GamePage / UpdatePage 界面中文化 | active | P1-C |
| [0027](0027-stage-c-ui-core3-amiibo-saves-dump.md) | 阶段 C 批 3s（核心 3）：AmiiboPage / Problem / Folders / UserSaves / DefaultSaves / DumpLayout 界面中文化 | active | P1-C |
| [0028](0028-stage-c-ui-sec1-folders-help-controls.md) | 阶段 C 批 3t（次级 1）：FolderKinds / SettingsHelp / SetupSteps / PlayerWords / ControlsDoc / CheatFile / ModImportUi 界面中文化 | active | P1-C |
| [0029](0029-stage-c-ui-sec2-logs-padmap-advanced-amiibo.md) | 阶段 C 批 3u（次级 2）：LogChoice / BuildLogUi / PadMapUi / AdvancedPage / AmiiboTab 界面中文化 | active | P1-C |
| [0030](0030-stage-c-ui-sweep.md) | 阶段 C 批 3v（小文件清扫）：长期分支 `mod/c2-ui-sweep` 上按块收尾剩余 1–10 条文件 | active | P1-C |
| [0031](0031-upstream-sync-policy.md) | Fork 上游同步、分支与推送约定（main 镜像 / mod/p1-zh 主线 / upstream 只读） | active | 流程/文档 |
| [0032](0032-p4-b-i-online-cheats-mods-share.md) | P4 模块 B/I：金手指名修复（CheatNames）、在线金手指/Mod、网盘卡片（进行中） | active | P4 |
| [0033](0033-p5-uninstall-originals.md) | P5-1 卸载安全 + 原始文件识别（`GameUninstall`/`Originals`/`NoMedia` 工具） | active | P5 |
| [0034](0034-p5-regional-resolver-lists.md) | P5-2 区域版解析与游戏列表合并（`RegionalResolver`/`Aliases`/`GameListMerge`/`Sync*`/`ThreeWay`、目录/数据对齐、构建/扫描别名回落） | active | P5 |
| [0035](0035-p5-covers-builtin-assets.md) | P5 后续：内置封面包（200 webp + `info.json`）、别名封面回落、AboutPage/GameCatalogPage/GamePage 封面与「游戏介绍」 | active | P5/A |
| [0036](0036-p1-home-chinese-game-names.md) | 模块 A 补漏：首页/Rows 中文游戏名（`Title.zhName/shown`）、中英搜索、拼音排序与字母栏 | active | P1-C/A |
| [0037](0037-p5-build-kit-protection-progress.md) | P5-3 构建套件保护（c448）、第二遍「正在完成图形设置」与构建进度修复（c443/c450）、`ReadinessGate`/`KeyWrap`/`BuildPort` | active | P5 |
| [0038](0038-test-sync-and-p5-2-data-followup.md) | 收尾：P5-2 两游戏完整 profile/9 个套件说明/巫师3 1.0.3 摘要、`GameNames` 豁免、`ImportGuard`、P1/P5-3 测试同步 | active | 收尾 |
| [0039](0039-p5-nomedia-guard.md) | P5-4 无媒体防护（`NoMediaGuard` + 4 个接入点、`companion/Games` 公开；`PureMode`/`CheatGuard`/`Pchtxt` 移入暂缓） | active | P5 |
| [0040](0040-ingame-footbar-merge.md) | c442 游戏内菜单底栏合并（消除原版空白遮挡、手柄提示常显、键条 `Rail.keys`/`KeysFlowLayout`/`KeyWrap`） | active | P1-C/UI |
| [0041](0041-rumble-strength.md) | 每游戏「震动强度」滑块（游戏设置 + 游戏内控制页）+ `Vibe` 振动输出重做（旧版 0.2.x 功能移植），默认 20%、手柄预览/线性输出、移除控制器页旧档位 | active | 旧版功能移植 |
| [0042](0042-advanced-ubwc-toggle-row.md) | 高级开关 `DM_VK_UBWC_RAWVIEW` 对齐橙子版（`advanced_settings.tsv` 行改为 advanced/toggle、默认 On；非旷野之息专用） | active | c444–c450 同步 |
| [0043](0043-c487-batch1-data-sync.md) | c487 第 1 批同步：DQ7 亚洲版档案/目录/套件、歧路旅人0 港台版 60 帧与区域构建解析、438 张压缩封面、`game.py`/`patch_nso`/`vk_android_*`/`docs_patches` 小修 | active | c487 同步 |
