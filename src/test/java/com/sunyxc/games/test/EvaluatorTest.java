/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test;

import com.sunyxc.games.gomoku.Board;
import com.sunyxc.games.gomoku.Evaluator;
import com.sunyxc.games.gomoku.PatternCounter;
import com.sunyxc.games.gomoku.Stone;

/**
 * Evaluator / PatternCounter 单元测试：棋型分值顺序与评估方向性。
 */
public final class EvaluatorTest {

    private static void place(Board board, Stone stone, int... positions) {
        for (int i = 0; i + 1 < positions.length; i += 2) {
            board.place(positions[i], positions[i + 1], stone);
        }
    }

    @Test
    public void patternOrderingOpenFourFourOpenThree() {
        Board openFourBoard = new Board();
        place(openFourBoard, Stone.BLACK, 7, 4, 7, 5, 7, 6);
        int openFour = PatternCounter.pointScore(openFourBoard, 7, 3, Stone.BLACK);

        Board fourBoard = new Board();
        place(fourBoard, Stone.BLACK, 7, 4, 7, 5, 7, 6);
        place(fourBoard, Stone.WHITE, 7, 2);
        int four = PatternCounter.pointScore(fourBoard, 7, 3, Stone.BLACK);

        Board openThreeBoard = new Board();
        place(openThreeBoard, Stone.BLACK, 7, 5, 7, 6);
        int openThree = PatternCounter.pointScore(openThreeBoard, 7, 4, Stone.BLACK);

        Assert.assertTrue("活四应高于冲四: " + openFour + " vs " + four, openFour > four);
        Assert.assertTrue("冲四应高于活三: " + four + " vs " + openThree, four > openThree);
        Assert.assertTrue("棋型分应为正", openThree > 0);
    }

    @Test
    public void fiveScoresHighest() {
        Board board = new Board();
        place(board, Stone.BLACK, 7, 4, 7, 5, 7, 6, 7, 7);
        int five = PatternCounter.pointScore(board, 7, 3, Stone.BLACK);
        // 成五分值 = 主方向成五分 + 其他方向小棋型分，因此 >= 成五基准分
        Assert.assertTrue("成五分值应不低于基准分: " + five,
                five >= PatternCounter.patternScore(5, 2));
        Assert.assertTrue(five > PatternCounter.patternScore(4, 2));
    }

    @Test
    public void evaluatorFavorsOwnStrongShape() {
        Board board = new Board();
        place(board, Stone.BLACK, 7, 4, 7, 5, 7, 6);
        Assert.assertTrue("黑方优势评分应为正", Evaluator.score(board, Stone.BLACK) > 0);
        Assert.assertTrue("白方视角评分应为负", Evaluator.score(board, Stone.WHITE) < 0);
    }

    @Test
    public void pointScoreOnOccupiedCellIsIllegal() {
        Board board = new Board();
        place(board, Stone.BLACK, 7, 7);
        Assert.assertEquals(Integer.MIN_VALUE,
                PatternCounter.pointScore(board, 7, 7, Stone.BLACK));
    }
}
