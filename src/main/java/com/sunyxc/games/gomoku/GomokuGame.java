/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.gomoku;

import com.sunyxc.games.core.ConsoleIO;
import com.sunyxc.games.core.DurationText;
import com.sunyxc.games.core.GameRecord;
import com.sunyxc.games.core.RecordStore;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

/**
 * 五子棋单局流程：人机对战与 AI 观战。
 *
 * <p>人类执黑先行（这是最常见的教学演示方式），AI 执白。
 * 悔棋会一次撤销"玩家 + AI"两手，保证轮到玩家时局面完整。</p>
 */
public final class GomokuGame {

    private final ConsoleIO io;
    private final RecordStore store;
    private final String playerName;

    public GomokuGame(ConsoleIO io, RecordStore store, String playerName) {
        this.io = io;
        this.store = store;
        this.playerName = playerName;
    }

    /** 人机对战。 */
    public void playHumanVsAi(AiLevel level) {
        Board board = new Board();
        AlphaBetaAi ai = new AlphaBetaAi(level);
        Deque<Move> history = new ArrayDeque<>();
        long startNanos = System.nanoTime();

        io.println();
        io.println("======== 五子棋 · 人机对战（" + level.label() + "） ========");
        io.println("你执 X（黑）先行，AI 执 O（白）。目标：横、竖、斜任意方向连成五子。");

        while (true) {
            render(board);
            String input = io.readCommand(
                    "请输入坐标（如 8 8 或 H8），或命令 [undo 悔棋, restart 重开, quit 退出]: ");
            if (input == null) {
                io.println("输入结束，返回菜单。");
                return;
            }
            if (input.isEmpty()) {
                continue;
            }
            switch (input) {
                case "quit":
                case "q":
                case "exit":
                    io.println("已退出本局。");
                    return;
                case "restart":
                case "r":
                    board = new Board();
                    history.clear();
                    startNanos = System.nanoTime();
                    io.println("已重新开始。");
                    continue;
                case "undo":
                case "u":
                    undo(board, history, 2);
                    continue;
                default:
                    break;
            }

            int[] coordinate = CoordinateParser.parse(input, Board.SIZE);
            if (coordinate == null || !board.isEmpty(coordinate[0], coordinate[1])) {
                io.println("坐标无效或该点已有棋子。示例：8 8、H8（天元）。");
                continue;
            }
            Move humanMove = new Move(coordinate[0], coordinate[1], Stone.BLACK);
            board.place(humanMove.row(), humanMove.col(), Stone.BLACK);
            history.push(humanMove);
            io.println("你落子 " + humanMove.label() + "。");

            if (GomokuJudge.isWinningMove(board, humanMove.row(), humanMove.col())) {
                render(board);
                finish(board, GameRecord.RESULT_WIN, "人机对战·" + level.label(), startNanos);
                return;
            }
            if (board.isFull()) {
                render(board);
                finish(board, GameRecord.RESULT_DRAW, "人机对战·" + level.label(), startNanos);
                return;
            }

            io.println("AI（" + level.label() + "）思考中……");
            long thinkStart = System.nanoTime();
            Move aiMove = ai.chooseMove(board, Stone.WHITE);
            long thinkMs = (System.nanoTime() - thinkStart) / 1_000_000L;
            board.place(aiMove.row(), aiMove.col(), Stone.WHITE);
            history.push(aiMove);
            io.println("AI 落子 " + aiMove.label() + "（耗时 " + thinkMs + " ms）");

            if (GomokuJudge.isWinningMove(board, aiMove.row(), aiMove.col())) {
                render(board);
                io.println("AI 连成五子，你输了。");
                finish(board, GameRecord.RESULT_LOSS, "人机对战·" + level.label(), startNanos);
                return;
            }
            if (board.isFull()) {
                render(board);
                finish(board, GameRecord.RESULT_DRAW, "人机对战·" + level.label(), startNanos);
                return;
            }
        }
    }

    /** 观看两档 AI 自动对局（用于演示与算法对比）。 */
    public void playAiVsAi(AiLevel blackLevel, AiLevel whiteLevel) {
        Board board = new Board();
        AlphaBetaAi black = new AlphaBetaAi(blackLevel);
        AlphaBetaAi white = new AlphaBetaAi(whiteLevel, 7L);
        long startNanos = System.nanoTime();

        io.println();
        io.println("======== 五子棋 · AI 对局 ========");
        io.println("黑 X：" + blackLevel.label() + "   白 O：" + whiteLevel.label());

        int moveNumber = 1;
        while (!board.isFull()) {
            Stone toMove = moveNumber % 2 == 1 ? Stone.BLACK : Stone.WHITE;
            AlphaBetaAi current = toMove == Stone.BLACK ? black : white;
            long thinkStart = System.nanoTime();
            Move move = current.chooseMove(board, toMove);
            long thinkMs = (System.nanoTime() - thinkStart) / 1_000_000L;
            board.place(move.row(), move.col(), toMove);
            io.printf(Locale.ROOT, "%3d. %s %s  (%d ms)%n", moveNumber,
                    toMove == Stone.BLACK ? "X" : "O", move.label(), thinkMs);

            if (GomokuJudge.isWinningMove(board, move.row(), move.col())) {
                render(board);
                String winner = (toMove == Stone.BLACK ? "黑 X" : "白 O")
                        + "（" + current.level().label() + "）获胜";
                io.println(winner + "，共 " + moveNumber + " 手。");
                finish(board, GameRecord.RESULT_WIN,
                        "AI对局·黑" + blackLevel.label() + " vs 白" + whiteLevel.label(), startNanos);
                return;
            }
            moveNumber++;
        }
        render(board);
        io.println("棋盘已满，双方平局。");
        finish(board, GameRecord.RESULT_DRAW,
                "AI对局·黑" + blackLevel.label() + " vs 白" + whiteLevel.label(), startNanos);
    }

    // ------------------------------------------------------------------
    // 辅助方法
    // ------------------------------------------------------------------

    /** 悔棋：撤销指定手数（默认 2 手，即玩家与 AI 各一手）。 */
    private void undo(Board board, Deque<Move> history, int count) {
        if (history.isEmpty()) {
            io.println("没有可以悔的棋。");
            return;
        }
        int removed = 0;
        while (removed < count && !history.isEmpty()) {
            Move move = history.pop();
            board.remove(move.row(), move.col());
            removed++;
        }
        io.println("已悔棋 " + removed + " 手。");
    }

    private void finish(Board board, String result, String detail, long startNanos) {
        long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;
        io.println("本局共用 " + board.stoneCount() + " 手，耗时 "
                + DurationText.format(elapsedMs) + "。");
        store.add(GameRecord.now(GameRecord.GAME_GOMOKU, playerName, result, detail,
                board.stoneCount(), elapsedMs));
        io.println(store.lastSaveError() == null
                ? "本局成绩已保存。" : "（注意：成绩保存失败：" + store.lastSaveError() + "）");
    }

    /** 渲染棋盘：列 A~O，行 1~15。 */
    private void render(Board board) {
        StringBuilder out = new StringBuilder(700);
        out.append("    ");
        for (int col = 0; col < Board.SIZE; col++) {
            out.append(Move.columnLetter(col)).append(' ');
        }
        out.append('\n');
        for (int row = 0; row < Board.SIZE; row++) {
            out.append(String.format(Locale.ROOT, "%2d  ", row + 1));
            for (int col = 0; col < Board.SIZE; col++) {
                out.append(board.get(row, col).symbol()).append(' ');
            }
            out.append('\n');
        }
        io.print(out.toString());
    }
}
