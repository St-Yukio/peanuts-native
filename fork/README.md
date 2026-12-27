# fork/ — yukio版的记录层

本目录只属于 yukio版（`St-Yukio/peanuts-native`），**不要提交给上游**。上游的规则（AGENTS.md）与目录约定不受影响：原版脚本/测试不扫描 `fork/`。

> **命名约定（2026-12-27 起）**
> - **原版**：上游 `igawa6/peanuts-native` 仓库及其官方 APK/tag（如 `v0.2.3-1`、`official-0.2.3.apk`）。
> - **橙子版**：反编译对照的改版「花生汉化版 0.2.3c450 / c443」（包名 `dev.nxnative.android.peanuts.co`；对照包 `peanuts-native-zh-0.2.3c450-共存版.apk`、`443.apk`）。旧文档中的“改版/花生汉化版”即指橙子版；旧文档以“官方”指上游 `igawa6` 时即指原版，以“本 fork”指本仓库时即指 yukio版。
> - **yukio版**：本仓库 `St-Yukio/peanuts-native` 的复刻实现（`mod/*` 分支，包名 `dev.yukio.peanuts`，正式包 `peanuts-native-0.2.3.apk`）。
> - 引用原版/橙子版界面文案或原始 changelog 时保留原措辞（其中可能仍有“官方”“汉化版”等字样）；`fork/` 目录名与 `Fork-ADR:` trailer 是固定标识，不改名。

| 路径 | 作用 |
|---|---|
| `plans/2026-12-26-replication/2026-12-26-PLAN.md` | **总体计划、术语表（模块 A–J、阶段 P0–P7、P1-A/B/C、批 N）与进度总表**：仓库内唯一事实来源（原 `fork/PLAN.md`，按日期归档） |
| `analysis/` | 复刻分析产物（完整版）：`fork/analysis/inventory-files.tsv`、`fork/analysis/inventory-new-classes.tsv`、`fork/analysis/443-changelog.txt`、`fork/analysis/c450-changelog.txt`、`fork/analysis/c450-delta*.md/tsv`；说明见 `fork/analysis/README.md` |
| `plans/` | 分日期归档的计划文档（命名约定见 `plans/README.md`）；当前含 `2026-12-26-PLAN.md`（总体计划）、`2026-12-26-P5-build-uninstall-pure-builtin.md`（模块 F/G/H/J 的 P5 拆解、资产红线与待确认决策）、`2026-12-26-INVENTORY.md`（完整复刻清单，原 `fork/analysis/INVENTORY.md`）与 `2026-12-26-DEFERRED-companion-kits.md`（暂缓计划） |
| `adr/` | 架构决策记录（ADR）：每次改动上游文件的 commit 必须带一条 ADR 或更新已有 ADR（见 `adr/README.md`、`tools/check_adr.py`） |
| `baseline.txt` | 当前复刻所对齐的上游发布：tag 与 commit（同步上游时先看这里） |
| `upstream-map.tsv` | 我们改过的每个上游文件 → ADR、模块、冲突风险、近 30 天上游提交数。`tools/sync_report.py` 据此预测冲突 |
| `data/settings-labels-zh.tsv` | 设置页标签的英中对照（可机读），同步上游后重新套用 |
| `data/state-words-zh.tsv` | 首页/副屏状态词英中对照及产出/消费方（状态词参与比较，改动需同步） |
| `tools/` | `check_adr.py`（hook 调用）、`sync_report.py`（冲突预测）、`scan_literals.py`（中文字面量安全扫描）、`install-hooks.sh` |

提交约定（trailer，放在 commit message 末尾，任选其一）：

```
Fork-ADR: fork/adr/0002-zh-names-and-tables.md
Fork-ADR: none (fork docs only)
```

`none` 只允许在本次提交只改 `fork/` 下文件时使用。
