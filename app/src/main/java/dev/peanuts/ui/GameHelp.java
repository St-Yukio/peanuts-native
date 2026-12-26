package dev.peanuts.ui;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * What each row of a game's page does, for the bottom screen's explanation of the row the focus is on (GamePage; the game's page in areas). Keyed by the
 * row's title as upstream builds it (GameAreas has the same titles). For this game only: a value set on the page wins over Settings for this game.
 * Plain Java, no Android: tests/test_game_page.py runs GameHelpJvmTest on it.
 */
public final class GameHelp {
    private GameHelp() {}

    private static final Map<String, String> ALL;

    static {
        Map<String, String> m = new HashMap<>();
        // Graphics
        m.put("GPU driver", "这个游戏运行所用的 Vulkan 驱动。在这里选定的驱动只对这个游戏生效；「默认」跟随「设置」。");
        m.put("Resolution", "游戏渲染的分辨率。越高越清晰，但更吃 GPU。下次启动开始生效。");
        m.put("Window", "游戏窗口的大小，与它的 3D 场景分开设置。供测试用。");
        m.put("3D scene", "窗口内 3D 场景的大小。菜单和文字保持清晰。下次启动开始生效。");
        m.put("Console mode", "主机模式按电视输出来渲染，最高 1080p；掌机模式按 Switch 自带屏幕来渲染，负载更轻，并启用触摸屏。");
        m.put("Resolution scale", "按游戏请求分辨率的倍数来渲染画面。高于 1 倍更清晰也更重，低于 1 倍更轻。下次启动开始生效。");
        m.put("Upscaler", "画面放大到屏幕的方式。FSR 和 SGSR 还会顺便锐化。游戏运行中会立即生效。");
        m.put("Motion clarity", "放大前保留多少帧的信息。「稳健」抑制闪烁，「清晰」减少拖影。");
        m.put("Sharpness", "放大锐化画面的强度。越高越锐利，但可能出现硬边。");
        m.put("Temporal sharpness", "放大锐化画面的强度。越高越锐利，但可能出现硬边。");
        m.put("FSR sharpness", "FSR 锐化画面的强度。越高越锐利，但可能出现硬边。");
        m.put("Display", "适应：保持游戏画面比例，两侧留黑边；拉伸：铺满屏幕；填充：让能为这个屏幕比例绘制的游戏铺满。");
        m.put("Aspect ratio", "在游戏支持的情况下提供更宽的画面。下次启动开始生效。");
        m.put("Frame rate cap", "这个游戏的最高帧率。上限越低越省电、机身越凉。游戏运行中会立即生效。");
        m.put("Hold 60 fps", "有一帧迟到时仍保持 60 帧，而不是掉到 30。");
        m.put("Full game speed", "帧率下降时游戏仍按正常速度运行。关闭后游戏会随帧率变慢，和主机上一样。");
        m.put("Dynamic resolution", "场景负载高时让游戏降分辨率渲染，以保住帧率。");
        m.put("Frame generation", "在游戏原有帧之间补帧，画面更流畅但会略微增加输入延迟。已内置 Lossless.dll，开箱即用。「默认」跟随「设置」。");
        // Game options
        m.put("Switch 2 Edition", "「游玩」启动哪一个：Switch 版还是 Switch 2 版。两者共用一份存档。");
        m.put("Full vegetation", "完整渲染所有草木植被，或者减少一些以减轻 GPU 负载。");
        m.put("Hidden layers off", "跳过反正会被遮住的图层。更快；如果画面有缺失就关掉。");
        m.put("Link Play", "与托管游戏的电脑联机游玩。");
        m.put("Game language", "游戏启动时使用的语言。「默认」会跟随手机语言（游戏支持的前提下）。");
        // Controls
        m.put("Rumble", "让这个游戏震动手柄；没接手柄时震动手机。");
        m.put("Button mapping", "这个游戏里手柄按键各自对应哪个 Switch 按键。「默认」跟随「设置」。");
        m.put("On-screen controller", "此游戏的屏幕触摸按键设置：显示时机、大小、摇杆模式与布局。未单独设置的项目将跟随全局设置。");
        m.put("Controller layout", "此游戏使用的屏幕按键布局：全局布局、你为它单独做的，或游戏套件附带的。套件附带的布局不会被改动；编辑后就算你自己的了。");
        m.put("Motion sensitivity", "手机陀螺仪转动瞄准的灵敏度。下次启动开始生效。");
        m.put("amiibo", "让这个游戏在花生自带的支架上找到你的 amiibo。关闭后和以前一样找不到任何 amiibo。「默认」跟随「设置 › 用户 › amiibo」。下次启动开始生效。");
        // Companion
        m.put("Companion", "为这个游戏制作的第二屏页面：安装、更新或移除。");
        m.put("Show the companion", "游戏运行时双屏伴侣是否显示在第二屏（电视，或游戏旁边）上。");
        // Saves
        m.put("Back up saves", "把存档复制成一份可随时恢复的备份。游戏和当前存档保持原样。");
        m.put("Restore saves", "恢复一份备份。当前存档会先被备份。");
        m.put("Import save", "从 .zip 或文件夹导入存档。当前存档会先被备份。");
        m.put("Copy to another user", "把这份存档交给本机的另一个用户。对方现有存档会先被备份。");
        m.put("Delete save data", "先备份存档再删除，让游戏从头开始。");
        // Build: the area's rows of upstream's Prepare
        m.put("Prepare again", "用游戏转储重新生成游戏包，用于修复不再匹配的内容。");
        m.put("Preparing", "这个游戏正在准备中：可以放弃这个任务，或删除它留下的文件。");
        m.put("Export pack…", "把游戏包保存为一个 .zip，放在你选择的文件夹里。");
        m.put("Import pack…", "从 .zip 或文件夹导入游戏包。替换任何东西前都会先校验。");
        m.put("Folders", "游戏的游戏文件、游戏包和存档所在的位置。");
        m.put("Add to home screen", "在手机主屏上创建一个启动这个游戏的快捷方式。");
        // Help
        m.put("Played", "你在这个应用里玩这个游戏的总时长，只统计游戏运行期间。");
        m.put("Try again", "这个游戏的问题报告在你当前版本里已标为已修复：玩一下，再选「已修复」或「仍未解决」。");
        m.put("Share log…", "发送这个游戏最近一次运行或构建的日志，用于反馈问题。");
        m.put("Share log", "发送这个游戏最近一次运行的日志，用于反馈问题。");
        m.put("Share build log", "把这个游戏的构建日志打包成一个 .zip 发送，用于反馈问题。");
        m.put("Report how it runs…", "生成一份测试报告，含你的手机、GPU、驱动和版本，供使用同款 GPU 的人参考。由你自己发送。");
        // Advanced
        m.put("GPU timing", "游戏的 GPU 时间戳按什么粒度统计。按分段可让动态分辨率看到真实的 GPU 耗时。");
        m.put("Instanced draws", "把重复的网格一次画出：减轻 GPU 负载。供测试用。");
        m.put("Classic render passes", "按动态渲染之前的方式做渲染通道：在高通驱动下减轻 CPU 负载。供测试用。");
        m.put("Background pipelines", "在后台预先创建游戏的管线：只会短暂弹出，而不是卡顿。");
        m.put("RAM saver", "把纹理数据放在文件里而不是压缩进内存。需要数 GB 空闲空间。");
        m.put("Use fast cores", "让游戏里最忙的线程不跑小核。更快，也会稍微热一些。");
        m.put("Pause on return", "从别的应用切回游戏时，游戏会保持暂停，等点一下再继续。");
        m.put("Advanced switches", "应用宿主为这个游戏提供的所有开关，按区域分组并支持搜索。每个初始都是「自动」。");
        m.put("Extra environment", "游戏运行环境变量，每行一条。供测试用。");
        ALL = Collections.unmodifiableMap(m);
    }

    /** Rows that do something (a backup, a build, a share), whose value line says what they do rather than how they are set: the second screen shows no "Now" for them */
    private static final java.util.Set<String> ACTIONS = new java.util.HashSet<>(java.util.Arrays.asList(
            "Back up saves", "Restore saves", "Import save", "Copy to another user", "Delete save data", "Prepare again", "Preparing",
            "Export pack…", "Import pack…", "Install from file", "Folders", "Add to home screen", "Try again", "Share log…", "Share log", "Share build log", "Report how it runs…"));

    /** Whether the row does something rather than hold a setting */
    public static boolean action(String title) { return title != null && ACTIONS.contains(title.trim()); }

    /** What the row does, null for a row this table does not know */
    public static String of(String title) { return title == null ? null : ALL.get(title.trim()); }

    /** Every title with help, for the test */
    static java.util.Set<String> titles() { return ALL.keySet(); }
}
