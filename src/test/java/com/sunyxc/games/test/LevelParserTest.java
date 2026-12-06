/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test;

import com.sunyxc.games.sokoban.Level;
import com.sunyxc.games.sokoban.LevelFormatException;
import com.sunyxc.games.sokoban.LevelLibrary;
import com.sunyxc.games.sokoban.LevelParser;
import com.sunyxc.games.sokoban.Tile;

/**
 * LevelParser 与 LevelLibrary 单元测试：合法解析、内置关卡、非法输入。
 */
public final class LevelParserTest {

    private static final String SIMPLE =
            "#######\n"
            + "#  .  #\n"
            + "#  $  #\n"
            + "#  @  #\n"
            + "#######\n";

    @Test
    public void parsesSimpleLevel() throws Exception {
        Level level = LevelParser.parse("simple", "; name: 测试关\n; difficulty: ★★\n" + SIMPLE);
        Assert.assertEquals("测试关", level.name());
        Assert.assertEquals("★★", level.difficulty());
        Assert.assertEquals(7, level.width());
        Assert.assertEquals(5, level.height());
        Assert.assertEquals(1, level.boxCount());
        Assert.assertEquals(1, level.goalCount());
        Assert.assertEquals(3 * 7 + 3, level.initialPlayerPos());
        Assert.assertEquals(Tile.WALL, level.tileAt(0, 0));
        Assert.assertEquals(Tile.GOAL, level.tileAt(1, 3));
        Assert.assertEquals(Tile.FLOOR, level.tileAt(3, 3));
        Assert.assertTrue(level.initialBoxes().contains(2 * 7 + 3));
    }

    @Test
    public void appliesMetaDefaults() throws Exception {
        Level level = LevelParser.parse("no-meta", SIMPLE);
        Assert.assertEquals("no-meta", level.name());
        Assert.assertEquals("Sunyx-cmd", level.author());
        Assert.assertEquals("★", level.difficulty());
    }

    @Test
    public void padsRowsShorterThanMapWidth() throws Exception {
        Level level = LevelParser.parse("pad",
                "#####\n"
                + "#@ #\n"
                + "# $#\n"
                + "# .#\n"
                + "#####");
        Assert.assertEquals(5, level.width());
        Assert.assertEquals(5, level.height());
        Assert.assertEquals(Tile.FLOOR, level.tileAt(1, 4));
        Assert.assertEquals(Tile.WALL, level.tileAt(2, 3));
    }

    @Test
    public void parsesBoxOnGoalAndPlayerOnGoal() throws Exception {
        Level level = LevelParser.parse("special",
                "######\n"
                + "#+*$ #\n"
                + "#    #\n"
                + "######");
        Assert.assertEquals(2, level.boxCount());
        Assert.assertEquals(2, level.goalCount());
        Assert.assertEquals(1 * 6 + 1, level.initialPlayerPos());
        Assert.assertTrue(level.isGoal(1 * 6 + 2));
        Assert.assertTrue(level.isGoal(1 * 6 + 1));
    }

    @Test
    public void bundledLibraryLoadsAllLevels() {
        LevelLibrary library = LevelLibrary.loadDefault();
        Assert.assertEquals(8, library.size());
        for (Level level : library.levels()) {
            Assert.assertTrue("关卡宽度应为正: " + level.id(), level.width() > 0);
            Assert.assertTrue("关卡高度应为正: " + level.id(), level.height() > 0);
            Assert.assertTrue("至少一个箱子: " + level.id(), level.boxCount() > 0);
            Assert.assertEquals("箱子数应等于目标数: " + level.id(),
                    level.boxCount(), level.goalCount());
            Assert.assertNotNull(level.name());
        }
    }

    @Test
    public void rejectsMultiplePlayers() {
        Assert.assertThrows(LevelFormatException.class, () -> LevelParser.parse("bad",
                "#######\n#@ @  #\n#  $  #\n#  .  #\n#######"));
    }

    @Test
    public void rejectsMismatchedBoxesAndGoals() {
        Assert.assertThrows(LevelFormatException.class, () -> LevelParser.parse("bad",
                "#######\n#  @  #\n#  $$ #\n#  .  #\n#######"));
    }

    @Test
    public void rejectsIllegalCharacters() {
        Assert.assertThrows(LevelFormatException.class, () -> LevelParser.parse("bad",
                "#######\n#  @  #\n#  $x #\n#  .  #\n#######"));
    }

    @Test
    public void rejectsMissingBoxOrPlayer() {
        Assert.assertThrows(LevelFormatException.class, () -> LevelParser.parse("no-box",
                "#######\n#  @  #\n#  .  #\n#######"));
        Assert.assertThrows(LevelFormatException.class, () -> LevelParser.parse("no-player",
                "#######\n#  $  #\n#  .  #\n#######"));
        Assert.assertThrows(LevelFormatException.class, () -> LevelParser.parse("empty", ""));
    }
}
