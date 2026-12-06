/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.core;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 成绩统计服务：把 {@link RecordStore} 中的原始记录汇总成可读报表。
 *
 * <p>统计维度：总场次、各游戏场次与胜率、推箱子通关数与最少步数、
 * 五子棋平均步数、最近若干局记录。报表本身是纯文本，便于测试断言。</p>
 */
public class StatsService {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("MM-dd HH:mm:ss");
    private static final int RECENT_LIMIT = 5;

    private final RecordStore store;

    public StatsService(RecordStore store) {
        this.store = store;
    }

    /** 生成完整报表文本。 */
    public String renderReport() {
        List<GameRecord> records = store.records();
        StringBuilder out = new StringBuilder();
        out.append("================ 成绩统计 ================").append(System.lineSeparator());
        out.append("记录文件：").append(displayPath(store.file())).append(System.lineSeparator());
        out.append("总场次：").append(records.size()).append(System.lineSeparator());

        if (records.isEmpty()) {
            out.append(System.lineSeparator());
            out.append("还没有对局记录，去玩一局吧！").append(System.lineSeparator());
            return out.toString();
        }

        int sokobanTotal = 0;
        int sokobanWin = 0;
        int sokobanBestMoves = Integer.MAX_VALUE;
        String sokobanBestDetail = "";
        int gomokuTotal = 0;
        int gomokuWin = 0;
        int gomokuLoss = 0;
        int gomokuDraw = 0;
        long gomokuMovesSum = 0;
        long durationSum = 0;

        for (GameRecord record : records) {
            durationSum += record.durationMs();
            if (GameRecord.GAME_SOKOBAN.equals(record.game())) {
                sokobanTotal++;
                if (record.isSuccess()) {
                    sokobanWin++;
                    if (record.moves() < sokobanBestMoves) {
                        sokobanBestMoves = record.moves();
                        sokobanBestDetail = record.detail();
                    }
                }
            } else if (GameRecord.GAME_GOMOKU.equals(record.game())) {
                gomokuTotal++;
                gomokuMovesSum += record.moves();
                if (GameRecord.RESULT_WIN.equals(record.result())) {
                    gomokuWin++;
                } else if (GameRecord.RESULT_LOSS.equals(record.result())) {
                    gomokuLoss++;
                } else if (GameRecord.RESULT_DRAW.equals(record.result())) {
                    gomokuDraw++;
                }
            }
        }

        out.append(System.lineSeparator());
        out.append("[推箱子]").append(System.lineSeparator());
        out.append("  总场次：").append(sokobanTotal)
                .append("，通关：").append(sokobanWin).append(System.lineSeparator());
        if (sokobanWin > 0) {
            out.append("  最少步数通关：").append(sokobanBestMoves)
                    .append(" 步（").append(sokobanBestDetail).append("）")
                    .append(System.lineSeparator());
        }

        out.append("[五子棋]").append(System.lineSeparator());
        out.append("  总场次：").append(gomokuTotal)
                .append("，胜：").append(gomokuWin)
                .append("，负：").append(gomokuLoss)
                .append("，平：").append(gomokuDraw).append(System.lineSeparator());
        if (gomokuTotal > 0) {
            out.append(String.format(Locale.ROOT, "  胜率：%.1f%%，平均步数：%.1f 步%n",
                    gomokuWin * 100.0 / gomokuTotal, gomokuMovesSum * 1.0 / gomokuTotal));
        }

        if (!records.isEmpty()) {
            out.append("平均单局用时：")
                    .append(DurationText.format(durationSum / records.size()))
                    .append(System.lineSeparator());
        }

        out.append(System.lineSeparator());
        out.append("最近 ").append(Math.min(RECENT_LIMIT, records.size())).append(" 局：").append(System.lineSeparator());
        List<GameRecord> recent = new ArrayList<>(records);
        int from = Math.max(0, recent.size() - RECENT_LIMIT);
        for (int i = recent.size() - 1; i >= from; i--) {
            GameRecord record = recent.get(i);
            out.append("  ").append(record.timestamp().format(TIME_FORMAT))
                    .append("  ").append(TextAlign.padRight(gameLabel(record.game()), 8))
                    .append("  ").append(TextAlign.padRight(resultLabel(record.result()), 6))
                    .append("  ").append(TextAlign.padRight(record.detail(), 24))
                    .append("（").append(record.moves()).append(" 步）")
                    .append(System.lineSeparator());
        }
        return out.toString();
    }

    /** 直接把报表打印到控制台。 */
    public void printReport(ConsoleIO io) {
        io.print(renderReport());
    }

    private String gameLabel(String game) {
        if (GameRecord.GAME_SOKOBAN.equals(game)) {
            return "推箱子";
        }
        if (GameRecord.GAME_GOMOKU.equals(game)) {
            return "五子棋";
        }
        return game;
    }

    private String resultLabel(String result) {
        switch (result) {
            case GameRecord.RESULT_WIN:
                return "胜利";
            case GameRecord.RESULT_LOSS:
                return "失败";
            case GameRecord.RESULT_DRAW:
                return "平局";
            default:
                return result;
        }
    }

    /** 记录文件位于工作目录下时显示相对路径，便于在 README 截图中阅读。 */
    private String displayPath(Path file) {
        try {
            Path current = Paths.get("").toAbsolutePath().normalize();
            Path relative = current.relativize(file.toAbsolutePath().normalize());
            if (!relative.startsWith("..")) {
                return relative.toString();
            }
        } catch (RuntimeException ignored) {
            // 跨盘符等无法相对化时回退到绝对路径
        }
        return file.toString();
    }
}
