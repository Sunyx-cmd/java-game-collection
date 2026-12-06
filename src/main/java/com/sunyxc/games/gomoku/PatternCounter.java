/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.gomoku;

/**
 * 棋型/单点评估工具。
 *
 * <p>核心思想：评估"如果某颜色落在某个空点"的价值。对四个方向分别统计
 * 连续同色棋子长度和两端是否为空，再查表得到棋型分：</p>
 * <pre>
 * 长度 ≥ 5      成五      10_000_000（直接获胜）
 * 长度 = 4      两端空 → 活四 1_000_000；一端空 → 冲四 100_000
 * 长度 = 3      两端空 → 活三 50_000； 一端空 → 眠三 5_000
 * 长度 = 2      两端空 → 活二 1_000；  一端空 → 眠二 200
 * 长度 = 1      两端空 → 活一 20；     一端空 → 5
 * </pre>
 *
 * <p>该函数同时用于 AI 候选点排序与进攻/防守打分，是"棋感"的基础。
 * 它不考虑"跳子"棋型（如 X_XX），这类棋型由搜索深度来弥补。</p>
 */
public final class PatternCounter {

    private static final int WIN_SCORE = 10_000_000;

    private PatternCounter() {
        // 工具类，禁止实例化
    }

    /**
     * 假设指定颜色落在空点 {@code (row, col)} 后，该点的棋型总分（四方向求和）。
     * 该点已有棋子时返回 {@link Integer#MIN_VALUE}，表示不可落子。
     */
    public static int pointScore(Board board, int row, int col, Stone stone) {
        if (!board.isEmpty(row, col)) {
            return Integer.MIN_VALUE;
        }
        int total = 0;
        for (int[] direction : GomokuJudge.DIRECTIONS) {
            total += directionScore(board, row, col, direction[0], direction[1], stone);
        }
        return total;
    }

    /** 单方向的连续长度 + 空端数量对应的棋型分。 */
    public static int patternScore(int length, int openEnds) {
        if (length >= 5) {
            return WIN_SCORE;
        }
        if (length == 4) {
            return openEnds >= 2 ? 1_000_000 : openEnds == 1 ? 100_000 : 0;
        }
        if (length == 3) {
            return openEnds >= 2 ? 50_000 : openEnds == 1 ? 5_000 : 0;
        }
        if (length == 2) {
            return openEnds >= 2 ? 1_000 : openEnds == 1 ? 200 : 0;
        }
        if (length == 1) {
            return openEnds >= 2 ? 20 : openEnds == 1 ? 5 : 0;
        }
        return 0;
    }

    private static int directionScore(Board board, int row, int col, int dRow, int dCol, Stone stone) {
        int forward = count(board, row, col, dRow, dCol, stone);
        int backward = count(board, row, col, -dRow, -dCol, stone);
        int length = 1 + forward + backward;
        boolean openForward = isOpen(board, row + (forward + 1) * dRow, col + (forward + 1) * dCol);
        boolean openBackward = isOpen(board, row - (backward + 1) * dRow, col - (backward + 1) * dCol);
        int openEnds = (openForward ? 1 : 0) + (openBackward ? 1 : 0);
        return patternScore(length, openEnds);
    }

    private static int count(Board board, int row, int col, int dRow, int dCol, Stone stone) {
        int count = 0;
        int currentRow = row + dRow;
        int currentCol = col + dCol;
        while (board.get(currentRow, currentCol) == stone) {
            count++;
            currentRow += dRow;
            currentCol += dCol;
        }
        return count;
    }

    private static boolean isOpen(Board board, int row, int col) {
        return board.isEmpty(row, col);
    }
}
