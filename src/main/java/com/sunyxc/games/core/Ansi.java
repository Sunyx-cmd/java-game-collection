/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.core;

/**
 * ANSI 终端颜色常量与开关。
 *
 * <p>设计要点：颜色只是"锦上添花"，绝不能污染被重定向的输出。
 * 因此当 {@link System#console()} 不可用（输出被重定向到文件、CI 环境、
 * 或显式传入 {@code --no-color}）时自动关闭颜色，保证脚本化测试与
 * 截图工具拿到的是纯文本。</p>
 */
public final class Ansi {

    /** 重置所有样式。 */
    public static final String RESET = "\u001B[0m";
    /** 加粗。 */
    public static final String BOLD = "\u001B[1m";
    /** 变暗。 */
    public static final String DIM = "\u001B[2m";

    /** 常用前景色。 */
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";

    private static boolean enabled = detect();

    private Ansi() {
        // 工具类，禁止实例化
    }

    /** 当前是否输出 ANSI 转义序列。 */
    public static boolean isEnabled() {
        return enabled;
    }

    /** 强制开启/关闭颜色；主要供测试与命令行参数使用。 */
    public static void setEnabled(boolean value) {
        enabled = value;
    }

    /**
     * 用指定样式包裹文本；颜色关闭时原样返回。
     *
     * @param style 样式转义序列，例如 {@link #GREEN}
     * @param text  原始文本
     * @return 可能带样式的文本
     */
    public static String paint(String style, String text) {
        if (!enabled || text == null || text.isEmpty()) {
            return text;
        }
        return style + text + RESET;
    }

    /**
     * 自动探测：显式系统属性优先，其次 NO_COLOR/CI 环境变量，
     * 最后要求存在真实终端（JDK 22+ 通过反射调用 Console#isTerminal）。
     */
    private static boolean detect() {
        String property = System.getProperty("sunyxc.ansi");
        if (property != null) {
            return Boolean.parseBoolean(property);
        }
        if (System.getenv("NO_COLOR") != null || System.getenv("CI") != null) {
            return false;
        }
        java.io.Console console = System.console();
        if (console == null) {
            return false;
        }
        try {
            // isTerminal() 是 JDK 22 新增方法；旧版本回退为"存在控制台即视为终端"。
            java.lang.reflect.Method method = java.io.Console.class.getMethod("isTerminal");
            Object result = method.invoke(console);
            return Boolean.TRUE.equals(result);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return true;
        }
    }
}
