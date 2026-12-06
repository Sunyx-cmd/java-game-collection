/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test.tools;

import com.sunyxc.games.gomoku.AlphaBetaAi;
import com.sunyxc.games.gomoku.AiLevel;
import com.sunyxc.games.gomoku.Board;
import com.sunyxc.games.gomoku.GomokuJudge;
import com.sunyxc.games.gomoku.Move;
import com.sunyxc.games.gomoku.Stone;
import com.sunyxc.games.sokoban.Level;
import com.sunyxc.games.sokoban.LevelLibrary;
import com.sunyxc.games.sokoban.SokobanSolver;
import com.sunyxc.games.sokoban.SokobanState;
import com.sunyxc.games.sokoban.SolveResult;

import java.util.Locale;

/**
 * 开发期基准测试：AI 对战强度与求解器性能，为文档中的"结果分析"提供真实数据。
 *
 * <p>运行方式（仓库根目录）：</p>
 * <pre>
 * java -cp "out/main;out/test" com.sunyxc.games.test.tools.AiBenchmark
 * </pre>
 */
public final class AiBenchmark {

    private AiBenchmark() {
        // 工具类，禁止实例化
    }

    public static void main(String[] args) {
        int games = args.length > 0 ? Integer.parseInt(args[0]) : 3;
        System.out.println("== 五子棋 AI 对战基准 ==");
        playSeries("困难(HARD)", AiLevel.HARD, "简单(EASY)", AiLevel.EASY, games);
        playSeries("困难(HARD)", AiLevel.HARD, "普通(NORMAL)", AiLevel.NORMAL, Math.max(2, games - 1));
        playSeries("普通(NORMAL)", AiLevel.NORMAL, "简单(EASY)", AiLevel.EASY, games);
        System.out.println();
        System.out.println("== 推箱子求解器基准（每个关卡求解 3 次取平均）==");
        solverBenchmark();
    }

    private static void playSeries(String blackLabel, AiLevel blackLevel,
                                   String whiteLabel, AiLevel whiteLevel, int games) {
        int blackWins = 0;
        int whiteWins = 0;
        int draws = 0;
        long blackNanos = 0;
        long whiteNanos = 0;
        int blackMoves = 0;
        int whiteMoves = 0;
        int blackDepthSum = 0;
        int whiteDepthSum = 0;
        int totalMoves = 0;

        for (int game = 1; game <= games; game++) {
            Board board = new Board();
            AlphaBetaAi black = new AlphaBetaAi(blackLevel, 1_000L * game);
            AlphaBetaAi white = new AlphaBetaAi(whiteLevel, 1_000L * game + 7L);
            Stone winner = Stone.EMPTY;
            boolean blackTurn = true;
            int moves = 0;
            while (!board.isFull()) {
                Stone toMove = blackTurn ? Stone.BLACK : Stone.WHITE;
                AlphaBetaAi current = blackTurn ? black : white;
                long start = System.nanoTime();
                Move move = current.chooseMove(board, toMove);
                long elapsed = System.nanoTime() - start;
                if (blackTurn) {
                    blackNanos += elapsed;
                    blackMoves++;
                    blackDepthSum += current.lastCompletedDepth();
                } else {
                    whiteNanos += elapsed;
                    whiteMoves++;
                    whiteDepthSum += current.lastCompletedDepth();
                }
                board.place(move.row(), move.col(), toMove);
                moves++;
                if (GomokuJudge.isWinningMove(board, move.row(), move.col())) {
                    winner = toMove;
                    break;
                }
                blackTurn = !blackTurn;
            }
            totalMoves += moves;
            if (winner == Stone.BLACK) {
                blackWins++;
            } else if (winner == Stone.WHITE) {
                whiteWins++;
            } else {
                draws++;
            }
            System.out.printf(Locale.ROOT, "  第 %d 局：黑 %s vs 白 %s，共 %d 手，胜者=%s%n",
                    game, blackLabel, whiteLabel, moves,
                    winner == Stone.EMPTY ? "平局" : (winner == Stone.BLACK ? "黑" : "白"));
        }
        System.out.printf(Locale.ROOT,
                "  小计：黑 %d 胜 %d 负 %d 平；黑方平均 %d ms/手（平均深度 %d），白方平均 %d ms/手（平均深度 %d）；平均 %d 手/局%n",
                blackWins, whiteWins, draws,
                averageMs(blackNanos, blackMoves), average(blackDepthSum, blackMoves),
                averageMs(whiteNanos, whiteMoves), average(whiteDepthSum, whiteMoves),
                totalMoves / games);
    }

    private static int average(int sum, int count) {
        return count == 0 ? 0 : sum / count;
    }

    private static long averageMs(long nanos, int moves) {
        return moves == 0 ? 0 : nanos / moves / 1_000_000L;
    }

    private static void solverBenchmark() {
        LevelLibrary library = LevelLibrary.loadDefault();
        long totalMs = 0;
        int totalStates = 0;
        int runs = 0;
        for (int repetition = 1; repetition <= 3; repetition++) {
            for (Level level : library.levels()) {
                SolveResult result = SokobanSolver.solve(SokobanState.initial(level));
                if (result.isSolved()) {
                    totalMs += result.elapsedMs();
                    totalStates += result.visitedStates();
                    runs++;
                }
            }
        }
        System.out.printf(Locale.ROOT, "  8 个关卡共求解 %d 次：平均 %d ms/次，平均访问 %d 状态%n",
                runs, totalMs / runs, totalStates / runs);
    }
}
