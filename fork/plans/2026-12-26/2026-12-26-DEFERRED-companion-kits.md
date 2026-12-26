# 2026-12-26-DEFERRED：双屏伴侣 / 伴侣套件相关功能（暂缓，可能不做）

> 状态：**暂缓（可能不做）**，2026-12-26 从 P5 计划（原 P5-6）与 c444–c450 同步计划中单独拆出归档。
> 关联文档：总体计划 [`2026-12-26-PLAN.md`](2026-12-26-PLAN.md)；活跃的 P5 计划 [`2026-12-26-P5-build-uninstall-pure-builtin.md`](2026-12-26-P5-build-uninstall-pure-builtin.md)。
> 说明：仓库**已有的官方 0.2.3 双屏伴侣基础功能**（`companion/Catalog`、`Companion`、`CompanionFile`、`CompanionImport`、`Installer`、`ui/CompanionPort`、`settings/CompanionSection` 等）及已完成的 P1-C 汉化保持不变；本文只涵盖**改版新增/增强的伴侣套件功能**。

## 1. 暂缓范围（改版 c444–c450 + P5-6）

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

- **依赖**：区域映射（P5-2 的 `RegionalResolver`/`Aliases`，跨区说明需要同游戏区服信息）；G 的资产策略（内置 zip/字体是否随包）；现有官方伴侣组件。
- **许可/合规**：伴侣为 GPL-3.0-or-later（基于上游 `igawa6/eden-duo-companions` 的 FINAL FANTASY RESONANCE 1.0.12 修改），字体为 SIL OFL 1.1；若随包分发需保留许可证与源码声明。若暂缓可不引入 8.1 MB 资产与这些合规义务。
- **风险**：`CompanionVersions`/`Bundled*` 与 `GameSheet`/`CompanionImport` 的高频 UI 逻辑耦合；assets 体积 +8.1 MB；不移植不影响现有官方伴侣功能。
- **恢复实现前要决定**：
  1. 是否随 fork 分发内置伴侣 zip 与 OFL 字体（还是只支持用户从文件安装）；
  2. 是否实现内置版优先级/版本切换全套，还是只做导入修复与跨区说明；
  3. 是否先等区域映射（P5-2）落地再做跨区说明。

## 4. 暂不做时的处理
- 不改 `assets/companions/`（仓库不新增该目录）；
- 不改现有官方伴侣类（保持 0.2.3 原状与已完成汉化）；
- c450 同步计划中对应行标为「暂缓（可能不做）」，不计入当前活跃 P5 任务与验收。
