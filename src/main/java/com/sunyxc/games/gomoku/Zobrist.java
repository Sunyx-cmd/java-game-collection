/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.gomoku;

import java.util.Random;

/**
 * Zobrist 哈希表：为"某颜色落在某格"预先随机生成 64 位整数。
 *
 * <p>棋盘哈希值 = 所有棋子对应随机数的异或和。落子/撤子只需一次异或，
 * 增删都是 O(1)，用于置换表（Transposition Table）快速识别重复局面。
 * 随机数用固定种子生成，保证同一程序的不同运行之间哈希稳定（便于调试与测试）。</p>
 */
public final class Zobrist {

    private static final long[][] BLACK = new long[Board.SIZE][Board.SIZE];
    private static final long[][] WHITE = new long[Board.SIZE][Board.SIZE];

    static {
        Random random = new Random(2026_12_06L);
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                BLACK[row][col] = random.nextLong();
                WHITE[row][col] = random.nextLong();
            }
        }
    }

    private Zobrist() {
        // 工具类，禁止实例化
    }

    /** 取某个棋子落在某格的随机数。 */
    public static long value(Stone stone, int row, int col) {
        switch (stone) {
            case BLACK:
                return BLACK[row][col];
            case WHITE:
                return WHITE[row][col];
            default:
                return 0L;
        }
    }
}
