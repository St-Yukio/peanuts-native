# fork/plans/ — 按「开始日期 + 计划内容」归档的计划文档

每次建计划/大改计划时，在 `plans/` 下按 **`YYYY-MM-DD-<计划内容>/`** 建目录；**同一次/同一类的计划放在同一个目录里**，目录里的详细计划文件保持现有带日期前缀的文件名形式。

## 当前计划
| 文件 | 内容 |
|---|---|
| [`2026-12-26-replication/2026-12-26-PLAN.md`](2026-12-26-replication/2026-12-26-PLAN.md) | 总体计划：术语表（P0–P7、模块 A–J、批 N）、进度总表、覆盖率、ADR 一览、文档地图与维护约定（原 `fork/PLAN.md`，2026-12-26 归档） |
| [`2026-12-26-replication/2026-12-26-P5-build-uninstall-pure-builtin.md`](2026-12-26-replication/2026-12-26-P5-build-uninstall-pure-builtin.md) | P5 详细执行计划：模块 F/G/H/J（构建/区域版/卸载/纯净版/内置资产），子批 P5-1~P5-5、资产红线、验证命令与待确认决策 |
| [`2026-12-26-replication/2026-12-26-DEFERRED-companion-kits.md`](2026-12-26-replication/2026-12-26-DEFERRED-companion-kits.md) | 暂缓（可能不做）：双屏伴侣/伴侣套件相关（原 P5-6 与 c444–c450 伴侣分支）；混合功能（Kit*、GameSheet、NoMediaGuard、c446–c449 混合行）只暂缓其中伴侣分支，见文档 §1.4 拆分原则 |
| [`2026-12-26-replication/2026-12-26-INVENTORY.md`](2026-12-26-replication/2026-12-26-INVENTORY.md) | 完整复刻清单（未精简，原 `fork/analysis/INVENTORY.md`，2026-12-27 移入并改名）：规模总览、模块 A–J、65 个新类职责表、资产明细、原生库改动、版本时间线与批次建议 |

## 命名约定
- 目录：`plans/YYYY-MM-DD-<计划内容>/`（`YYYY-MM-DD` 为该批计划的开始/立项日期，`<计划内容>` 简短概括主题；同次或同类计划放同一目录，例如当前 2026-12-26 的总体复刻计划与 P5/暂缓伴侣计划同在 `2026-12-26-replication/`）
- 目录内文件：保持带日期前缀的形式 `YYYY-MM-DD-<文档>.md`（如 `2026-12-26-PLAN.md`、`2026-12-26-P5-build-uninstall-pure-builtin.md`）
- 后续新计划另建 `YYYY-MM-DD-<计划内容>/` 目录，不覆盖已有计划；总体进度仍以最新的 `*-PLAN.md` 为准（当前为 `2026-12-26-replication/2026-12-26-PLAN.md`）。
- 暂缓/不做的功能用 `YYYY-MM-DD-DEFERRED-<主题>.md` 单独归档（放在同次计划目录内或对应计划目录），不混入活跃计划。
- 计划里的术语与橙子版分析引用：`../../analysis/…`、`../../adr/…`。
