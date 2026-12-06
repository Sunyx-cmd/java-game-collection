/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.core;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 一局游戏的不可变记录，用于成绩统计与持久化。
 *
 * <p>字段刻意保持简单（纯字符串 + 数字 + 时间），这样 JSON 结构稳定，
 * 也便于在 README 中直接展示示例。</p>
 */
public final class GameRecord {

    /** 游戏类型标识：推箱子。 */
    public static final String GAME_SOKOBAN = "SOKOBAN";
    /** 游戏类型标识：五子棋。 */
    public static final String GAME_GOMOKU = "GOMOKU";

    /** 结果标识：胜利/通关。 */
    public static final String RESULT_WIN = "WIN";
    /** 结果标识：失败。 */
    public static final String RESULT_LOSS = "LOSS";
    /** 结果标识：平局。 */
    public static final String RESULT_DRAW = "DRAW";

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final String game;
    private final String player;
    private final String result;
    private final String detail;
    private final int moves;
    private final long durationMs;
    private final LocalDateTime timestamp;

    public GameRecord(String game, String player, String result, String detail,
                      int moves, long durationMs, LocalDateTime timestamp) {
        this.game = game;
        this.player = player;
        this.result = result;
        this.detail = detail;
        this.moves = moves;
        this.durationMs = durationMs;
        this.timestamp = timestamp;
    }

    /** 以当前时间创建记录。 */
    public static GameRecord now(String game, String player, String result, String detail,
                                 int moves, long durationMs) {
        return new GameRecord(game, player, result, detail, moves, durationMs, LocalDateTime.now());
    }

    public String game() {
        return game;
    }

    public String player() {
        return player;
    }

    public String result() {
        return result;
    }

    public String detail() {
        return detail;
    }

    public int moves() {
        return moves;
    }

    public long durationMs() {
        return durationMs;
    }

    public LocalDateTime timestamp() {
        return timestamp;
    }

    /** 是否为"成功"类结果（胜利或通关）。 */
    public boolean isSuccess() {
        return RESULT_WIN.equals(result);
    }

    /** 转为便于 JSON 序列化的有序 Map。 */
    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("game", game);
        map.put("player", player);
        map.put("result", result);
        map.put("detail", detail);
        map.put("moves", moves);
        map.put("durationMs", durationMs);
        map.put("timestamp", timestamp.format(TIMESTAMP_FORMAT));
        return map;
    }

    /** 从 JSON 反序列化得到的 Map 还原记录。 */
    public static GameRecord fromMap(Map<String, Object> map) {
        String game = Json.getString(map, "game");
        String player = Json.getString(map, "player");
        String result = Json.getString(map, "result");
        String detail = Json.getString(map, "detail");
        int moves = Json.getInt(map, "moves", 0);
        long durationMs = Json.getLong(map, "durationMs");
        LocalDateTime timestamp = LocalDateTime.parse(Json.getString(map, "timestamp"), TIMESTAMP_FORMAT);
        return new GameRecord(game, player, result, detail, moves, durationMs, timestamp);
    }

    @Override
    public String toString() {
        return timestamp.format(TIMESTAMP_FORMAT) + " " + game + " " + result
                + " " + detail + " 步数=" + moves + " 用时=" + durationMs + "ms";
    }
}
