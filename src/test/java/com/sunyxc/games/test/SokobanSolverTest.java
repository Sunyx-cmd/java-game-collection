/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test;

import com.sunyxc.games.core.Direction;
import com.sunyxc.games.sokoban.Level;
import com.sunyxc.games.sokoban.LevelFormatException;
import com.sunyxc.games.sokoban.LevelLibrary;
import com.sunyxc.games.sokoban.LevelParser;
import com.sunyxc.games.sokoban.MoveResult;
import com.sunyxc.games.sokoban.SokobanSolutions;
import com.sunyxc.games.sokoban.SokobanSolver;
import com.sunyxc.games.sokoban.SokobanState;
import com.sunyxc.games.sokoban.SolveResult;

import java.util.List;

/**
 * SokobanSolver 单元测试：内置关卡可解、解可回放、最优性与搜索上限。
 */
public final class SokobanSolverTest {

    private static Level parse(String body) {
        try {
            return LevelParser.parse("test", body);
        } catch (LevelFormatException e) {
            throw new IllegalStateException("测试关卡非法: " + e.getMessage(), e);
        }
    }

    @Test
    public void solvesAllBundledLevelsAndReplaysSolution() {
        LevelLibrary library = LevelLibrary.loadDefault();
        for (Level level : library.levels()) {
            SolveResult result = SokobanSolver.solve(level);
            Assert.assertTrue("内置关卡应可解: " + level.id() + " -> " + result, result.isSolved());

            SokobanState state = SokobanState.initial(level);
            for (Direction direction : result.moves()) {
                MoveResult move = state.move(direction);
                Assert.assertTrue("解中每一步都应合法: " + level.id(), move.isMoved());
                state = move.state();
            }
            Assert.assertTrue("按解回放后应通关: " + level.id(), state.isSolved());
            Assert.assertEquals("回放步数应等于解长度: " + level.id(),
                    result.length(), state.moves());

            List<Direction> predefined = SokobanSolutions.load(level.id());
            if (predefined != null) {
                Assert.assertEquals("预计算解长度应与 BFS 最优解一致: " + level.id(),
                        predefined.size(), result.length());
            }
            System.out.printf("  [solver] %-18s 最优 %3d 步，访问 %6d 状态，%4d ms%n",
                    level.id(), result.length(), result.visitedStates(), result.elapsedMs());
        }
    }

    @Test
    public void detectsUnsolvableLevel() {
        // 箱子一开始就卡在角落，永远无法到达目标点
        Level level = parse(
                "#######\n"
                + "#$    #\n"
                + "#  @  #\n"
                + "#    .#\n"
                + "#######\n");
        SolveResult result = SokobanSolver.solve(level);
        Assert.assertEquals(SolveResult.Status.UNSOLVABLE, result.status());
    }

    @Test
    public void reportsStateLimit() {
        Level level = parse(
                "#######\n"
                + "#  .  #\n"
                + "#  $  #\n"
                + "#  @  #\n"
                + "#######\n");
        SolveResult result = SokobanSolver.solve(SokobanState.initial(level), 1, 0L);
        Assert.assertEquals(SolveResult.Status.LIMIT_REACHED, result.status());
        Assert.assertFalse(result.isSolved());
    }

    @Test
    public void solverIsOptimalOnKnownSmallLevel() {
        // 玩家在箱子下方，需要推动两次才能归位：最短 2 步
        Level level = parse(
                "#######\n"
                + "#  .  #\n"
                + "#  $  #\n"
                + "#  @  #\n"
                + "#######\n");
        SolveResult result = SokobanSolver.solve(level);
        Assert.assertTrue(result.isSolved());
        Assert.assertEquals(1, result.length());
    }
}
