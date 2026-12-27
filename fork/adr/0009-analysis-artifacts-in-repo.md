# ADR 0009: 复刻分析产物（INVENTORY 清单与数据表）完整入库

## 状态
active（2026-12-26）

## 批次与模块
流程 / 文档（分析产物入库；术语与进度见 `fork/plans/2026-12-26-replication/2026-12-26-PLAN.md`）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- ADR 0008 只把**计划/术语/进度**放进了 `fork/plans/2026-12-26-replication/2026-12-26-PLAN.md`，但具体分析证据（模块 A–J 细表、65 个新类职责、文件级改动清单、资产/资源/原生库明细、版本时间线）仍在工作区根的 `INVENTORY.md` 与两个 TSV 中，不随仓库走；后续任何人/会话拿到仓库后仍无法做下一批移植。
- 决定：把完整版（不精简）复制进仓库 `fork/analysis/`，作为后续工作依赖，并统一从 `PLAN.md` / `fork/README.md` 链接。

## 改动
- 新增 `fork/analysis/`：
  - `INVENTORY.md`（完整版，仅做两处非内容性处理：顶部加一行入库来源注释；原文中 `.NET 10.0.15.3008` 写法改为 `10.0.15.x` 以避免 `check-publish.sh` 把四段版本号误判为 10.x 内网地址）；
  - `inventory-files.tsv`（810 行文件级明细）、`inventory-new-classes.tsv`（65 个新类）；
  - `443-changelog.txt`（橙子版作者公开更新日志，54 个 c 版本，作为功能→版本映射依据）；
  - `README.md`：各文件用途、重新生成所需的工作区产物（APK、jadx/apktool 输出等，不入库）与注意事项。
- `fork/README.md` 目录表、`fork/plans/2026-12-26-replication/2026-12-26-PLAN.md` 文档地图/基本事实同步指向 `fork/analysis/`。
- Skill `references/inventory.md` 仍保留快捷索引，权威数据改为引用 `repo/fork/plans/2026-12-26-replication/2026-12-26-INVENTORY.md`。

## 冲突风险与同步预案
- 冲突风险：low（纯 `fork/` 文档与数据，与上游无交集）。
- 同步预案：`fork/analysis/` 是 v0.2.3-1 基线的分析快照，不随上游改动；若重新做全量对比需按 `analysis/README.md` 重新生成并更新 `PLAN.md` 覆盖率。注意不要入库 `443.apk`、原版 APK、反编译树、`assets/builtin/`（keys/固件/DLL）等禁止项；`check-publish.sh` 隐私规则同样适用于本目录。

## 验证
- 对 `fork/analysis/` 跑 `check-publish.sh` 的隐私模式检查：0 命中（见提交前记录）。
- `check_adr.py --staged` / `--message` 通过；pre-push 的 `check-publish.sh` 通过。
- 无代码改动，无需编译/测试。

## 回滚
- `git revert` 本提交（删除 `fork/analysis/` 并还原 README/PLAN/ADR 索引）。

## 相关提交
- 本提交（`fork: analysis artifacts in fork/analysis`）
