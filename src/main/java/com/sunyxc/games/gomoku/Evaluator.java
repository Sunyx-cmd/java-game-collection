/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.gomoku;

/**
 * 五子棋局面评估函数：对四个方向上的所有五格窗口做模式统计。
 *
 * <p>对某个颜色，遍历每个方向、每个起点构成的五格窗口：</p>
 * <ul>
 *   <li>窗口内同时有双方棋子 → 该窗口无价值，跳过；</li>
 *   <li>否则按该颜色棋子数 {@code k} 计分，权重为非线性表
 *       （越接近成五权重越大）；</li>
 *   <li>最终分数 = 己方窗口分 - 对手窗口分 × 防守系数。</li>
 * </ul>
 *
 * <p>实现简单、无需维护棋型状态机，适合作为 α-β 搜索的叶子评估。
 * 早期版本曾用大于 1 的防守系数（1.2），实测发现会让 AI 在等价交换时过度拆棋、
 * 反而变弱，因此最终采用对称计分（系数 1.0）；该调参过程记录在
 * {@code docs/IMPLEMENTATION_LOG.md} 第 4.4 节。</p>
 */
public final class Evaluator {

    /** 窗口内出现 5 颗同色棋子的分值，与搜索层的必胜分同一量级。 */
    public static final int FIVE_SCORE = 1_000_000;

    private static final int[] WINDOW_WEIGHTS = {0, 10, 100, 1_000, 10_000, FIVE_SCORE};

    /** 防守权重：对手棋型计入比例。对称计分 1.0；早期用 1.2 时 AI 过于保守，实测后改回。 */
    private static final double DEFENSE_FACTOR = 1.0;

    private Evaluator() {
        // 工具类，禁止实例化
    }

    /**
     * 从 {@code me} 的视角评估整个局面（越大越有利）。
     *
     * @param board 当前棋盘
     * @param me    评估视角的棋色
     */
    public static int score(Board board, Stone me) {
        long own = windowScore(board, me);
        long opponent = windowScore(board, me.opposite());
        long value = own - (long) (opponent * DEFENSE_FACTOR);
        if (value > Integer.MAX_VALUE - 1) {
            return Integer.MAX_VALUE - 1;
        }
        if (value < Integer.MIN_VALUE + 1) {
            return Integer.MIN_VALUE + 1;
        }
        return (int) value;
    }

    /** 统计某个颜色的全部五格窗口得分。 */
    public static long windowScore(Board board, Stone stone) {
        long total = 0;
        for (int[] direction : GomokuJudge.DIRECTIONS) {
            int dRow = direction[0];
            int dCol = direction[1];
            for (int row = 0; row < Board.SIZE; row++) {
                for (int col = 0; col < Board.SIZE; col++) {
                    if (!board.inBounds(row + 4 * dRow, col + 4 * dCol)) {
                        continue;
                    }
                    int mine = 0;
                    boolean blocked = false;
                    for (int k = 0; k < 5; k++) {
                        Stone current = board.get(row + k * dRow, col + k * dCol);
                        if (current == stone) {
                            mine++;
                        } else if (current != Stone.EMPTY) {
                            blocked = true;
                            break;
                        }
                    }
                    if (!blocked) {
                        total += WINDOW_WEIGHTS[mine];
                    }
                }
            }
        }
        return total;
    }
}
