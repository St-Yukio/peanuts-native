# fork/analysis/ — 复刻分析产物（完整版，后续工作的依赖）

这里存放复刻工作的原始分析清单与对照数据，来自对 **橙子版 0.2.3c443（`443.apk`，共存版）**（2026-12-26 最新对照已更新为 **0.2.3c450**，见 `c450-changelog.txt`）与 **原版 0.2.3 发布 APK（tag `v0.2.3-1`）** 的逐文件/反编译对比。它们不随 APK 分发，只作为仓库内的开发依赖；术语与进度见 [`../plans/2026-12-26-replication/2026-12-26-PLAN.md`](../plans/2026-12-26-replication/2026-12-26-PLAN.md)。

| 文件 | 内容 | 用法 |
|---|---|---|
| [`2026-12-26-INVENTORY.md`](../plans/2026-12-26-replication/2026-12-26-INVENTORY.md) | 完整复刻清单（未精简）：规模总览、模块 A–J、65 个新类职责表、Top 40 改动文件、资产/资源明细、2 个原生库改动、54 版本时间线、P0–P7 批次建议、风险红线、方法备注（2026-12-27 由 `fork/analysis/INVENTORY.md` 移入计划目录并加日期前缀） | 开工前查改哪个模块/文件、属于哪批、注意事项 |
| [`inventory-files.tsv`](./inventory-files.tsv) | 810 行文件级明细：`file / status(new|changed) / package / churn / add / del / mod_loc / official_loc / zh_chars / modules` | 按包/改动量筛选，规划批次与冲突风险评估 |
| [`inventory-new-classes.tsv`](./inventory-new-classes.tsv) | 65 个新增顶层类：`class_file / module / loc / ref_files` | 评估一个功能涉及多少现有文件 |
| [`443-changelog.txt`](./443-changelog.txt) | 橙子版作者公开的用户向更新日志（54 个 c 版本，c343–c443，`443.apk` 附带的版本） | 把功能映射到橙子版版本；核对行为与优先级（历史对照） |
| [`c450-changelog.txt`](./c450-changelog.txt) | 同步自 `0.2.3c450` 版本的更新日志（含历史，重点新增 c444–c450：内置《最终幻想 共鸣》亚洲版汉化伴侣、跨区服伴侣说明、构建套件保护、游戏目录中文状态/筛选、双屏伴侣「从文件安装」、启动器按键映射统一、网盘跨区回退、构建页「正在完成图形设置」第二遍进度、Switch Pro 测试键位修正） | 最新橙子版对照（`peanuts-native-zh-0.2.3c450-共存版.apk`，versionCode 450）的功能变更依据；同步计划见 `../plans/2026-12-26-replication/2026-12-26-PLAN.md` §2.4 |
| [`c450-delta.md`](./c450-delta.md) | c443→c450 增量对照：新增类（`Bundled`/`BundledCatalog`/`ZhStatus`）、62 个改动文件、新增资产/移除资产、77 条新增中文串概览 | 做 c444–c450 同步时定位改动面 |
| [`c450-delta-cjk.tsv`](./c450-delta-cjk.tsv) | c450 相对 c443 新增的中文字符串全量（`file / n_chars / string`，共 77 行） | 实现对应功能时逐条对照中文化 |

## 重新生成所需的工作区产物（不进仓库）

分析是在工作区（与仓库同级）完成的，若需重算需要保留：

- `443.apk`（橙子版）与 `official-0.2.3.apk`（原版发布包）——仅用于对比，不入库；
- `apk_jadx/`、`apk_jadx_official/`：jadx 反编译源码（橙子版 / 原版）；`apktool_443/`、`apktool_official/`：apktool 资源解码；
- `inventory-files.tsv` 等由 Python 脚本对比两份反编译树与 zip 条目生成（脚本为一次性分析脚本，未固化；规则：文件级 `difflib` 行 churn、`zh_chars` 为中文字符数、`modules` 按引用的新类分组，详见 [`2026-12-26-INVENTORY.md`](../plans/2026-12-26-replication/2026-12-26-INVENTORY.md) §9）。

## 注意

- [`2026-12-26-INVENTORY.md`](../plans/2026-12-26-replication/2026-12-26-INVENTORY.md) 是 2026-12-26 的基线快照（相对 `v0.2.3-1`）；后续批次进度以 `fork/plans/2026-12-26-replication/2026-12-26-PLAN.md` 为准，本目录保持“分析证据”不变，除非重新做全量对比。
- `2026-12-26-INVENTORY.md` 第 5 节原生库结论、第 4 节待办已更新为 apktool 对比后的结果。
- 本目录不包含 `assets/builtin/`（keys/固件/Lossless.dll）等禁止入库的内容。
