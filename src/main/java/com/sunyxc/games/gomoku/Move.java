/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.gomoku;

import java.util.Locale;
import java.util.Objects;

/**
 * 一步落子：坐标 + 棋色。
 *
 * <p>坐标从 0 开始；面向玩家的显示使用
 * "列字母 + 行号（1 起）"，例如 {@code (7, 7)} 显示为 {@code H8}（天元）。</p>
 */
public final class Move {

    private final int row;
    private final int col;
    private final Stone stone;

    public Move(int row, int col, Stone stone) {
        this.row = row;
        this.col = col;
        this.stone = Objects.requireNonNull(stone, "stone");
    }

    public int row() {
        return row;
    }

    public int col() {
        return col;
    }

    public Stone stone() {
        return stone;
    }

    /** 面向玩家的坐标标签，如 {@code H8}。 */
    public String label() {
        return columnLetter(col) + (row + 1);
    }

    /** 列号转列字母。 */
    public static String columnLetter(int col) {
        return String.valueOf((char) ('A' + col)).toUpperCase(Locale.ROOT);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Move)) {
            return false;
        }
        Move move = (Move) other;
        return row == move.row && col == move.col && stone == move.stone;
    }

    @Override
    public int hashCode() {
        return Objects.hash(row, col, stone);
    }

    @Override
    public String toString() {
        return stone.symbol() + "@" + label();
    }
}
