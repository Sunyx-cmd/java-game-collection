/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.gomoku;

/**
 * 五子棋胜负判定。
 *
 * <p>只在"最后落子处"检查四个方向即可：任何新的五连都必然经过刚下的那颗棋子。
 * 对每个方向分别向两侧延伸计数，总和达到 5 即胜（长连也判胜，符合无禁手规则）。</p>
 *
 * <p>方向向量：横、竖、正斜、反斜，共 4 个。</p>
 */
public final class GomokuJudge {

    /** 四方向：右、下、右下、左下。 */
    public static final int[][] DIRECTIONS = {
            {0, 1},
            {1, 0},
            {1, 1},
            {1, -1}
    };

    private GomokuJudge() {
        // 工具类，禁止实例化
    }

    /**
     * 判断刚刚落在 {@code (row, col)} 的这颗棋子是否形成五连。
     *
     * @return 是否获胜；该位置为空时返回 false
     */
    public static boolean isWinningMove(Board board, int row, int col) {
        Stone stone = board.get(row, col);
        if (stone == Stone.EMPTY) {
            return false;
        }
        for (int[] direction : DIRECTIONS) {
            int count = 1
                    + countDirection(board, row, col, direction[0], direction[1], stone)
                    + countDirection(board, row, col, -direction[0], -direction[1], stone);
            if (count >= 5) {
                return true;
            }
        }
        return false;
    }

    /** 整盘扫描是否已有胜者（测试与观战模式使用）。 */
    public static boolean hasWinner(Board board) {
        for (int[] position : board.occupied()) {
            if (isWinningMove(board, position[0], position[1])) {
                return true;
            }
        }
        return false;
    }

    /** 从相邻格开始沿一个方向数同色棋子（不含起点）。 */
    private static int countDirection(Board board, int row, int col, int dRow, int dCol, Stone stone) {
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
}
