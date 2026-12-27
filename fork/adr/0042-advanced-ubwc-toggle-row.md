# ADR 0042: 高级开关 `DM_VK_UBWC_RAWVIEW` 对齐橙子版（advanced 级 toggle）

## 状态
active（2026-12-27）

## 批次与模块
c444–c450 增量同步（设置 › 高级 / 游戏页高级行；`peanuts-docs/reference/advanced_settings.tsv` 数据；无代码改动）

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）；已合入 `main` `075173975`（v0.2.3-2）；分支 `mod/ubwc-advanced-row` 从 `mod/rumble-strength` 切出

## 背景与动机
- 对比原版 0.2.3 与橙子版 c450 的 `advanced_settings.tsv`（662 行）：橙子版唯一改动是 `DM_VK_UBWC_RAWVIEW` 一行——从 `developer` 级 `text`（仅开发者开关，无 UI）提升为 `advanced` 级 `toggle`（`Off=0;On=1`，默认 `On`，label `UBWC compression off`，try_if `roads or ground draw as black or grey blocks (Turnip on Adreno 7xx)`，scope `both`，`games` 为空），中文标签/选项/默认说明已由 `ZhNames.java` 备好（此前已随 c450 汉化表导入）。
- 这不是旷野之息专用处理：`games` 列为空，对所有游戏生效；橙子版 `env_switches.tsv` 与原版完全一致，旷野之息 `game.tsv` 无 UBWC/env 特判，原生库无标题 ID 特判。引擎默认 `DM_VK_UBWC_RAWVIEW=1` 对所有游戏禁用跨格式视图的 UBWC 压缩（最初见于 Xenoblade DE 路面）。
- yukio版该行仍为 `developer / text`，因此设置 › 高级与游戏页看不到这个开关。

## 改动
- **`peanuts-docs/reference/advanced_settings.tsv`**：`DM_VK_UBWC_RAWVIEW` 行改为与橙子版一致的
  `DM_VK_UBWC_RAWVIEW	advanced	Graphics	UBWC compression off	roads or ground draw as black or grey blocks (Turnip on Adreno 7xx)	toggle	Off=0;On=1	On	both							`
  （`app/build.gradle` 的 `nxadvanced` 任务每次构建从 `peanuts-docs/reference/` 拷贝进 APK `assets/advanced/`，无需改生成物；`ZhNames.java` 中文映射已有，无 Java 改动）。

## 冲突风险与同步预案
- 冲突风险：**low**。仅数据表一行；上游若改该行以新表为准并重放为 advanced/toggle（保留中文标签/默认说明）；`packer/advanced_switches.py --check` 保证行格式与 env_switches 一一对应。
- 锚点：`peanuts-docs/reference/advanced_settings.tsv` 的 `DM_VK_UBWC_RAWVIEW` 行；`app/src/main/java/dev/peanuts/app/ZhNames.java` 的 `DM_VK_UBWC_RAWVIEW` 文案。

## 验证
- `python packer/advanced_switches.py --check`：无 UBWC 相关报错、无 canonical 报错（仅有 12 条既有 owner-label 英文串告警，与本批无关；yukio版 launcher 已汉化）。
- `python -m unittest packer.tests.test_android_advanced.Table.test_table_on_the_jvm`：通过（`AdvancedTable` 解析 + `ZhNames` 中文标签 + 选项验收 `ok`）。
- `python fork/tools/scan_literals.py --working`：0 error / 0 warning。
- 既有失败（未改动代码，与本批无关）：`packer.tests.test_advanced_settings.test_real_table_is_complete_and_valid`（同上 12 条 owner-label）、`packer.tests.test_android_advanced.Wiring.test_game_activity_puts_advanced_before_env_txt`（GameActivity 子串与当前源不符）、`tests.test_settings_sections` 既有失败。
- 真机验证由用户执行（设置 › 高级 / 游戏页高级里出现「跨格式视图禁用 UBWC 压缩」开关，默认开=禁用压缩，可切 0/1）。

## 回滚
- `git revert` 本提交（仅恢复该行为原版 developer/text 行）。

## 相关提交
- data: align DM_VK_UBWC_RAWVIEW advanced row with c450
