/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test;

import com.sunyxc.games.core.Direction;
import com.sunyxc.games.sokoban.Level;
import com.sunyxc.games.sokoban.LevelFormatException;
import com.sunyxc.games.sokoban.LevelParser;
import com.sunyxc.games.sokoban.MoveResult;
import com.sunyxc.games.sokoban.SokobanState;

/**
 * SokobanState 单元测试：移动、推箱、阻挡、步数统计、角落死锁、状态编码。
 */
public final class SokobanStateTest {

    private static Level parse(String body) {
        try {
            return LevelParser.parse("test", body);
        } catch (LevelFormatException e) {
            throw new IllegalStateException("测试关卡非法: " + e.getMessage(), e);
        }
    }

    private static final Level ONE_BOX = parse(
            "#######\n"
            + "#  .  #\n"
            + "#  $  #\n"
            + "#  @  #\n"
            + "#######\n");

    @Test
    public void initialState() {
        SokobanState state = SokobanState.initial(ONE_BOX);
        Assert.assertEquals(0, state.moves());
        Assert.assertEquals(0, state.pushes());
        Assert.assertEquals(1, state.boxCount());
        Assert.assertEquals(3 * 7 + 3, state.playerPos());
        Assert.assertFalse(state.isSolved());
        Assert.assertFalse(state.hasCornerDeadlock());
    }

    @Test
    public void pushBoxOntoGoalSolvesLevel() {
        SokobanState state = SokobanState.initial(ONE_BOX);
        MoveResult result = state.move(Direction.UP);
        Assert.assertTrue("应能推动箱子", result.isMoved());
        Assert.assertTrue("这一步应推动箱子", result.isPushed());
        Assert.assertEquals(1, result.state().moves());
        Assert.assertEquals(1, result.state().pushes());
        Assert.assertTrue("箱子应归位", result.state().isSolved());
    }

    @Test
    public void walkWithoutPushing() {
        SokobanState state = SokobanState.initial(ONE_BOX);
        MoveResult result = state.move(Direction.LEFT);
        Assert.assertTrue(result.isMoved());
        Assert.assertFalse(result.isPushed());
        Assert.assertEquals(1, result.state().moves());
        Assert.assertEquals(0, result.state().pushes());
    }

    @Test
    public void blockedByWallKeepsState() {
        SokobanState state = SokobanState.initial(ONE_BOX);
        MoveResult result = state.move(Direction.DOWN); // 玩家下方就是墙
        Assert.assertFalse(result.isMoved());
        Assert.assertTrue(result.isBlocked());
        Assert.assertEquals(0, result.state().moves());
        Assert.assertEquals(state.playerPos(), result.state().playerPos());
    }

    @Test
    public void blockedWhenBoxCannotMove() {
        Level level = parse(
                "#######\n"
                + "#     #\n"
                + "#  $# #\n"
                + "# @ . #\n"
                + "#######\n");
        SokobanState state = SokobanState.initial(level);
        // 玩家先走到箱子左侧
        MoveResult up = state.move(Direction.UP);
        Assert.assertTrue(up.isMoved());
        MoveResult pushRight = up.state().move(Direction.RIGHT);
        Assert.assertFalse("箱子右边是墙，推不动", pushRight.isMoved());
        Assert.assertEquals(1, pushRight.state().moves());
    }

    @Test
    public void detectsCornerDeadlockAfterPush() {
        Level level = parse(
                "#######\n"
                + "#     #\n"
                + "# $   #\n"
                + "#   @ #\n"
                + "#    .#\n"
                + "#######\n");
        SokobanState state = SokobanState.initial(level);
        state = state.move(Direction.LEFT).state();
        state = state.move(Direction.LEFT).state();
        MoveResult pushUp = state.move(Direction.UP);
        Assert.assertTrue(pushUp.isPushed());
        state = pushUp.state();
        state = state.move(Direction.RIGHT).state();
        state = state.move(Direction.UP).state();
        MoveResult pushLeft = state.move(Direction.LEFT);
        Assert.assertTrue(pushLeft.isPushed());
        state = pushLeft.state();
        // 箱子被推到 (1,1)：上方与左侧都是墙，且不是目标点 → 死锁
        Assert.assertTrue("箱子应处于角落死锁", state.hasCornerDeadlock());
        Assert.assertTrue(state.isCornerBox(1 * 7 + 1));
        Assert.assertFalse(state.isSolved());
        Assert.assertEquals(6, state.moves());
        Assert.assertEquals(2, state.pushes());
    }

    @Test
    public void keyIdentifiesEquivalentStates() {
        SokobanState first = SokobanState.initial(ONE_BOX);
        SokobanState left = first.move(Direction.LEFT).state();
        SokobanState leftThenRight = left.move(Direction.RIGHT).state();
        Assert.assertEquals("回到原位后状态编码应相同", first.key(), leftThenRight.key());
        Assert.assertEquals(leftThenRight.playerPos(), first.playerPos());
        Assert.assertEquals(2, leftThenRight.moves());
        Assert.assertFalse(first.key().equals(left.key()));
    }

    @Test
    public void boxOnGoalCountsAsSolved() {
        SokobanState state = SokobanState.initial(parse(
                "#####\n"
                + "#   #\n"
                + "# * #\n"
                + "# @ #\n"
                + "#####\n"));
        Assert.assertTrue(state.isSolved());
        Assert.assertTrue(state.isBoxOnGoal(2 * 5 + 2));
    }
}
