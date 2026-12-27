# ADR 0008: 计划、术语表与进度总表入库（fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md）

## 状态
active（2026-12-26）

## 批次与模块
流程 / 文档（不属于功能模块；统一术语：P0–P7、P1-A/B/C、批 N、模块 A–J 定义见 `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md` §2）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 此前进度与术语只存在于工作区根 `INVENTORY.md`（分析产物，不进仓库）和 Agent Skill（工作区 `.workbuddy/skills/`，也不随仓库分发），`fork/` 内只有 ADR 索引。克隆本 fork 的人看到 ADR 里的「P1 / P1-C / 批 2 / 阶段 A/B/C / 模块 A–J」无法反查含义，也无法一眼看到总体进度与剩余量。
- 决定：在仓库内新增 `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md` 作为**单一事实来源**，集中定义模块 A–J、阶段 P0–P7、P1-A/B/C、批 N、进度总表、覆盖率、ADR 一览、文档地图与维护约定；ADR/Skill/README 都引用它。

## 改动
- 新增 `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`：术语表（模块 A–J、阶段与汉化子阶段、批次）、进度总表（每批状态/分支/提交/ADR）、P1-C 覆盖率（1,269 / 9,496 = 13.4%；文件 23 完成 / 13 部分 / 349 未动）、ADR 一览、文档地图、维护约定。
- `fork/README.md`：目录表加入 `PLAN.md`（并补 `data/state-words-zh.tsv` 说明）。
- `fork/adr/README.md`：顶部指引「批次与模块术语见 ../plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md」；索引新增 0008；模板里「批次与模块」改为引用 PLAN.md 术语。
- Agent Skill 的 `references/inventory.md`：标明进度权威来源是 `repo/fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`，Skill 只保留快捷索引。
- 本提交只动 `fork/`（ADR 0008 自身），无上游文件改动。

## 冲突风险与同步预案
- 冲突风险：low（纯 `fork/` 文档，与上游无交集）。
- 同步预案：每次批次完成后更新 `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md` §3 与覆盖率（与 ADR 索引、`upstream-map.tsv` 同步更新）；新术语先在 PLAN.md §2 定义再用于 ADR。`check-publish.sh` 的隐私规则同样适用于本文件（勿写本地路径/邮箱）。

## 验证
- `python fork/tools/check_adr.py --staged` / `--message` 通过（本提交带 `Fork-ADR: fork/adr/0008-plan-and-progress-doc.md`）。
- `sh scripts/check-publish.sh` 在推送前由 pre-push 钩子执行通过（见推送记录）。
- 文档内容与仓库实际状态核对：提交 hash、ADR 编号、覆盖率数字与 2026-12-26 16:08 的仓库状态一致。
- 无代码改动，无需重新编译/测试。

## 回滚
- `git revert` 本提交（删除 `fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md` 并还原 README/ADR 索引/Skill 引用）。

## 相关提交
- 本提交（`fork: plan, glossary and progress table in fork/plans/2026-12-26-replication-and-p5/2026-12-26-PLAN.md`）
