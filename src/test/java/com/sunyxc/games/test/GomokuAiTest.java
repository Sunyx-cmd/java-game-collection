/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test;

import com.sunyxc.games.gomoku.AlphaBetaAi;
import com.sunyxc.games.gomoku.AiLevel;
import com.sunyxc.games.gomoku.Board;
import com.sunyxc.games.gomoku.GomokuJudge;
import com.sunyxc.games.gomoku.Move;
import com.sunyxc.games.gomoku.Stone;

/**
 * AlphaBetaAi 单元测试：必胜/必防检查、落子合法性、对局可终止。
 */
public final class GomokuAiTest {

    private static void place(Board board, Stone stone, int... positions) {
        for (int i = 0; i + 1 < positions.length; i += 2) {
            board.place(positions[i], positions[i + 1], stone);
        }
    }

    @Test
    public void aiTakesImmediateWin() {
        Board board = new Board();
        place(board, Stone.BLACK, 7, 3, 7, 4, 7, 5, 7, 6);
        place(board, Stone.WHITE, 0, 0, 0, 1, 0, 2);

        Move move = new AlphaBetaAi(AiLevel.NORMAL).chooseMove(board, Stone.BLACK);
        board.place(move.row(), move.col(), Stone.BLACK);
        Assert.assertTrue("AI 应一步成五，实际落在 " + move.label(),
                GomokuJudge.isWinningMove(board, move.row(), move.col()));
    }

    @Test
    public void aiBlocksOpponentWin() {
        Board board = new Board();
        place(board, Stone.WHITE, 7, 2, 0, 0, 0, 1);
        place(board, Stone.BLACK, 7, 3, 7, 4, 7, 5, 7, 6);

        Move move = new AlphaBetaAi(AiLevel.NORMAL).chooseMove(board, Stone.WHITE);
        Assert.assertEquals("应堵在唯一的成五点", 7, move.row());
        Assert.assertEquals("应堵在唯一的成五点", 7, move.col());
    }

    @Test
    public void aiMoveIsLegalAndTimely() {
        Board board = new Board();
        place(board, Stone.BLACK, 7, 7, 6, 8, 8, 6);
        place(board, Stone.WHITE, 7, 8, 5, 7, 8, 8);

        long start = System.nanoTime();
        Move move = new AlphaBetaAi(AiLevel.NORMAL).chooseMove(board, Stone.BLACK);
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        Assert.assertTrue("落子应在棋盘内且为空点", board.isEmpty(move.row(), move.col()));
        Assert.assertTrue("普通难度思考时间应可控，实际 " + elapsedMs + " ms", elapsedMs < 5_000);
    }

    @Test
    public void aiVsAiGameTerminates() {
        Board board = new Board();
        AlphaBetaAi black = new AlphaBetaAi(AiLevel.EASY, 1L);
        AlphaBetaAi white = new AlphaBetaAi(AiLevel.EASY, 2L);
        Stone winner = Stone.EMPTY;
        int moved = 0;

        while (!board.isFull() && moved < Board.SIZE * Board.SIZE) {
            Stone toMove = moved % 2 == 0 ? Stone.BLACK : Stone.WHITE;
            AlphaBetaAi current = toMove == Stone.BLACK ? black : white;
            Move move = current.chooseMove(board, toMove);
            Assert.assertTrue("AI 只能落在空点", board.isEmpty(move.row(), move.col()));
            board.place(move.row(), move.col(), toMove);
            moved++;
            if (GomokuJudge.isWinningMove(board, move.row(), move.col())) {
                winner = toMove;
                break;
            }
        }
        Assert.assertTrue("对局应以胜者或满盘结束", winner != Stone.EMPTY || board.isFull());
        System.out.println("  [ai] 简单难度对局结束于 " + moved + " 手，胜者=" + winner);
    }

    @Test
    public void aiOpensAtCenter() {
        Board board = new Board();
        Move move = new AlphaBetaAi(AiLevel.EASY).chooseMove(board, Stone.BLACK);
        Assert.assertEquals(Board.SIZE / 2, move.row());
        Assert.assertEquals(Board.SIZE / 2, move.col());
    }
}
