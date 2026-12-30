package dev.peanuts;

import android.content.Context;

import java.lang.reflect.Method;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Chinese names of games, shown by the launcher's lists, sheets and toasts in place of the English names: the hand-written tables
 * below (Title IDs to names, English names to names, Title IDs to their region tags), plus the two asset tables
 * (cheats/zh-game-names.tsv, cheats/zh-game-ids.tsv) that GameNamesAsset feeds in on a background thread attach(Context) starts.
 * {@link #of(String, String)} returns the Chinese name of a game, or the English name it was given when no table knows the game.
 * A game's regional releases share a sibling group (BY_GAME, BY_COMPACT, BY_ZH: the same Chinese name).
 */
public final class GameNames {
    static final String ASSET = "cheats/zh-game-names.tsv", IDS_ASSET = "cheats/zh-game-ids.tsv";
    private static final String NONE = "", MID = String.valueOf((char) 183);
    private static final String[] REGIONS = { "asia", "asian", "asian release", "japan", "japanese", "jp", "korea", "korean", "kr",
            "us", "us release", "usa", "na", "eu", "europe", "european", "eur", "hk", "hong kong", "cn", "china", "chinese", "tw",
            "taiwan", "worldwide", "global", "international" };

    private static final Map<String, String> BY_ID = new HashMap<>();          // Title ID -> Chinese name
    private static final Map<String, String> BY_NAME = new HashMap<>();         // norm(English name) -> Chinese name
    private static final Map<String, String> BY_REGION = new HashMap<>();       // norm(name) without a region suffix -> Chinese name
    private static final Map<String, String> BY_PUNCT = new HashMap<>();        // punct(norm(name)): letters and digits only -> Chinese name
    private static final Map<String, String> REGION = new HashMap<>();          // Title ID -> region tag (美版, 亚版, ...)
    private static final Map<String, List<String>> BY_GAME = new HashMap<>();   // game key (zh-game-ids.tsv column 3) -> Title IDs
    private static final Map<String, List<String>> BY_COMPACT = new HashMap<>(); // compact(game key) -> Title IDs
    private static final Map<String, String> GAME_OF = new HashMap<>();         // Title ID -> game key
    private static final Map<String, List<String>> BY_ZH = new HashMap<>();     // compact(Chinese name) of 2+ Han characters -> Title IDs
    private static final Map<String, String> BY_SCANNED = Collections.synchronizedMap(new LinkedHashMap<String, String>(512, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, String> e) { return size() > 4096; }
    });                                                                          // English name -> Chinese name or "" (no match), for names the asset tables were read
    private static Set<String> handKeys;
    private static boolean handZhIndexed, assetLoaded;
    private static CountDownLatch loading;
    private static boolean aliasSought;
    private static Method aliasSource;   // dev.peanuts.build.Aliases.source, by reflection (this class stays without build classes in JVM tests)

    static {
        id("01003FC01670C000", "十三机兵防卫圈");
        id("01008D7016438000", "十三机兵防卫圈");
        id("0100300012F2A000", "高级战争1+2 重制版");
        id("01006F8002326000", "集合啦！动物森友会");
        id("01009BF0072D4000", "蘑菇队长：宝藏追踪者");
        id("01009D901BC56000", "咚奇刚 归来 HD");
        id("0100606026F12000", "最终幻想 共鸣");
        id("0100A6301214E000", "火焰纹章 结合");
        id("010055D009F78000", "火焰纹章 风花雪月");
        id("0100A00019DE0000", "哈迪斯2");
        id("01004D300C5AE000", "星之卡比 探索发现");
        id("01006B601380E000", "星之卡比 Wii 豪华版");
        id("010093801237C000", "密特罗德 生存恐惧");
        id("01005270232F2000", "歧路旅人0");
        id("0100000011D90000", "宝可梦 晶灿钻石");
        id("01001F5010DFA000", "宝可梦传说 阿尔宙斯");
        id("0100F43008C44000", "宝可梦传说 Z-A");
        id("01003D200BAA2000", "宝可梦不可思议的迷宫 救助队DX");
        id("0100A3D008C5C000", "宝可梦 朱");
        id("01008DB008C2C000", "宝可梦 盾");
        id("0100ABF008968000", "宝可梦 剑");
        id("010028600EBDA000", "超级马力欧 3D世界 + 狂怒世界");
        id("010015100B514000", "超级马力欧兄弟 惊奇");
        id("0100000000010000", "超级马力欧 奥德赛");
        id("01007EF00011E000", "塞尔达传说 旷野之息");
        id("01008CF01BAAC000", "塞尔达传说 智慧的再现");
        id("01006BB00C6F0000", "塞尔达传说 织梦岛");
        id("0100F2C0115B6000", "塞尔达传说 王国之泪");
        id("010069401ADB8000", "圣兽之王");
        id("010074F013262000", "异度神剑3");
        id("0100FF500E34A000", "异度神剑 决定版");
        id("0100152000022000", "马力欧卡丁车8 豪华版");
        id("010018E011D92000", "宝可梦 明亮珍珠");
        id("01002DA013484000", "塞尔达传说 天空之剑 HD");
        id("010099A00BC1E000", "生化危机4");
        id("01003E601E324000", "勇者斗恶龙3 HD-2D 重制版");
        id("0100BA4026E94000", "恶魔城 贝尔蒙特的诅咒");
        id("010097F018538000", "潜水员戴夫");
        id("0100AD80208A8000", "鬼灭之刃 火之神血风谭2");
        id("0100453019AA8000", "异度神剑X 终极版");
        id("0100B63016916000", "沙石镇时光");
        id("01007300020FA000", "异界锁链");
        id("01001B300B9BE000", "暗黑破坏神3 永恒收藏版");
        id("0100DCA0064A6000", "路易吉洋馆3");
        id("01006AE02236C000", "双截龙 复苏");
        id("01007A2027548000", "空之轨迹 the 2nd");
        id("0100E8B028B54000", "空之轨迹 the 2nd");
        id("010035F022078000", "龙珠 电光炸裂! ZERO");
        id("01008F6008C5E000", "宝可梦 紫");
        id("010051C0134F8000", "龙珠Z 卡卡罗特");
        id("01008BC024FDE000", "命运石之门 RE:BOOT");
        id("0100B8E016F76000", "尼尔：机械纪元");
        id("01002B00111A2000", "塞尔达无双 灾厄启示录");
        id("01002C9022770000", "空之轨迹 FC");
        id("01001E9023920000", "空之轨迹 FC");
        id("01006000040C2000", "耀西的手工世界");
        id("0100DE501433A000", "俄罗斯方块效应 连接");
        id("0100F4300BF2C000", "新宝可梦随乐拍");
        id("010062E01FE0C000", "数码宝贝物语 时空异客");
        id("0100F7E00C70E000", "霍格沃茨之遗");
        id("010065301A2E0000", "星之海洋 第二个故事R");
        id("0100BC0018138000", "超级马力欧 RPG");
        id("0100563010E0C000", "瓦力欧制造 一起来");
        id("01003D100E9C6000", "巫师3 狂猎 完全版");
        id("010019C00E9CC000", "巫师3 狂猎 完全版");
        id("01004B10157F2000", "女神异闻录5 皇家版");
        id("0100B880154FC000", "女神异闻录5 皇家版");
        id("01008FE00E2F6000", "海贼王 海贼无双4");
        id("0100EB100AB42000", "最终幻想12 黄道年代");
        id("01000EA014150000", "最终幻想 像素复刻版");
        id("010093C0215B4000", "百日战纪 最终防卫学园");
        id("0100A9D01C446000", "勇者斗恶龙7 重制版");
        id("0100505021440000", "勇者斗恶龙7 重制版");
        id("01001300232F4000", "歧路旅人0");
        id("01008C0016544000", "星之海");
        id("01004BC0166CC000", "最终幻想7 核心危机 重聚");
        id("0100ACD0163D0000", "蝙蝠侠 阿卡姆骑士");
        id("010003F003A34000", "宝可梦 Let's Go! 皮卡丘");
        id("0100187003A36000", "宝可梦 Let's Go! 伊布");
        id("0100C5000F294000", "战场兄弟");
        id("01009720213B0000", "足球小将2 世界前锋");
        id("0100C510166F0000", "连锁回响");
        id("0100F9F00C696000", "古惑狼赛车 氮气风暴");
        id("0100C49025D3E000", "EA Sports FC 27");
        id("01001BB01E8E2000", "Fantasian 新次元");
        id("0100755017EE0000", "奇幻生活i 偷走时间的少女");
        id("0100739018020000", "乐高 2K 赛车");
        id("010085500130A000", "乐高都市卧底");
        id("01006F600FFC8000", "乐高漫威超级英雄");
        id("0100A7C01B792000", "我的世界 地下城2");
        id("0100A0F00DA68000", "怪物圣所");
        id("010057D006492000", "歧路旅人");
        id("01005CA01580E000", "女神异闻录5 皇家版");
        id("010089B01AB44000", "SPY×ANYA 间谍过家家 记忆行动");
        id("0100DAE01E4C8000", "牧场物语 大风集市");
        id("010075101EF84000", "迷途猫");
        id("010051F0207B2000", "朋友收藏集 梦中生活");
        id("0100F9D023176000", "视角调节器");
        id("0100C2901153C000", "夜之光");
        id("0100713016CCC000", "AI：梦境档案 涅槃肇始");
        id("0100F8D01A06E000", "神之天平 修订版");
        id("010076F0049A2000", "猎天使魔女");
        id("01007960049A0000", "猎天使魔女2");
        id("01004A4010FEA000", "猎天使魔女3");
        id("01008C2019598000", "布鲁伊：电子游戏");
        id("010060A00B53C000", "兄贵力量");
        id("0100EAE010560000", "足球小将 新秀崛起");
        id("0100D1B006744000", "古惑狼 疯狂三部曲");
        id("01002E7016C46000", "咩咩启示录");
        id("0100646009FBE000", "死亡细胞");
        id("01009CC00C97C000", "死或生 沙滩排球3 绯红");
        id("01008BA02525A000", "派遣");
        id("0100A250097F0000", "龙珠 斗士Z");
        id("01006C300E9F0000", "勇者斗恶龙XI S 寻觅逝去的时光");
        id("0100C8E01DD16000", "欧罗巴");
        id("0100B8A026F14000", "最终幻想 共鸣（亚洲版）");
        id("0100189018E56000", "格林魔书 OnceMore");
        id("0100535012974000", "哈迪斯");
        id("0100633007D48000", "空洞骑士");
        id("010013C00E930000", "空洞骑士 丝之歌");
        id("01007E3006DDA000", "星之卡比 新星同盟");
        id("01006D0017F7A000", "马力欧与路易吉 RPG 兄弟齐航");
        id("0100149019460000", "超侦探事件簿 雾雨谜宫");
        id("0100B0C0086B0000", "洛克人11");
        id("0100C99024EDE000", "洛克人EXE 流星 遗产合集");
        id("010012101468C000", "密特罗德 究极 复刻版");
        id("0100CAC01C2E4000", "恐龙战队 丽塔的倒带");
        id("0100DCD01F306000", "米娜与地洞");
        id("01006C7021024000", "MotoGP 25");
        id("01005A20190A6000", "火影忍者 疾风传 终极风暴 羁绊");
        id("0100D010190A8000", "火影忍者 疾风传 终极风暴 羁绊");
        id("01007C600EB42000", "英雄不再3");
        id("0100A3501946E000", "歧路旅人II");
        id("0100D9601A994000", "海贼王 时光旅诗 豪华版");
        id("01008DD013200000", "奥日与精灵意志");
        id("0100ECD018EBE000", "纸片马力欧RPG 千年之门");
        id("0100B98019068000", "胡椒研磨机");
        id("0100BA0003EEA000", "绘图方块S");
        id("010089701567A000", "绘图方块S GENESIS & Master System 版");
        id("0100C9600A88E000", "绘图方块S2");
        id("010079200D330000", "绘图方块S3");
        id("0100C250115DC000", "绘图方块S4");
        id("0100AC30133EC000", "绘图方块S5");
        id("010025901432A000", "绘图方块S6");
        id("01009B2016104000", "绘图方块S7");
        id("01002CE017D26000", "绘图方块S8");
        id("010021A0197BA000", "绘图方块S9");
        id("01002A000CD48000", "生化危机6");
        id("010069C01AB82000", "真" + MID + "女神转生V 复仇");
        id("01006A800016E000", "任天堂明星大乱斗 特别版");
        id("010021C000B6A000", "以撒的结合 胎衣+");
        id("01007A3024D10000", "死亡之屋2 重制版");
        id("010088401495E000", "死亡之屋 重制版");
        id("0100F6701FED4000", "英雄传说 黎之轨迹II -CRIMSON SiN-");
        id("010008301AA96000", "决胜分 ATP/WTA 官方游戏");
        id("0100CC80140F8000", "三角战略");
        id("010082400BCC6000", "捣蛋鹅");
        id("0100E95004038000", "异度神剑2");
        id("0100276009872000", "大神 绝景版");
        id("01000A10041EA000", "上古卷轴V：天际");
        id("0100192003FA4000", "苍蓝雷霆 钢佛特 强袭合集");
        id("01002D4007AE0000", "洛克人 遗产合集");
        id("01002FC00412C000", "小小梦魇 完全版");
        id("010036B0034E4000", "超级马力欧派对");
        id("01003BC0000A0000", "斯普拉遁2");
        id("01003C101454A000", "游戏王 Rush Duel 最强混战");
        id("01003DA010E8A000", "迷托邦");
        id("01003FB00C5A8000", "超级卡比猎人队");
        id("01004AB00A260000", "黑暗之魂 重制版");
        id("010057D0021E8000", "铲子骑士");
        id("0100643002136000", "生化危机 启示录");
        id("010067300059A000", "玛利欧 + 疯狂兔子 王国之战");
        id("0100E46003042000", "玛利欧 + 疯狂兔子 王国之战");
        id("0100AAD01485E000", "马力欧 + 疯狂兔子 王国之战");
        id("0100FC60185AE000", "玛利欧 + 疯狂兔子 希望之星");
        id("0100317013770000", "玛利欧 + 疯狂兔子 希望之星");
        id("01008970149B0000", "疯狂兔子：传奇派对");
        id("0100770010F6C000", "疯狂兔子：奇遇派对");
        id("010069301B1D4000", "怪物猎人物语");
        id("01006B00126EC000", "铲子骑士 口袋地牢");
        id("010071F0143EA000", "火焰纹章无双 风花雪月");
        id("0100842008EC4000", "洛克人 遗产合集2");
        id("010095300212A000", "生化危机 启示录2");
        id("010099C022B96000", "超级马力欧 银河");
        id("0100AE00096EA000", "塞尔达无双 海拉鲁全明星");
        id("0100B04011742000", "怪物猎人 崛起");
        id("0100B380022AE000", "铲子骑士 对决");
        id("0100B62017E68000", "铲子骑士 挖掘");
        id("0100C2500FC20000", "斯普拉遁3");
        id("0100E21011446000", "怪物猎人物语2 破灭之翼");
        id("0100F15003E64000", "火焰纹章无双");
        id("0100FD8022DAA000", "超级马力欧 银河2");
        id("010089B00D09C000", "AI：梦境档案");
        id("01000B202041A000", "小镇惊魂");
        id("010056B015FE8000", "尼尔：机械纪元");
        id("010045C014650000", "十三机兵防卫圈");
        id("01005EA01C0FC001", "索尼克×夏特 世代重启");
        id("0100199023B2E000", "莱莎的炼金工房 ～常暗女王与秘密藏身处～ DX");
        id("01003B7023A12000", "莱莎的炼金工房 ～常暗女王与秘密藏身处～ DX");
        id("01009FB0172F4000", "海绵宝宝 宇宙摇摆");
        id("010072601DB8C000", "绝影战士");
        id("0100CF70241E8000", "死亡呼啸");
        id("010014C011146000", "深海迷航：冰点之下");
        id("010014E00DB56000", "数码宝贝物语 网络侦探 骇客追忆 完整版");
        id("010016100A186000", "蒸汽世界 劫掠 终极版");
        id("010020400E1C2000", "人狼村之谜");
        id("010020D01AD24000", "动物井");
        id("0100254027E50000", "静谧田园");
        id("010029200B6AA000", "行尸走肉 第一季");
        id("010029B018432000", "幽灵诡计");
        id("01002B30028F6000", "蔚蓝");
        id("01002CD00A51C000", "巴巴是你");
        id("010032E00E6E2000", "奥伯拉丁的回归");
        id("010036E00FB20000", "大逆转裁判 编年史");
        id("010038600B27E000", "堡垒");
        id("01003F00163CE000", "蝙蝠侠 阿卡姆之城");
        id("010040801A4C8000", "神之亵渎2");
        id("0100429011144000", "深海迷航");
        id("010043B013C5C000", "新" + MID + "美妙世界");
        id("01004BD017080000", "幻想水浒传 I&II HD 重制版");
        id("010051701FB46000", "怪物列车2");
        id("0100698009C6E000", "神之亵渎");
        id("01006C5015E84000", "极乐迪斯科");
        id("010075001CDAA000", "胡闹装修 终极版");
        id("01007B600D5BC000", "鬼泣3 特别版");
        id("01007BB017812000", "传送门");
        id("010089C01E9CA000", "蒸汽世界 劫掠2");
        id("01008C8012920000", "消逝的光芒");
        id("010090C022978004", "王国之心 梦中降生");
        id("010092B0091D0000", "团队索尼克赛车");
        id("01009320084A4000", "蒸汽世界 挖矿");
        id("0100A5C00D162000", "茶杯头");
        id("0100A83022A22000", "绝对魔权");
        id("0100ABD01785C000", "传送门2");
        id("0100B1A00D8CE000", "毁灭战士 永恒");
        id("0100BC300CB48000", "最终幻想X/X-2 HD 重制版");
        id("0100BD400DC52000", "灵魂摆渡人");
        id("0100BF00112C0000", "凯瑟琳 FULL BODY");
        id("0100C2A01A730000", "三国志8 REMAKE");
        id("0100CA9002322000", "蒸汽世界 挖矿2");
        id("0100CD801CE5E000", "小丑牌");
        id("0100CE4010AAC000", "最终幻想水晶编年史 重制版");
        id("0100CF401A98E000", "魂斗罗 加鲁加行动");
        id("0100D0E00E51E001", "火线迈阿密");
        id("0100D0E00E51E002", "火线迈阿密2：空号");
        id("0100D5B026844000", "银松镇");
        id("0100E44016C22000", "帕特里克的套箱");
        id("0100E65002BB8000", "星露谷物语");
        id("0100EC9010258000", "怒之铁拳4");
        id("0100ECB027316000", "和风田园慢生活");
        name("Phoenix Wright: Ace Attorney Trilogy", "逆转裁判123 成步堂精选集");
        name("Phoenix Wright: Ace Attorney Trilogy (Asia)", "逆转裁判123 成步堂精选集");
        name("Sangokushi 14 with Power Up Kit (Asia)", "三国志14 with 威力加强版");
        name("Sangokushi 14 with Power Up Kit", "三国志14 with 威力加强版");
        name("Sangokushi XIV with Power Up Kit", "三国志14 with 威力加强版");
        name("ROMANCE OF THE THREE KINGDOMS XIV with Power-Up Kit", "三国志14 with 威力加强版");
        name("ROMANCE OF THE THREE KINGDOMS XIV with Power-Up Kit (Asia)", "三国志14 with 威力加强版");
        name("ROMANCE OF THE THREE KINGDOMS XIV with Power-Up Kit (KR)", "三国志14 with 威力加强版");
        name("Hades II", "哈迪斯2");
        name("13 Sentinels: Aegis Rim", "十三机兵防卫圈");
        name("Advance Wars 1+2: Re-Boot Camp", "高级战争1+2 重制版");
        name("AI: THE SOMNIUM FILES - nirvanA Initiative", "AI：梦境档案 涅槃肇始");
        name("Animal Crossing: New Horizons", "集合啦！动物森友会");
        name("ASTLIBRA Revision", "神之天平 修订版");
        name("Astral Chain", "异界锁链");
        name("Batman: Arkham Knight", "蝙蝠侠 阿卡姆骑士");
        name("Battle Brothers", "战场兄弟");
        name("Bayonetta", "猎天使魔女");
        name("Bayonetta 2", "猎天使魔女2");
        name("Bayonetta 3", "猎天使魔女3");
        name("Bluey: The Videogame", "布鲁伊：电子游戏");
        name("Broforce", "兄贵力量");
        name("Captain Toad: Treasure Tracker", "蘑菇队长：宝藏追踪者");
        name("Captain Tsubasa 2: World Fighters", "足球小将2 世界前锋");
        name("Captain Tsubasa: Rise of New Champions", "足球小将 新秀崛起");
        name("Castlevania: Belmont's Curse", "恶魔城 贝尔蒙特的诅咒");
        name("Chained Echoes", "连锁回响");
        name("Crash Bandicoot N. Sane Trilogy", "古惑狼 疯狂三部曲");
        name("Crash Team Racing Nitro-Fueled", "古惑狼赛车 氮气风暴");
        name("CRISIS CORE –FINAL FANTASY VII– REUNION", "最终幻想7 核心危机 重聚");
        name("Cult of the Lamb", "咩咩启示录");
        name("DAVE THE DIVER", "潜水员戴夫");
        name("Dead Cells", "死亡细胞");
        name("DEAD OR ALIVE Xtreme 3 Scarlet", "死或生 沙滩排球3 绯红");
        name("Demon Slayer -Kimetsu no Yaiba- The Hinokami Chronicles 2", "鬼灭之刃 火之神血风谭2");
        name("Diablo III: Eternal Collection", "暗黑破坏神3 永恒收藏版");
        name("Digimon Story Time Stranger", "数码宝贝物语 时空异客");
        name("Dispatch", "派遣");
        name("Donkey Kong Country Returns HD", "咚奇刚 归来 HD");
        name("Double Dragon Revive", "双截龙 复苏");
        name("DRAGON BALL FIGHTERZ", "龙珠 斗士Z");
        name("DRAGON BALL Z: KAKAROT + A NEW POWER AWAKENS SET", "龙珠Z 卡卡罗特");
        name("DRAGON BALL: Sparking! ZERO", "龙珠 电光炸裂! ZERO");
        name("DRAGON QUEST III HD-2D Remake", "勇者斗恶龙3 HD-2D 重制版");
        name("DRAGON QUEST VII Reimagined", "勇者斗恶龙7 重制版");
        name("DRAGON QUEST XI S", "勇者斗恶龙XI S 寻觅逝去的时光");
        name("Europa", "欧罗巴");
        name("FANTASIAN Neo Dimension", "Fantasian 新次元");
        name("FANTASY LIFE i: The Girl Who Steals Time", "奇幻生活i 偷走时间的少女");
        name("FINAL FANTASY (Pixel Remaster)", "最终幻想 像素复刻版");
        name("FINAL FANTASY RESONANCE", "最终幻想 共鸣");
        name("FINAL FANTASY RESONANCE (Asian release)", "最终幻想 共鸣（亚洲版）");
        name("FINAL FANTASY XII THE ZODIAC AGE", "最终幻想12 黄道年代");
        name("Fire Emblem Engage", "火焰纹章 结合");
        name("Fire Emblem: Three Houses", "火焰纹章 风花雪月");
        name("GrimGrimoire OnceMore", "格林魔书 OnceMore");
        name("Hades", "哈迪斯");
        name("Hogwarts Legacy", "霍格沃茨之遗");
        name("Hollow Knight", "空洞骑士");
        name("Hollow Knight: Silksong", "空洞骑士 丝之歌");
        name("Hyrule Warriors: Age of Calamity", "塞尔达无双 灾厄启示录");
        name("Kirby and the Forgotten Land", "星之卡比 探索发现");
        name("Kirby Star Allies", "星之卡比 新星同盟");
        name("Kirby's Return to Dream Land Deluxe", "星之卡比 Wii 豪华版");
        name("LEGO 2K Drive", "乐高 2K 赛车");
        name("LEGO CITY UNDERCOVER", "乐高都市卧底");
        name("LEGO MARVEL Super Heroes", "乐高漫威超级英雄");
        name("Luigi's Mansion 3", "路易吉洋馆3");
        name("Mario & Luigi: Brothership", "马力欧与路易吉 RPG 兄弟齐航");
        name("Mario + Rabbids Kingdom Battle", "玛利欧 + 疯狂兔子 王国之战");
        name("MARIO + RABBIDS SPARKS OF HOPE", "玛利欧 + 疯狂兔子 希望之星");
        name("Rabbids: Party of Legends", "疯狂兔子：传奇派对");
        name("Donkey Kong Country: Tropical Freeze", "咚奇刚 热带寒流");
        name("Mario Kart 8 Deluxe", "马力欧卡丁车8 豪华版");
        name("Master Detective Archives: RAIN CODE", "超侦探事件簿 雾雨谜宫");
        name("Mega Man 11", "洛克人11");
        name("Mega Man Star Force Legacy Collection", "洛克人EXE 流星 遗产合集");
        name("Metroid Dread", "密特罗德 生存恐惧");
        name("Metroid Prime Remastered", "密特罗德 究极 复刻版");
        name("Mighty Morphin Power Rangers: Rita's Rewind", "恐龙战队 丽塔的倒带");
        name("Mina the Hollower", "米娜与地洞");
        name("Minecraft Dungeons II", "我的世界 地下城2");
        name("Monster Sanctuary", "怪物圣所");
        name("My Time at Sandrock", "沙石镇时光");
        name("NARUTO X BORUTO Ultimate Ninja STORM CONNECTIONS", "火影忍者 疾风传 终极风暴 羁绊");
        name("New Pokémon Snap", "新宝可梦随乐拍");
        name("NieR:Automata The End of YoRHa Edition (Asian release)", "尼尔：机械纪元");
        name("No More Heroes 3", "英雄不再3");
        name("OCTOPATH TRAVELER", "歧路旅人");
        name("OCTOPATH TRAVELER 0", "歧路旅人0");
        name("OCTOPATH TRAVELER II", "歧路旅人II");
        name("One Piece Odyssey Deluxe Edition", "海贼王 时光旅诗 豪华版");
        name("One Piece: Pirate Warriors 4", "海贼王 海贼无双4");
        name("Ori and the Will of the Wisps", "奥日与精灵意志");
        name("Paper Mario: The Thousand-Year Door", "纸片马力欧RPG 千年之门");
        name("Pepper Grinder", "胡椒研磨机");
        name("Persona 5 Royal", "女神异闻录5 皇家版");
        name("PICROSS S", "绘图方块S");
        name("PICROSS S GENESIS & Master System edition", "绘图方块S GENESIS & Master System 版");
        name("PICROSS S2", "绘图方块S2");
        name("PICROSS S3", "绘图方块S3");
        name("PICROSS S4", "绘图方块S4");
        name("PICROSS S5", "绘图方块S5");
        name("PICROSS S6", "绘图方块S6");
        name("PICROSS S7", "绘图方块S7");
        name("PICROSS S8", "绘图方块S8");
        name("PICROSS S9", "绘图方块S9");
        name("Pokémon Brilliant Diamond", "宝可梦 晶灿钻石");
        name("Pokémon Legends: Arceus", "宝可梦传说 阿尔宙斯");
        name("Pokémon Legends: Z-A", "宝可梦传说 Z-A");
        name("Pokémon Mystery Dungeon: Rescue Team DX", "宝可梦不可思议的迷宫 救助队DX");
        name("Pokémon Scarlet", "宝可梦 朱");
        name("Pokémon Shield", "宝可梦 盾");
        name("Pokémon Shining Pearl", "宝可梦 明亮珍珠");
        name("Pokémon Sword", "宝可梦 剑");
        name("Pokémon Violet", "宝可梦 紫");
        name("Pokémon: Let's Go, Eevee!", "宝可梦 Let's Go! 伊布");
        name("Pokémon: Let's Go, Pikachu!", "宝可梦 Let's Go! 皮卡丘");
        name("Resident Evil 4", "生化危机4");
        name("Resident Evil 6", "生化危机6");
        name("Sea of Stars", "星之海");
        name("SHIN MEGAMI TENSEI V: Vengeance", "真" + MID + "女神转生V 复仇");
        name("SPY×ANYA: Operation Memories", "SPY×ANYA 间谍过家家 记忆行动");
        name("Star Ocean The Second Story R", "星之海洋 第二个故事R");
        name("STEINS;GATE RE:BOOT", "命运石之门 RE:BOOT");
        name("STORY OF SEASONS: Grand Bazaar", "牧场物语 大风集市");
        name("Stray", "迷途猫");
        name("Super Mario 3D World + Bowser's Fury", "超级马力欧 3D世界 + 狂怒世界");
        name("Super Mario Bros. Wonder", "超级马力欧兄弟 惊奇");
        name("Super Mario Odyssey", "超级马力欧 奥德赛");
        name("Super Mario RPG", "超级马力欧 RPG");
        name("Super Smash Bros. Ultimate", "任天堂明星大乱斗 特别版");
        name("Tetris Effect: Connected", "俄罗斯方块效应 连接");
        name("The Binding of Isaac: Afterbirth+", "以撒的结合 胎衣+");
        name("THE HOUSE OF THE DEAD 2: Remake", "死亡之屋2 重制版");
        name("THE HOUSE OF THE DEAD: Remake", "死亡之屋 重制版");
        name("The Hundred Line -Last Defense Academy-", "百日战纪 最终防卫学园");
        name("The Legend of Heroes: Trails through Daybreak II", "英雄传说 黎之轨迹II -CRIMSON SiN-");
        name("The Legend of Zelda: Breath of the Wild", "塞尔达传说 旷野之息");
        name("The Legend of Zelda: Echoes of Wisdom", "塞尔达传说 智慧的再现");
        name("The Legend of Zelda: Link's Awakening", "塞尔达传说 织梦岛");
        name("The Legend of Zelda: Skyward Sword HD", "塞尔达传说 天空之剑 HD");
        name("The Legend of Zelda: Tears of the Kingdom", "塞尔达传说 王国之泪");
        name("The Witcher 3: Wild Hunt — Complete Edition", "巫师3 狂猎 完全版");
        name("Tiebreak: Official Game of the ATP and WTA", "决胜分 ATP/WTA 官方游戏");
        name("Tomodachi Life: Living the Dream", "朋友收藏集 梦中生活");
        name("Trails in the Sky 1st Chapter", "空之轨迹 FC");
        name("Trails in the Sky 2nd Chapter", "空之轨迹 the 2nd");
        name("TRIANGLE STRATEGY", "三角战略");
        name("Unicorn Overlord", "圣兽之王");
        name("Untitled Goose Game", "捣蛋鹅");
        name("Viewfinder", "视角调节器");
        name("WarioWare: Get It Together!", "瓦力欧制造 一起来");
        name("Xenoblade Chronicles 2", "异度神剑2");
        name("Xenoblade Chronicles 3", "异度神剑3");
        name("Xenoblade Chronicles X: Definitive Edition", "异度神剑X 终极版");
        name("Xenoblade Chronicles: Definitive Edition", "异度神剑 决定版");
        name("Yoru, Tomosu", "夜之光");
        name("Yoshi's Crafted World", "耀西的手工世界");
        name("Ōkami HD", "大神 绝景版");
        id("010047000E9AA000", "澳网公开赛2");
        id("010086A022444000", "球比伦战记");
        id("0100E870163CA000", "蝙蝠侠：阿卡姆疯人院");
        id("0100D560102C8000", "生化奇兵：无限 完全版");
        id("01009970122E4000", "无主之地3 终极版");
        id("01002EF01A316000", "土豆兄弟");
        id("0100DBF01000A000", "火爆狂飙：天堂 重制版");
        id("010073401175E000", "古惑狼4：时机已到");
        id("0100C1F0051B6000", "咚奇刚 热带寒流");
        id("010073700E412000", "哆啦A梦 大雄的牧场物语");
        id("01009B50139A8000", "哆啦A梦 牧场物语 自然王国与和乐家人");
        id("0100D7C01F254000", "勇者斗恶龙I & II HD-2D 重制版");
        id("010032B01C6F2000", "小镇惊魂2");
        id("010038B015560000", "最终幻想战略版：伊瓦利斯编年史");
        id("0100BC60099FE000", "叛逆机械师");
        id("0100B36008F90000", "闪电十一人 英雄们的胜利之路");
        id("010027F017B12000", "邪恶冥刻");
        id("0100D2D009028000", "深入（INSIDE）");
        id("0100B1F023E08000", "这位子有人吗？");
        id("0100D7000C2C6000", "块魂 安可");
        id("010090C022978001", "王国之心 Final Mix");
        id("010090C022978003", "王国之心II Final Mix");
        id("0100BDE00862A000", "马力欧网球 王牌");
        id("0100B99019412000", "马力欧vs.咚奇刚");
        id("010012301932A000", "褪黑素");
        id("0100CBF022E18000", "NBA 2K26");
        id("0100BDF0197C8000", "从前有个块魂");
        id("010061D00DB74000", "奥日与黑暗森林 终极版");
        id("01003DC0144B6000", "星际拓荒");
        id("010062B01525C000", "女神异闻录4 黄金版");
        id("01007E301AA90000", "雷顿教授与蒸汽新世界");
        id("01007820196A6000", "荒野大镖客：救赎");
        id("0100D9F01D474000", "节奏天国 奇迹之星");
        id("01005EA01C0FC000", "索尼克×夏特 世代重启");
        id("010008C00B2F2000", "宇宙小子：拯救光明");
        id("0100599012F08000", "宇宙小子：释放光明");
        id("010076801929A000", "牧场物语 Welcome！美丽人生");
        id("0100ED400EEC2000", "牧场物语 重聚矿石镇");
        id("010006E0230AC000", "永恒传说 重制版");
        id("01007B102141A000", "英雄传说 界之轨迹 -告别塞姆利亚-");
        id("0100DA801624E000", "图尼克（TUNIC）");
        id("010089D018D18000", "人见人爱的块魂 安可+ 国王大人的小小回忆");
        id("0100CD4012DCA000", "三国志14 with 威力加强版");
        id("0100CD4012DCA800", "三国志14 with 威力加强版");
        id("01006C5012DCE000", "三国志14 with 威力加强版");
        name("AO Tennis 2", "澳网公开赛2");
        name("BALL x PIT", "球比伦战记");
        name("Batman: Arkham Asylum", "蝙蝠侠：阿卡姆疯人院");
        name("BioShock Infinite: The Complete Edition", "生化奇兵：无限 完全版");
        name("Borderlands 3 Ultimate Edition", "无主之地3 终极版");
        name("Brotato", "土豆兄弟");
        name("Burnout Paradise Remastered", "火爆狂飙：天堂 重制版");
        name("Crash Bandicoot 4: It's About Time", "古惑狼4：时机已到");
        name("Doraemon Story of Seasons", "哆啦A梦 大雄的牧场物语");
        name("Doraemon Story of Seasons: Friends of the Great Kingdom", "哆啦A梦 牧场物语 自然王国与和乐家人");
        name("DRAGON QUEST I & II HD-2D Remake", "勇者斗恶龙I & II HD-2D 重制版");
        name("DreadOut 2", "小镇惊魂2");
        name("FINAL FANTASY TACTICS - The Ivalice Chronicles", "最终幻想战略版：伊瓦利斯编年史");
        name("Iconoclasts", "叛逆机械师");
        name("INAZUMA ELEVEN: Victory Road", "闪电十一人 英雄们的胜利之路");
        name("Inscryption", "邪恶冥刻");
        name("INSIDE", "深入（INSIDE）");
        name("Is This Seat Taken?", "这位子有人吗？");
        name("Katamari Damacy REROLL", "块魂 安可");
        name("Kingdom Hearts Final Mix", "王国之心 Final Mix");
        name("Kingdom Hearts II Final Mix", "王国之心II Final Mix");
        name("Mario Tennis Aces", "马力欧网球 王牌");
        name("Mario vs. Donkey Kong", "马力欧vs.咚奇刚");
        name("Melatonin", "褪黑素");
        name("Monster Hunter Rise", "怪物猎人 崛起");
        name("Monster Hunter Stories 2: Wings of Ruin", "怪物猎人物语2 破灭之翼");
        name("NBA 2K26", "NBA 2K26");
        name("Once Upon a Katamari", "从前有个块魂");
        name("Ori and the Blind Forest: Definitive Edition", "奥日与黑暗森林 终极版");
        name("Outer Wilds", "星际拓荒");
        name("Persona 4 Golden", "女神异闻录4 黄金版");
        name("Professor Layton and the New World of Steam", "雷顿教授与蒸汽新世界");
        name("Red Dead Redemption", "荒野大镖客：救赎");
        name("Rhythm Heaven Groove", "节奏天国 奇迹之星");
        name("SONIC X SHADOW GENERATIONS", "索尼克×夏特 世代重启");
        name("Steven Universe: Save the Light", "宇宙小子：拯救光明");
        name("Steven Universe: Unleash the Light", "宇宙小子：释放光明");
        name("Story of Seasons: A Wonderful Life", "牧场物语 Welcome！美丽人生");
        name("Story of Seasons: Friends of Mineral Town", "牧场物语 重聚矿石镇");
        name("Tales of Eternia Remastered", "永恒传说 重制版");
        name("The Legend of Heroes: Trails beyond the Horizon", "英雄传说 界之轨迹 -告别塞姆利亚-");
        name("TUNIC", "图尼克（TUNIC）");
        name("We Love Katamari REROLL + Royal Reverie", "人见人爱的块魂 安可+ 国王大人的小小回忆");
        name("EA Sports FC 27", "EA Sports FC 27");
        name("MotoGP 25", "MotoGP 25");
        name("DRAGON QUEST VII Reimagined (Asian release)", "勇者斗恶龙7 重制版");
        name("AI: The Somnium Files", "AI：梦境档案");
        name("DreadOut", "小镇惊魂");
        region("01003FC01670C000", "美版");
        region("01008D7016438000", "亚版");
        region("0100317013770000", "欧美版");
        region("0100FC60185AE000", "港亚版");
        region("0100505021440000", "亚版");
        region("01001300232F4000", "港台版");
        region("010045C014650000", "日版");
        region("0100B8E016F76000", "亚版");
        region("0100A9D01C446000", "欧美日版");
    }

    private GameNames() { }

    private static void id(String titleId, String zh) {
        String id = titleId.toUpperCase(Locale.ROOT);
        BY_ID.put(id, zh);
        indexZh(id, zh);
    }

    private static void name(String english, String zh) {
        BY_NAME.put(norm(english), zh);
        BY_REGION.putIfAbsent(noRegion(norm(english)), zh);
        BY_PUNCT.putIfAbsent(punct(norm(english)), zh);
    }

    private static void addBucket(Map<String, List<String>> map, String key, String titleId) {
        if (key == null || key.isEmpty()) return;
        List<String> ids = map.get(key);
        if (ids == null) map.put(key, ids = new ArrayList<>(2));
        if (!ids.contains(titleId)) ids.add(titleId);
    }

    /** Normalised name with only a-z, 0-9 and Han characters kept (the form the asset tables' game keys are compared in) */
    private static String compactKey(String s) {
        if (s == null || s.isEmpty()) return "";
        String low = Normalizer.normalize(s, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        StringBuilder sb = new StringBuilder(low.length());
        for (int i = 0; i < low.length(); i++) {
            char c = low.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= '0' && c <= '9') || (c >= 0x4E00 && c <= 0x9FFF)) sb.append(c);
        }
        return sb.toString();
    }

    /** compactKey of a Chinese name with at least two Han characters, else "" (names too short make too many false siblings) */
    private static String zhSiblingKey(String zh) {
        String key = compactKey(zh);
        int han = 0;
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (c >= 0x4E00 && c <= 0x9FFF) han++;
        }
        return han >= 2 ? key : "";
    }

    private static void indexZh(String titleId, String zh) {
        String key = zhSiblingKey(zh);
        if (!key.isEmpty()) addBucket(BY_ZH, key, titleId);
    }

    private static synchronized void ensureHandZhIndexed() {
        if (handZhIndexed) return;
        try {
            for (Map.Entry<String, String> e : BY_ID.entrySet()) indexZh(e.getKey(), e.getValue());
            handZhIndexed = true;
        } catch (ConcurrentModificationException e) {
            // the asset table is being read: the next call indexes the rest
        }
    }

    private static void addAll(List<String> out, Set<String> seen, List<String> ids) {
        if (ids == null) return;
        try {
            for (String id : ids) if (seen.add(id)) out.add(id);
        } catch (ConcurrentModificationException e) {
            // the asset table is being read: what was added is kept
        }
    }

    /** A row of cheats/zh-game-names.tsv: an English name and its Chinese name */
    public static void feed(String english, String zh) {
        if (english == null || zh == null) return;
        BY_SCANNED.clear();
        String en = english.trim(), z = zh.trim();
        if (en.isEmpty() || z.isEmpty()) return;
        String key = norm(en);
        if (key.isEmpty()) return;
        if (handKeys == null) handKeys = new HashSet<>(BY_NAME.keySet());
        if (handKeys.contains(key)) return;   // the hand-written table wins
        for (String hand : handKeys) {
            if (hand.length() > key.length() && hand.startsWith(key) && subtitleish(": " + hand.substring(key.length() + 1))) return;
            if (key.length() > hand.length() && key.startsWith(hand) && subtitleish(": " + key.substring(hand.length() + 1))) return;
        }
        name(en, z);
    }

    /** A row of cheats/zh-game-ids.tsv: a Title ID, its Chinese name and the game key its regional releases share */
    public static void feedId(String titleId, String zh, String game) {
        if (titleId == null) return;
        BY_SCANNED.clear();
        String id = titleId.trim().toUpperCase(Locale.ROOT);
        if (id.length() != 16) return;
        String z = zh == null ? "" : zh.trim();
        String g = game == null ? "" : game.trim();
        String byName = g.isEmpty() ? null : BY_NAME.get(g);
        if (byName != null) z = byName;
        if (!z.isEmpty()) BY_ID.putIfAbsent(id, z);
        String known = BY_ID.get(id);
        if (known != null) indexZh(id, known);
        if (g.isEmpty()) return;
        GAME_OF.put(id, g);
        addBucket(BY_GAME, g, id);
        if (g.startsWith("zh:")) return;
        String key = compactKey(g);
        if (key.length() < 4 || "retailonly".equals(key)) return;
        addBucket(BY_COMPACT, key, id);
    }

    /** The Title IDs of every regional release that shares a game with titleId (its own left out), Chinese name or game key */
    public static List<String> siblings(String titleId) {
        loaded();
        ensureHandZhIndexed();
        List<String> out = new ArrayList<>();
        if (titleId != null) {
            String id = titleId.toUpperCase(Locale.ROOT);
            Set<String> seen = new HashSet<>();
            seen.add(id);
            String g = GAME_OF.get(id);
            if (g != null) {
                addAll(out, seen, BY_GAME.get(g));
                if (!g.startsWith("zh:")) {
                    String key = compactKey(g);
                    addAll(out, seen, key.length() < 4 || "retailonly".equals(key) ? null : BY_COMPACT.get(key));
                }
            }
            String zh = BY_ID.get(id);
            if (zh != null) {
                String key = zhSiblingKey(zh);
                addAll(out, seen, key.isEmpty() ? null : BY_ZH.get(key));
            }
        }
        return out;
    }

    /** Starts reading the asset tables for the app's context (NxApp), once; of() and siblings() wait for it up to five seconds */
    public static void attach(Context c) {
        if (c == null) return;
        final Context app = c.getApplicationContext() != null ? c.getApplicationContext() : c;
        synchronized (GameNames.class) {
            if (assetLoaded || loading != null) return;
            final CountDownLatch latch = new CountDownLatch(1);
            loading = latch;
            Thread t = new Thread(() -> {
                try {
                    loadAssetTable(app);
                } finally {
                    synchronized (GameNames.class) { if (loading == latch) loading = null; }
                    latch.countDown();
                }
            }, "peanuts-game-names");
            t.setDaemon(true);
            try {
                t.start();
            } catch (Throwable e) {
                loading = null;
                loadAssetTable(app);
                latch.countDown();
            }
        }
    }

    /** Waits for the background load attach() started, at most five seconds (an interrupted wait returns at once) */
    private static void loaded() {
        CountDownLatch latch = loading;
        if (latch == null) return;
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (latch.getCount() > 0) {
            try {
                if (!latch.await(Math.max(1, until - System.nanoTime()), TimeUnit.NANOSECONDS)) return;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private static void loadAssetTable(Context c) {
        if (assetLoaded || c == null) return;
        GameNamesAsset.load(c);
        BY_SCANNED.clear();
        assetLoaded = true;
    }

    /** Lower-case English name with a single space between words, accents folded, trademark signs dropped and curly quotes and dashes plain */
    private static String norm(String s) {
        if (s == null) return "";
        StringBuilder sb = new StringBuilder(s.length());
        boolean space = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == 169 || c == 174 || c == 8482) continue;   // copyright, registered, trademark
            if (c == 700) c = '\'';                             // modifier letter apostrophe
            else if (c == 8722) c = '-';                        // minus sign
            else if (c == 8216 || c == 8217) c = '\'';
            else if (c == 8220 || c == 8221) c = '"';
            else if (c >= 8208 && c <= 8213) c = '-';           // hyphens and dashes
            if (Character.isWhitespace(c)) space = true;
            else {
                if (space && sb.length() > 0) sb.append(' ');
                sb.append(Character.toLowerCase(c));
                space = false;
            }
        }
        return sb.toString();
    }

    /** The name without its trailing region tag: "Game (US)" -> "Game"; the name itself when it has none */
    private static String noRegion(String s) {
        String t = s.trim();
        if (t.endsWith(")") || t.endsWith("]")) {
            int open = t.lastIndexOf(t.charAt(t.length() - 1) == ')' ? '(' : '[');
            if (open > 0 && isRegion(t.substring(open + 1, t.length() - 1).trim())) return t.substring(0, open).trim();
        }
        return t;
    }

    private static boolean isRegion(String tag) {
        for (String r : REGIONS) if (r.equals(tag)) return true;
        return false;
    }

    private static boolean subtitleish(String s) {
        String t = s.trim();
        return t.startsWith(":") || t.startsWith("-");
    }

    /** The name's letters and digits with single spaces ("Game: Sub-title" -> "game subtitle") */
    private static String punct(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        boolean gap = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isLetterOrDigit(c)) {
                if (gap && sb.length() > 0) sb.append(' ');
                sb.append(c);
                gap = false;
            } else gap = true;
        }
        return sb.toString();
    }

    /** The Chinese name for a normalised English name, allowing for region suffixes and subtitles; null when none is known */
    private static String byName(String s) {
        String key = norm(s);
        if (key.isEmpty()) return null;
        String zh = BY_NAME.get(key);
        if (zh != null) return zh;
        while (true) {
            String bare = noRegion(key);
            if (!bare.equals(key)) {
                if (bare.isEmpty()) return null;
                String hit = BY_NAME.get(bare);
                if (hit == null) hit = BY_REGION.get(bare);
                if (hit != null) return hit;
                key = bare;
            } else {
                for (Map.Entry<String, String> e : BY_NAME.entrySet()) {
                    String other = noRegion(e.getKey());
                    if (other.length() > key.length() && other.startsWith(key)) {
                        if (subtitleish(other.substring(key.length()))) return e.getValue();
                    } else if (key.length() > other.length() && key.startsWith(other) && subtitleish(key.substring(other.length()))) {
                        return e.getValue();
                    }
                }
                String plain = punct(key);
                if (plain.isEmpty()) return null;
                String hit = BY_PUNCT.get(plain);
                if (hit != null) return hit;
                for (Map.Entry<String, String> e : BY_PUNCT.entrySet()) {
                    String known = e.getKey();
                    if (known.length() > plain.length() && known.startsWith(plain + " ")) {
                        if (subtitleish(": " + known.substring(plain.length() + 1))) return e.getValue();
                    } else if (plain.length() > known.length() && plain.startsWith(known + " ") && subtitleish(": " + plain.substring(known.length() + 1))) {
                        return e.getValue();
                    }
                }
                return null;
            }
        }
    }

    /** The Chinese name of a game from its Title ID or its English name, or name when no table knows it (null stays null) */
    public static String of(String titleId, String name) {
        loaded();
        if (titleId != null && !titleId.isEmpty()) {
            String upper = titleId.toUpperCase(Locale.ROOT);
            String zh = BY_ID.get(upper);
            if (zh != null) return zh;
            String viaAlias = viaAlias(upper);   // a regional Title ID with no row of its own: the profile it is served by (Aliases.source)
            if (viaAlias != null) return viaAlias;
        }
        if (name != null && !name.isEmpty()) {
            String cached = BY_SCANNED.get(name);
            if (cached != null) {
                if (!cached.isEmpty()) return cached;
            } else {
                try {
                    String zh = byName(name);
                    if (assetLoaded && name.length() <= 512) BY_SCANNED.put(name, zh != null ? zh : "");
                    if (zh != null) return zh;
                } catch (ConcurrentModificationException e) {
                    // the asset table is being read: answer without the cache
                }
            }
        }
        return name;
    }

    /** The Chinese name of the profile a regional Title ID is served by (Aliases.source), null when unknown or not aliased */
    private static String viaAlias(String titleId) {
        if (!aliasSought) {
            aliasSought = true;
            try {
                Method m = Class.forName("dev.peanuts.build.Aliases").getDeclaredMethod("source", String.class);
                aliasSource = m;
                m.setAccessible(true);
            } catch (Throwable t) {
                aliasSource = null;
            }
        }
        Method m = aliasSource;
        if (m == null) return null;
        try {
            Object src = m.invoke(null, titleId);
            return src == null ? null : BY_ID.get(src.toString().toUpperCase(Locale.ROOT));
        } catch (Throwable t) {
            return null;
        }
    }

    private static void region(String titleId, String tag) {
        if (titleId != null && tag != null) REGION.put(titleId.toUpperCase(Locale.ROOT), tag);
    }

    /** The region tag of a Title ID (美版, 亚版, 欧美版, ...), or null when it has none */
    public static String regionOf(String titleId) {
        return titleId == null ? null : REGION.get(titleId.toUpperCase(Locale.ROOT));
    }

    /** The Chinese name of a catalog entry (GameCatalog's list), by Title ID or English name */
    public static String catalog(String titleId, String name) { return of(titleId, name); }

    /** The grouping key of a game in the lists: its Chinese name, then the group its regional releases share */
    public static String groupKey(String titleId, String name) {
        String id = titleId == null ? "" : titleId.toUpperCase(Locale.ROOT);
        loaded();
        String zh = catalog(titleId, name);
        String zhKey = "";
        String known = id.isEmpty() ? null : BY_ID.get(id);
        if (known != null) zhKey = zhSiblingKey(known);
        String group;
        if (zhKey.isEmpty()) {
            String g = id.isEmpty() ? null : GAME_OF.get(id);
            group = g == null || g.isEmpty() ? "t:" + id : "g:" + g;
        } else group = "z:" + zhKey;
        return zh + '\0' + group;
    }
}
