# 2026-12-26-DEFERRED：暂缓功能归档（双屏伴侣 / 伴侣套件 / PureMode / CheatGuard·Pchtxt，可能不做）

> 状态：**伴侣相关部分暂缓（可能不做）**，2026-12-26 从 P5 计划（原 P5-6）与 c444–c450 同步计划中拆出归档；混合功能只暂缓伴侣分支，其余部分仍在活跃 P5。2026-12-27 追加：**PureMode / 纯净版**（原 P5-4 剩余部分，见 §5）与 **CheatGuard / Pchtxt**（原 P4 模块 B 剩余，见 §6）移入本文档暂缓。
> 关联文档：总体计划 [`2026-12-26-PLAN.md`](2026-12-26-PLAN.md)；活跃的 P5 计划 [`2026-12-26-P5-build-uninstall-pure-builtin.md`](2026-12-26-P5-build-uninstall-pure-builtin.md)。
> 说明：仓库**已有的原版 0.2.3 双屏伴侣基础功能**（`companion/Catalog`、`Companion`、`CompanionFile`、`CompanionImport`、`Installer`、`ui/CompanionPort`、`settings/CompanionSection` 等）及已完成的 P1-C 汉化保持不变；本文只涵盖**橙子版新增/增强的伴侣套件功能**。

## 1. 暂缓范围（橙子版 c444–c450 + P5-6）

### 1.1 内置汉化伴侣资产与离线可用
- `assets/companions/0100B8A026F14000-FinalFantasyResonance-1.0.12-zh.3.dsmod.zip`（约 8.1 MB，GPL-3.0-or-later，含思源黑体 / Noto Sans SC，SIL OFL 1.1）
- `assets/companions/catalog.json`（596 B）
- 行为（c444–c445）：内置《最终幻想 共鸣》亚洲版（`0100B8A026F14000`）汉化伴侣；界面中文、带中文字体（解决中文/日文假名/韩文方框）、游戏文本跟随游戏语言；不依赖联网/GitHub，离线也能自动安装/手动更新。

### 1.2 内置伴侣优先与版本切换
- 内置汉化版排在目录最前，不被上游新版本顶掉；已装内置版且目录有新版时提示「应用内置的汉化版。目录里有新版本 X」，可选「切换官方版（界面非中文）/ 保留汉化版」；构建与自动更新不会替换内置版（c449）。
- 游戏页「双屏伴侣」行新增「从文件安装」（c449）；选到别的游戏的文件要提示不能用。
- `CompanionVersions`（787 行，P5-6）：双屏伴侣/伴随端版本列表、安装/切换/移除、版本文件夹管理。

### 1.3 伴侣导入与构建行为修复
- c448：
  - 从文件导入时，版本号与已安装相同则按文件内容判断是否替换；内容不同就换上，内容相同才提示已安装。
  - 构建时保留来自文件的包，构建页标注「来自文件，构建时保持不动」。
  - 同一游戏的伴侣始终装进同一文件夹，多余文件夹在下次安装/切换/移除时清理（避免启动时随机加载）。
- c446–c447：跨区服伴侣说明——「这个区服还没有。另一个区服有（游戏名，标题 ID），不能直接通用」；修复 c446 标题 ID 显示两遍的问题。
- 伴随版本/套件的 UI 文案与切换界面（`KitShelf`、`KitVersions`、`KitAsk`、`CompanionVersions`、`GameSheet`、`CompanionImport` 中伴侣部分）。

## 1.4 拆分原则：混合功能只暂缓“伴侣部分”（其余仍在活跃 P5）

以下功能/文件同时包含非伴侣逻辑，**不整体暂缓、不整体跳过文件**，只把其中涉及伴侣的分支移入本文档暂缓：

| 混合功能 / 文件 | 暂缓的伴侣部分（本文档） | 仍留在活跃计划的部分（非伴侣） |
|---|---|---|
| `KitAsk`、`KitShelf`、`KitVersions`、`KitRows`、`KitRow`、`KitFile`、`Kits`、`KitsPage`、`KitsAhead`、`KitRun`、`KitReport` | 伴侣选择/确认行、内置汉化版提示「保留汉化版/切换到官方版」、伴侣版本切换与「来自文件保持不动」、跨区伴侣提示、`KitShelf.companion*` / `c:` 条目 | **P5-3 构建套件保护（c448）**：自带配置判定、改过配置确认、全部更新跳过、原版覆盖提示、套件版本/更新/校验、`own-versions.tsv`；套件相关 UI 与第二遍构建进度照做 |
| `GameSheet` | 「双屏伴侣」区段内的伴侣版本/来源/「从文件安装」/跨区说明等伴侣行与文案 | **P5-1 卸载入口/确认框**、**P5-2 区域版显示**、**P5-3 构建页/套件**、**P4-4 网盘分享卡片**等非伴侣部分 |
| `NoMediaGuard`（H） | 对 `dev.peanuts.companion.Games` / `entry.companionRoot()` 的伴侣目录隐藏扫描（无原版伴侣/新伴侣功能时跳过或保留现状） | **P5-4 其余媒体防护**：应用存档、工作目录、构建产物、截图等目录的 `.nomedia`/防媒体扫描逻辑 |
| `c446–c447`（c450 同步计划行） | 双屏伴侣「另一个区服有（游戏名 + 标题 ID），不能直接通用」的说明与标题 ID 修复 | **网盘分享跨区回退（8 款标待验证）**、火影美版并入欧版/火影亚版按欧版处理等区域版逻辑 |
| `c448`（c450 同步计划行） | 「双屏伴侣 › 从文件导入」三处修复（同版本按内容、来自文件保持不动、目录去重） | **构建套件保护**、蝙蝠侠套件 1.0.2、`own-versions.tsv`（共享 `Kit*` 文件只跳过伴侣分支） |
| `c449`（c450 同步计划行） | 游戏页「双屏伴侣 › 从文件安装」、内置伴侣优先/切换 | **启动器与游戏共用按键映射**、**游戏目录中文状态/筛选**、**网盘分享统一中文版** |
| `CompanionVersions`、`companion/Bundled`、`companion/BundledCatalog`、`assets/companions/*`、c444 内置汉化伴侣、c445 内置伴侣离线/跨区说明 | **整体暂缓**（纯伴侣功能/资产，无混合非伴侣逻辑） | — |
| `CompanionImport` / `Companions` / `BuildService` 里的伴侣分支 | 从文件导入修复、构建保留来自文件的伴侣包与文案「来自文件，保持不动」 | `BuildService` 的构建流程、进度、套件保护；`CompanionImport` 原版已有基础功能保持原状（P1 汉化后的部分不改） |

> 原则：**按功能分支拆分**。共享类里的非伴侣代码照常移植/保留，遇到上述伴侣分支时不要整文件跳过或整体回退；实现伴侣部分时再按本文档恢复。

## 2. 涉及的新类 / 文件 / 文案（c450 对照）

- **新增类（c450）**：`companion/Bundled`（内置伴侣读取）、`companion/BundledCatalog`（`catalog.json` 校验解析）、`ui/CompanionVersions`（787 行，版本管理）。
- **改动文件（伴侣相关部分）**：`build/BuildService`（「来自文件，保持不动」）、`build/Companions`、`companion/{Catalog,Companion,CompanionFile,CompanionImport,Installer}`、`ui/{GameSheet,KitAsk,KitShelf,KitVersions,KitRows,KitShelf,CompanionVersions,CompanionPort}`、`settings/CompanionSection`、`ctl/CompanionCmd`、`ctl/Status` 等。
- **新增/变更文案（c450 对照，约 30+ 条，Mix 在 KitAsk/KitShelf/KitVersions/GameSheet/CompanionVersions/CompanionImport/BuildService/Bundled/BundledCatalog）**：
  - 内置版提示：「应用内置的汉化版。目录里有新版本 X」「保留汉化版」「切换到官方版」「你正在使用应用内置的汉化版双屏伴侣…」「，那是上游的原版，界面不是中文。」
  - 版本行：「已安装应用内置的汉化版，构建时保持不动。」「已安装来自文件的双屏伴侣，构建时保持不动。」「，来自文件，构建时保持不动」「（目录里是 …，可在「版本」里切换）」
  - 导入与跨区：「，替换了版本号相同的原包。」「这个区服还没有。另一个区服有（…），不能直接通用」「这个区服还没有双屏伴侣。同一款游戏的另一个区服有：」「。每个区服的程序各不相同，那个伴侣不能直接用在这个区服上。」
  - 校验与错误（`BundledCatalog`）：`catalog.json` 格式/大小/sha256/标题 ID/版本号/文件名规则/重复条目等 11 条。
  - 启动/安装提示：「内置的双屏伴侣读不到：应用没有挂上安装包里的文件」「安装包里没有这个内置的双屏伴侣：」。

## 3. 依赖、风险与待确认

- **依赖**：区域映射（P5-2 的 `RegionalResolver`/`Aliases`，跨区说明需要同游戏区服信息）；G 的资产策略（内置 zip/字体是否随包）；现有原版伴侣组件。
- **许可/合规**：伴侣为 GPL-3.0-or-later（基于上游 `igawa6/eden-duo-companions` 的 FINAL FANTASY RESONANCE 1.0.12 修改），字体为 SIL OFL 1.1；若随包分发需保留许可证与源码声明。若暂缓可不引入 8.1 MB 资产与这些合规义务。
- **风险**：`CompanionVersions`/`Bundled*` 与 `GameSheet`/`CompanionImport` 的高频 UI 逻辑耦合；assets 体积 +8.1 MB；不移植不影响现有原版伴侣功能。
- **恢复实现前要决定**：
  1. 是否随 yukio版分发内置伴侣 zip 与 OFL 字体（还是只支持用户从文件安装）；
  2. 是否实现内置版优先级/版本切换全套，还是只做导入修复与跨区说明；
  3. 是否先等区域映射（P5-2）落地再做跨区说明。

## 4. 暂不做时的处理
- 不新增 `assets/companions/`（仓库不加入该目录）；
- 不改现有原版伴侣基础功能（保持 0.2.3 原状与已完成汉化）；
- 混合功能/文件只跳过上述伴侣分支（见 §1.4），非伴侣部分按 P5 活跃计划照常移植；
- c450 同步计划中纯伴侣行标为「暂缓（可能不做）」，混合行仅标注伴侣子项暂缓。


## 5. PureMode / 纯净版（自 P5-4 移入，2026-12-27 暂缓）
- **范围**：`app/PureMode.java`（11 行，BuildConfig/构建属性级开关）；纯净版三种构建变体（普通/共存/安兔兔包名版）及签名/变体校验；`PadChannel`/`PadHaptics` 中 6 处 `PureMode.on()` 分支（纯净版下 `nodeFor()` 返回 null、`prepareAsync`/`maybeRetry` 跳过、不安装 `peanuts_pad_rumble` 模块、`PadHaptics` 不走 HD 通道回退普通震动）；`assets/pad/peanuts_pad_rumble-v3.1.zip` 是否随纯净版打包；对双版本同步、网盘同步、在线 Mod/金手指目录、HD 震动、卸载清理助手等入口的隐藏。
- **已保留的活跃部分**：P5-4 只保留 `NoMediaGuard`（无媒体防护）；`NoMedia` 工具已在 P5-1 移植。
- **恢复实现前要决定**：
  1. `PureMode` 开关方式（BuildConfig 字段 / 构建属性 / flavor），避免散落硬编码；
  2. 是否需要纯净版三种变体与独立打包/发布流程；
  3. `PadChannel`/`PadHaptics` 随 E 落地时再一并接 `PureMode.on()` 分支与 rumble 资产策略。
- **不移植时现状**：`PureMode`/`PadChannel`/`PadHaptics` 均不存在，`NoMediaGuard` 照常工作，不影响正式版功能。

## 6. CheatGuard / Pchtxt（自 P4 模块 B 移入，2026-12-27 暂缓）
- **范围**：`app/CheatGuard.java`（146 行，金手指导致启动失败的保护/回滚提示）、`mods/Pchtxt.java`（247 行，pchtxt → ips 转换新格式支持）。
- **暂缓原因（ADR 0032 结论）**：c450 中 `Pchtxt` 无引用；`CheatGuard` 的 `launching`/`firstFrame`/`tick` 无调用点，仅 `succeeded`/`failedLast`/`clear` 被引用，守护提示未完整接线；仓库已有 `ModImporter`/`ModBuild` 识别与 `packer/ips.py` 转换路径，在线金手指（`CheatFetch`）与在线 Mod（`ModFetch`）已完成，不受影响。
- **恢复实现前要决定**：是否先在橙子版侧确认 `CheatGuard` 完整接线与触发场景；`Pchtxt` 是否确有必要替代 `packer/ips.py`/现有导入路径。
