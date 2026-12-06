/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test;

import com.sunyxc.games.core.Direction;

/**
 * Direction 单元测试：位移、反向、按键与命令解析。
 */
public final class DirectionTest {

    @Test
    public void deltas() {
        Assert.assertEquals(0, Direction.UP.dx());
        Assert.assertEquals(-1, Direction.UP.dy());
        Assert.assertEquals(0, Direction.DOWN.dx());
        Assert.assertEquals(1, Direction.DOWN.dy());
        Assert.assertEquals(-1, Direction.LEFT.dx());
        Assert.assertEquals(0, Direction.LEFT.dy());
        Assert.assertEquals(1, Direction.RIGHT.dx());
        Assert.assertEquals(0, Direction.RIGHT.dy());
    }

    @Test
    public void opposites() {
        Assert.assertEquals(Direction.DOWN, Direction.UP.opposite());
        Assert.assertEquals(Direction.UP, Direction.DOWN.opposite());
        Assert.assertEquals(Direction.RIGHT, Direction.LEFT.opposite());
        Assert.assertEquals(Direction.LEFT, Direction.RIGHT.opposite());
    }

    @Test
    public void parseKeys() {
        Assert.assertEquals(Direction.UP, Direction.fromKey('w'));
        Assert.assertEquals(Direction.DOWN, Direction.fromKey('s'));
        Assert.assertEquals(Direction.LEFT, Direction.fromKey('a'));
        Assert.assertEquals(Direction.RIGHT, Direction.fromKey('d'));
        Assert.assertEquals(Direction.RIGHT, Direction.fromKey('D'));
        Assert.assertEquals(Direction.UP, Direction.fromKey('↑'));
        Assert.assertNull(Direction.fromKey('x'));
    }

    @Test
    public void parseWords() {
        Assert.assertEquals(Direction.UP, Direction.fromWord("up"));
        Assert.assertEquals(Direction.DOWN, Direction.fromWord("DOWN"));
        Assert.assertEquals(Direction.LEFT, Direction.fromWord("左"));
        Assert.assertEquals(Direction.RIGHT, Direction.fromWord("right"));
        Assert.assertNull(Direction.fromWord("jump"));
        Assert.assertNull(Direction.fromWord(null));
    }

    @Test
    public void everyDirectionHasUniqueKey() {
        String keys = "";
        for (Direction direction : Direction.values()) {
            Assert.assertFalse("方向键不能重复: " + direction.key(), keys.contains(String.valueOf(direction.key())));
            keys += direction.key();
            Assert.assertNotNull(direction.label());
            Assert.assertNotNull(direction.arrow());
        }
        Assert.assertEquals(4, Direction.values().length);
    }
}
