/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test;

import com.sunyxc.games.core.GameRecord;
import com.sunyxc.games.core.RecordStore;
import com.sunyxc.games.core.StatsService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

/**
 * RecordStore / StatsService 单元测试：JSON 持久化、损坏恢复、统计报表。
 */
public final class RecordStoreTest {

    private static Path temporaryDirectory() throws IOException {
        Path directory = Files.createTempDirectory("sunyxc-records-test");
        directory.toFile().deleteOnExit();
        return directory;
    }

    @Test
    public void persistAndReloadRecords() throws Exception {
        Path directory = temporaryDirectory();
        Path file = directory.resolve("records.json");

        RecordStore store = new RecordStore(file);
        store.add(new GameRecord(GameRecord.GAME_SOKOBAN, "测试玩家", GameRecord.RESULT_WIN,
                "第1关 初识推箱", 2, 1_500L, LocalDateTime.now()));
        store.add(new GameRecord(GameRecord.GAME_GOMOKU, "测试玩家", GameRecord.RESULT_LOSS,
                "人机对战·普通", 42, 30_000L, LocalDateTime.now()));
        Assert.assertNull(store.lastSaveError());
        Assert.assertTrue(Files.exists(file));

        RecordStore reloaded = new RecordStore(file);
        Assert.assertEquals(2, reloaded.records().size());
        GameRecord first = reloaded.records().get(0);
        Assert.assertEquals(GameRecord.GAME_SOKOBAN, first.game());
        Assert.assertEquals("测试玩家", first.player());
        Assert.assertEquals(GameRecord.RESULT_WIN, first.result());
        Assert.assertEquals("第1关 初识推箱", first.detail());
        Assert.assertEquals(2, first.moves());
        Assert.assertEquals(1_500L, first.durationMs());
    }

    @Test
    public void recoversFromCorruptedFile() throws Exception {
        Path directory = temporaryDirectory();
        Path file = directory.resolve("records.json");
        Files.writeString(file, "{ 这不是合法 JSON", StandardCharsets.UTF_8);

        RecordStore store = new RecordStore(file);
        Assert.assertEquals(0, store.records().size());
        Assert.assertNotNull("应给出损坏提示", store.loadWarning());

        int backups = 0;
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(directory, "records.corrupt-*.json")) {
            for (Path ignored : stream) {
                backups++;
            }
        }
        Assert.assertEquals("损坏文件应被备份", 1, backups);
    }

    @Test
    public void statsReportSummarizesGames() throws Exception {
        Path directory = temporaryDirectory();
        RecordStore store = new RecordStore(directory.resolve("records.json"));
        store.add(new GameRecord(GameRecord.GAME_SOKOBAN, "玩家A", GameRecord.RESULT_WIN,
                "第1关", 10, 2_000L, LocalDateTime.now()));
        store.add(new GameRecord(GameRecord.GAME_GOMOKU, "玩家A", GameRecord.RESULT_WIN,
                "人机对战·简单", 30, 5_000L, LocalDateTime.now()));
        store.add(new GameRecord(GameRecord.GAME_GOMOKU, "玩家A", GameRecord.RESULT_LOSS,
                "人机对战·困难", 50, 8_000L, LocalDateTime.now()));

        String report = new StatsService(store).renderReport();
        Assert.assertTrue("应包含总场次", report.contains("总场次：3"));
        Assert.assertTrue("应包含推箱子统计", report.contains("[推箱子]"));
        Assert.assertTrue("应包含五子棋统计", report.contains("[五子棋]"));
        Assert.assertTrue("应包含胜率", report.contains("胜率"));
        Assert.assertTrue("应包含最近记录", report.contains("最近"));
    }

    @Test
    public void emptyStoreReportIsFriendly() throws Exception {
        Path directory = temporaryDirectory();
        RecordStore store = new RecordStore(directory.resolve("records.json"));
        String report = new StatsService(store).renderReport();
        Assert.assertTrue(report.contains("总场次：0"));
        Assert.assertTrue(report.contains("还没有对局记录"));
    }

    @Test
    public void clearRemovesEverything() throws Exception {
        Path directory = temporaryDirectory();
        Path file = directory.resolve("records.json");
        RecordStore store = new RecordStore(file);
        store.add(new GameRecord(GameRecord.GAME_GOMOKU, "玩家", GameRecord.RESULT_DRAW,
                "人机对战", 20, 3_000L, LocalDateTime.now()));
        store.clear();
        Assert.assertEquals(0, store.records().size());
        Assert.assertEquals(0, new RecordStore(file).records().size());
    }
}
