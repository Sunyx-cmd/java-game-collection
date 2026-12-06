/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.gomoku;

import java.util.Locale;

/**
 * 五子棋坐标解析。
 *
 * <p>支持三种写法：</p>
 * <ul>
 *   <li>行列数字：{@code "8 8"}（行、列都从 1 开始）</li>
 *   <li>逗号分隔：{@code "8,8"}、{@code "8，8"}</li>
 *   <li>字母列 + 数字行：{@code "H8"}、{@code "h8"}（列 A~O，行 1~15）</li>
 * </ul>
 *
 * <p>返回值统一为从 0 开始的行列下标 {@code int[]{row, col}}，非法输入返回 {@code null}。
 * 把解析从交互类里独立出来，既能被单元测试直接覆盖，也避免"字母列已从 0 开始、
 * 却和 1 起的行列输入共用同一个 {@code -1} 处理"而出现差一列的问题。</p>
 */
public final class CoordinateParser {

    private CoordinateParser() {
        // 工具类，禁止实例化
    }

    /**
     * 解析一个坐标输入。
     *
     * @param input 用户输入
     * @param size  棋盘边长（15）
     * @return {@code {row, col}}（0 起）；无法解析或越界时返回 {@code null}
     */
    public static int[] parse(String input, int size) {
        if (input == null) {
            return null;
        }
        String normalized = input.replace(',', ' ').replace('，', ' ').trim();
        if (normalized.isEmpty()) {
            return null;
        }
        String[] parts = normalized.split("\\s+");
        int row;
        int col;
        if (parts.length == 2) {
            row = parsePositive(parts[0]);
            col = parsePositive(parts[1]);
        } else if (parts.length == 1) {
            String token = parts[0].toUpperCase(Locale.ROOT);
            if (token.length() < 2) {
                return null;
            }
            char letter = token.charAt(0);
            if (letter < 'A' || letter >= 'A' + size) {
                return null;
            }
            // 字母本身是 0 起的列号，这里先转成 1 起，后面统一做越界与 -1 处理，
            // 避免"字母输入被多减一列"的经典错误。
            col = letter - 'A' + 1;
            row = parsePositive(token.substring(1));
        } else {
            return null;
        }
        if (row < 1 || row > size || col < 1 || col > size) {
            return null;
        }
        return new int[]{row - 1, col - 1};
    }

    private static int parsePositive(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
