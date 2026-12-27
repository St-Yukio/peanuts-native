# ADR 0002: 汉化基础设施——中文资源、中文名表与 GameNames 系列类

## 状态
active（2026-12-26）

## 批次与模块
P1 阶段 A / 模块 A（汉化与中文名）及 I（网盘链接数据面的前哨）；上游基线之上的第一批功能

## 上游基线
v0.2.3-1（cd676cc6d68df43675f784ad2942ad8f6ce42a57）

## 背景与动机
- 复刻橙子版 0.2.3c443 的界面汉化与中文名能力：游戏中文名（Title ID / 英文名查表）、设置项中文说明、中文更新说明、Mod 中文名、金手指/Mod 中文词典数据；对应橙子版 c343–c443 的汉化演进。
- 橙子版 `res/raw/peanuts_games.json` 的差异仅为新增 9 款游戏 + 1 款构建信息（`01003D100E9C6000`），**不含中文名**，中文名全由 `zh-*.tsv` + `GameNames` 提供，故本批不动该生成文件（归游戏表/内置资产批次，届时走 `scripts/games_catalog.py` 数据源）。

## 改动
- 资源：`res/values/strings.xml`（16 条译中文 + 7 条 `render_*`）、新增 `res/values/arrays.xml`、`res/values/colors.xml`（`ic_launcher_background` → 红色 `#FFD32F2F`）。
- 数据：`app/src/main/assets/cheats/zh-{game-ids,game-names,mods,names,words}.tsv`（从 c443 APK 原样提取）；`app/src/main/assets/update/notes-zh/*.md`（4 个）。
- 新类（按原版风格重写）：`dev.peanuts.GameNames`（手写 235 条 Title ID + 206 条英文名 + 4 条区域标签，逻辑含归一化、区域后缀、标点、兄弟分组、异步装载）、`GameNamesAsset`、`app.ZhNames`、`update.NotesZh`、`mods.ModNames`。
- 接入：`NxApp.onCreate → GameNames.attach(this)`；`GameSheet` 构造名、`GameActivity`（启动封面/覆盖层/失败标题/运行冲突提示）、`Library`（ready Toast、首页继续胶囊/卡片）、`GamePage` 两处标题、`StartCover` 封面标题 → `GameNames.of(titleId, name)`；`UpdatePage` 更新说明走 `NotesZh.of/raw`。
- 关键决策：
  - 逻辑写死/直接调用（不新增反射；原版 AGENTS.md 规定同包代码直接调用）；`viaAlias`（区域别名经 `Aliases.source`）因 Aliases 属后续批次暂缺；
  - 界面文案中文、日志保持英文（与橙子版一致，`packer/log_digest.py` 依赖日志文本）；
  - 只替换显示字面量，未触碰 pref key / intent action / JSON key 等反射与持久化敏感位置。

## 冲突风险与同步预案
- 冲突风险：**high**。接入点中 `GameActivity`（21 次/30d）、`MainActivity`、`Library`、`GameSheet` 上游非常活跃；`GameNames`/`GameNamesAsset` 等为新文件不冲突但可能被上游新名字解析机制取代。
- 同步预案：
  - 先合上游，再在**上游新的名称显示入口**处统一套 `GameNames.of(titleId, name)`（若上游重构显示名入口，优先集中收口而不是逐点冲突重放）；
  - 若上游自带多语言/中文名机制：把本 ADR 标 superseded，数据表可作为上游数据源迁移，删除本地方案；
  - `res/values/strings.xml` 若上游新增字符串：保留上游英文条目，仅保留我们的中文值；
  - `assets/cheats/` 若上游也开始分发同名文件：内容取并集并核对格式头。
  - 锚点：`GameNames.of(`、`GameNames.attach(`、`NotesZh.`。

## 验证
- JVM 冒烟：ID `0100000000010000` → 超级马力欧 奥德赛；英文名 `The Legend of Zelda: Breath of the Wild` → 塞尔达传说 旷野之息；`regionOf("01003FC01670C000")` → 美版；`feed()` 注入后可查（`gt_tmp/T.java`）。
- `gradle :app:compileDebugJavaWithJavac`：BUILD SUCCESSFUL（Commit 84709910a 后）。
- 设置类 JVM 测试（SettingsSections/Search/Help）在后续 0003 一并通过；本 ADR 未跑上游全量测试。

## 回滚
- `git revert 84709910a`：删除 5 个新类、assets 数据，撤销 `NxApp/UpdatePage/GameSheet/GameActivity/Library/GamePage/StartCover` 的接入与 `res/values` 改动。

## 相关提交
- 84709910a
