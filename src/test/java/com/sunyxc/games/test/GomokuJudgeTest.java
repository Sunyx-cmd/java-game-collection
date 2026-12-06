/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test;

import com.sunyxc.games.gomoku.Board;
import com.sunyxc.games.gomoku.GomokuJudge;
import com.sunyxc.games.gomoku.Stone;

/**
 * GomokuJudge 单元测试：四方向五连、长连、边界、被阻挡与空棋盘。
 */
public final class GomokuJudgeTest {

    private static void place(Board board, Stone stone, int... positions) {
        for (int i = 0; i + 1 < positions.length; i += 2) {
            board.place(positions[i], positions[i + 1], stone);
        }
    }

    @Test
    public void detectsHorizontalFive() {
        Board board = new Board();
        place(board, Stone.BLACK, 7, 3, 7, 4, 7, 5, 7, 6);
        place(board, Stone.WHITE, 0, 0);
        board.place(7, 7, Stone.BLACK);
        Assert.assertTrue(GomokuJudge.isWinningMove(board, 7, 7));
        Assert.assertTrue(GomokuJudge.hasWinner(board));
    }

    @Test
    public void detectsVerticalFive() {
        Board board = new Board();
        place(board, Stone.WHITE, 3, 7, 4, 7, 5, 7, 6, 7);
        board.place(7, 7, Stone.WHITE);
        Assert.assertTrue(GomokuJudge.isWinningMove(board, 7, 7));
    }

    @Test
    public void detectsMainDiagonalFive() {
        Board board = new Board();
        place(board, Stone.BLACK, 3, 3, 4, 4, 5, 5, 6, 6);
        board.place(7, 7, Stone.BLACK);
        Assert.assertTrue(GomokuJudge.isWinningMove(board, 7, 7));
    }

    @Test
    public void detectsAntiDiagonalFive() {
        Board board = new Board();
        place(board, Stone.BLACK, 3, 11, 4, 10, 5, 9, 6, 8);
        board.place(7, 7, Stone.BLACK);
        Assert.assertTrue(GomokuJudge.isWinningMove(board, 7, 7));
    }

    @Test
    public void fourInRowIsNotWin() {
        Board board = new Board();
        place(board, Stone.BLACK, 7, 3, 7, 4, 7, 5, 7, 6);
        Assert.assertFalse(GomokuJudge.isWinningMove(board, 7, 6));
        Assert.assertFalse(GomokuJudge.hasWinner(board));
    }

    @Test
    public void blockedLineIsNotWin() {
        Board board = new Board();
        place(board, Stone.BLACK, 7, 3, 7, 4, 7, 5, 7, 6);
        board.place(7, 7, Stone.WHITE);
        Assert.assertFalse(GomokuJudge.isWinningMove(board, 7, 6));
    }

    @Test
    public void worksAtBoardEdges() {
        Board top = new Board();
        place(top, Stone.BLACK, 0, 0, 0, 1, 0, 2, 0, 3);
        top.place(0, 4, Stone.BLACK);
        Assert.assertTrue(GomokuJudge.isWinningMove(top, 0, 4));

        Board corner = new Board();
        place(corner, Stone.WHITE, 14, 14, 13, 13, 12, 12, 11, 11);
        corner.place(10, 10, Stone.WHITE);
        Assert.assertTrue(GomokuJudge.isWinningMove(corner, 10, 10));
    }

    @Test
    public void sixInRowAlsoWins() {
        Board board = new Board();
        place(board, Stone.BLACK, 7, 2, 7, 3, 7, 4, 7, 5, 7, 6);
        board.place(7, 7, Stone.BLACK);
        Assert.assertTrue(GomokuJudge.isWinningMove(board, 7, 7));
    }

    @Test
    public void emptyBoardHasNoWinner() {
        Assert.assertFalse(GomokuJudge.hasWinner(new Board()));
        Assert.assertFalse(GomokuJudge.isWinningMove(new Board(), 7, 7));
    }
}
