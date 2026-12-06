/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.core;

/**
 * 终端文本对齐工具。
 *
 * <p>中文在等宽终端中占两个字符宽度，{@link String#format} 的 {@code %-16s}
 * 按字符数补齐会导致中英混排的表格错位。本工具按"显示宽度"补齐：
 * 中日韩文字、全角标点计 2 列，其余计 1 列。</p>
 */
public final class TextAlign {

    private TextAlign() {
        // 工具类，禁止实例化
    }

    /** 计算字符串在等宽终端中的显示宽度。 */
    public static int displayWidth(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        int width = 0;
        for (int i = 0; i < text.length(); ) {
            int codePoint = text.codePointAt(i);
            width += isWide(codePoint) ? 2 : 1;
            i += Character.charCount(codePoint);
        }
        return width;
    }

    /** 按显示宽度在右侧补空格；超宽时原样返回。 */
    public static String padRight(String text, int width) {
        String value = text == null ? "" : text;
        int padding = width - displayWidth(value);
        if (padding <= 0) {
            return value;
        }
        StringBuilder builder = new StringBuilder(value);
        for (int i = 0; i < padding; i++) {
            builder.append(' ');
        }
        return builder.toString();
    }

    /** 按显示宽度在左侧补空格。 */
    public static String padLeft(String text, int width) {
        String value = text == null ? "" : text;
        int padding = width - displayWidth(value);
        if (padding <= 0) {
            return value;
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < padding; i++) {
            builder.append(' ');
        }
        return builder.append(value).toString();
    }

    /** 粗略判断是否为"双宽"字符（CJK、全角标点、部分符号）。 */
    private static boolean isWide(int codePoint) {
        return (codePoint >= 0x1100 && codePoint <= 0x115F)
                || (codePoint >= 0x2E80 && codePoint <= 0x303E)
                || (codePoint >= 0x3041 && codePoint <= 0x33FF)
                || (codePoint >= 0x3400 && codePoint <= 0x4DBF)
                || (codePoint >= 0x4E00 && codePoint <= 0x9FFF)
                || (codePoint >= 0xA000 && codePoint <= 0xA4CF)
                || (codePoint >= 0xAC00 && codePoint <= 0xD7A3)
                || (codePoint >= 0xF900 && codePoint <= 0xFAFF)
                || (codePoint >= 0xFE30 && codePoint <= 0xFE4F)
                || (codePoint >= 0xFF00 && codePoint <= 0xFF60)
                || (codePoint >= 0xFFE0 && codePoint <= 0xFFE6)
                || (codePoint >= 0x20000 && codePoint <= 0x3FFFD);
    }
}
