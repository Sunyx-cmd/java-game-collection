/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test;

import com.sunyxc.games.gomoku.Board;
import com.sunyxc.games.gomoku.CoordinateParser;
import com.sunyxc.games.gomoku.Move;
import com.sunyxc.games.gomoku.Stone;

/**
 * CoordinateParser 单元测试：字母坐标必须落在正确列，数字坐标、非法输入与边界。
 *
 * <p>这组测试来自一个真实 bug：早期实现里字母列号已经是 0 起，却又统一做了一次
 * {@code col -= 1}，导致输入 {@code H8} 落到了 {@code G8}（差一列）。</p>
 */
public final class CoordinateParserTest {

    private static final int SIZE = Board.SIZE;

    @Test
    public void parsesLetterCoordinates() {
        assertCoordinate("H8", 7, 7);
        assertCoordinate("h8", 7, 7);
        assertCoordinate("E8", 7, 4);
        assertCoordinate("A1", 0, 0);
        assertCoordinate("O15", 14, 14);
        assertCoordinate("B7", 6, 1);
    }

    @Test
    public void parsesNumericCoordinates() {
        assertCoordinate("8 8", 7, 7);
        assertCoordinate("1 15", 0, 14);
        assertCoordinate("15,1", 14, 0);
        assertCoordinate("8，8", 7, 7);
        assertCoordinate("  3   4  ", 2, 3);
    }

    @Test
    public void rejectsInvalidInput() {
        Assert.assertNull(CoordinateParser.parse(null, SIZE));
        Assert.assertNull(CoordinateParser.parse("", SIZE));
        Assert.assertNull(CoordinateParser.parse("0 0", SIZE));
        Assert.assertNull(CoordinateParser.parse("16 16", SIZE));
        Assert.assertNull(CoordinateParser.parse("Z8", SIZE));
        Assert.assertNull(CoordinateParser.parse("H", SIZE));
        Assert.assertNull(CoordinateParser.parse("H0", SIZE));
        Assert.assertNull(CoordinateParser.parse("H16", SIZE));
        Assert.assertNull(CoordinateParser.parse("abc", SIZE));
        Assert.assertNull(CoordinateParser.parse("8 8 8", SIZE));
    }

    @Test
    public void roundTripsWithMoveLabel() {
        int[] coordinate = CoordinateParser.parse("H8", SIZE);
        Move move = new Move(coordinate[0], coordinate[1], Stone.BLACK);
        Assert.assertEquals("H8", move.label());
    }

    private void assertCoordinate(String input, int expectedRow, int expectedCol) {
        int[] coordinate = CoordinateParser.parse(input, SIZE);
        Assert.assertNotNull("坐标应能解析: " + input, coordinate);
        Assert.assertEquals("行: " + input, expectedRow, coordinate[0]);
        Assert.assertEquals("列: " + input, expectedCol, coordinate[1]);
    }
}
