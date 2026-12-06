/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.core;

import java.util.Locale;

/**
 * 时长格式化：小于 1 秒显示毫秒，否则显示保留一位小数的秒数。
 *
 * <p>{@code 0.0 秒} 这种输出会让快速完成的局显得像统计错误，
 * 统一格式化后控制台与统计报表的表述更自然。</p>
 */
public final class DurationText {

    private DurationText() {
        // 工具类，禁止实例化
    }

    /** 把毫秒数格式化为可读时长。 */
    public static String format(long millis) {
        if (millis < 1_000L) {
            return millis + " ms";
        }
        return String.format(Locale.ROOT, "%.1f 秒", millis / 1000.0);
    }
}
