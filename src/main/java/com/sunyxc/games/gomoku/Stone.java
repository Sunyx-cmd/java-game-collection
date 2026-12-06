/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.gomoku;

/**
 * 棋子颜色。空位也是一种"棋子状态"，便于棋盘统一填充与判断。
 */
public enum Stone {

    /** 空位。 */
    EMPTY('.'),
    /** 黑棋，先手。 */
    BLACK('X'),
    /** 白棋，后手。 */
    WHITE('O');

    private final char symbol;

    Stone(char symbol) {
        this.symbol = symbol;
    }

    /** 控制台显示的字符。 */
    public char symbol() {
        return symbol;
    }

    /** 对手棋子。 */
    public Stone opposite() {
        switch (this) {
            case BLACK:
                return WHITE;
            case WHITE:
                return BLACK;
            default:
                return EMPTY;
        }
    }
}
