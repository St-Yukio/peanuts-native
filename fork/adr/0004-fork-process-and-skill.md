# ADR 0004: 采用渐进式披露 Skill + ADR 管理复刻开发

## 状态
active（2026-12-26）

## 批次与模块
流程 / 文档与工具（不属于任何功能模块）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 复刻是长期跟随上游的 fork：上游每日多次提交且会目录重组；没有“改动—理由—上游锚点”的记录，未来合并新版本时无法判断冲突取舍。
- 反编译复刻积累的隐式规则（只改显示字面量、禁改反射/持久化敏感串、日志保持英文、占位符不变、测试联动）需要固化，不依赖聊天上下文。
- 决定：项目级 Agent Skill 做渐进式披露 + 仓库内 `fork/` 记录层 + ADR 强约束 + 同步预测工具。

## 改动
- 新增 `fork/`：`README.md`、`baseline.txt`、`upstream-map.tsv`、`data/settings-labels-zh.tsv`、`adr/`（本 ADR 与 0001–0003、模板与索引）、`tools/`：
  - `check_adr.py`：`--staged`（pre-commit）、`--message <file>`（commit-msg）、`--range <rev>..HEAD`（pre-push/手工）；校验 ADR 是否随提交、trailer 是否配对、ADR 必填章节是否齐全。
  - `sync_report.py`：按 `baseline.txt` 与 `upstream-map.tsv` 列出上游新增提交触达的、我们改过的文件（冲突预测，按风险排序）。
  - `scan_literals.py`：扫描改动里新增的中文字面量，标出可能落在日志/反射/键名/路径等敏感位置的条目。
  - `install-hooks.sh`：安装/串联 `pre-commit`、`commit-msg`、`pre-push`（保留上游 `install-hooks.sh` 的 `.local` 串联约定）。
- 新增项目级 Skill（工作区 `.workbuddy/skills/peanuts-fork/`）：`SKILL.md` + 6 个 `references/`（inventory、i18n-rules、upstream-sync、build-test、adr-process、branch-release）。
- 设计取舍：文档放 `fork/` 而不是 `peanuts-docs/`（官方 `docs_style.py` 只扫 `peanuts-docs/`，且上游测试不扫根级新目录）；不改根 `AGENTS.md`（上游常改）；文档内不写本地绝对路径/个人邮箱（`check-publish.sh` 规则）。

## 冲突风险与同步预案
- 冲突风险：low。`fork/` 目录与上游无交集；唯一相关文件是 `fork/upstream-map.tsv` 需随上游变化由 `sync_report.py` 维护。
- 同步预案：每次同步上游后更新 `baseline.txt` 与 `upstream-map.tsv` 的统计列；若上游后来也建立 fork 流程文件（很少见）再做路径避让（如改放 `.fork/`）。

## 验证
- hooks 负向（真实仓库，提交未产生）：
  - 仅暂存 `app/.../ZhNames.java` 一行改动 → `pre-commit` 拒绝（`staged changes outside fork/ need an ADR`）；
  - 暂存改动 + 合规临时 ADR 但 message 无 trailer → `commit-msg` 拒绝（`no Fork-ADR trailer`）。
- hooks 正向（临时 git 仓库）：
  - 首个提交（改 `app/` + 新增 ADR 0004 + `Fork-ADR:` trailer）通过；
  - 只改 `fork/`（`Fork-ADR: none (fork docs only)`）通过；
  - `none` 但改 `app/` → `pre-commit` 拒绝；
  - 第二个 ADR 配套提交通过；`check_adr.py --head` 通过（3 commits）；
  - `--no-verify` 绕过无 trailer 提交后，`--head` 复查报 FAIL（发现了该提交）。
- `python fork/tools/sync_report.py`：输出 `baseline v0.2.3-1 (cd676cc6d) -> upstream/main (075173975)`，上游变更 6 文件、与 map 交集 0。
- `python fork/tools/scan_literals.py --range cd676cc6d..HEAD`：0 error、3 warning（均为 `SettingsSections.shorten()` 对中文显示标签的预期比较）。

## 回滚
- 删除 `fork/` 与技能目录、移除 hooks（`git revert` 本提交）。

## 相关提交
- 本提交（`fork: process layer...`）
