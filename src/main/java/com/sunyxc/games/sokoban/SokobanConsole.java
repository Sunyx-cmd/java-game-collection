/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.sokoban;

import com.sunyxc.games.core.ConsoleIO;
import com.sunyxc.games.core.Direction;
import com.sunyxc.games.core.RecordStore;
import com.sunyxc.games.core.TextAlign;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 推箱子关卡选择菜单。
 */
public final class SokobanConsole {

    private final ConsoleIO io;
    private final RecordStore store;
    private final String playerName;
    private final LevelLibrary library;
    private final Map<String, List<Direction>> solutionCache = new HashMap<>();

    public SokobanConsole(ConsoleIO io, RecordStore store, String playerName, LevelLibrary library) {
        this.io = io;
        this.store = store;
        this.playerName = playerName;
        this.library = library;
    }

    /** 进入关卡列表；返回主菜单时结束。 */
    public void run() {
        while (true) {
            printLevels();
            String input = io.readCommand("请选择关卡编号（0 返回主菜单）: ");
            if (input == null) {
                return;
            }
            if (input.isEmpty()) {
                continue;
            }
            if (input.equals("0") || input.equals("q") || input.equals("quit")) {
                return;
            }
            int number;
            try {
                number = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                io.println("请输入数字编号。");
                continue;
            }
            if (number < 1 || number > library.size()) {
                io.println("编号超出范围（1~" + library.size() + "）。");
                continue;
            }
            Level level = library.get(number - 1);
            List<Direction> solution = solutionCache.computeIfAbsent(level.id(), SokobanSolutions::load);
            new SokobanGame(io, store, playerName).play(level, number, solution);
        }
    }

    private void printLevels() {
        io.println();
        io.println("=============== 推箱子 · 关卡列表 ===============");
        io.println(" " + TextAlign.padRight("序号", 4) + " " + TextAlign.padRight("关卡名", 18)
                + " " + TextAlign.padRight("难度", 8) + " " + TextAlign.padRight("箱子", 4)
                + " " + TextAlign.padRight("最短解", 8));
        for (int i = 0; i < library.size(); i++) {
            Level level = library.get(i);
            List<Direction> solution = solutionCache.computeIfAbsent(level.id(), SokobanSolutions::load);
            String best = solution == null ? "—" : solution.size() + " 步";
            io.println(" " + TextAlign.padRight(String.valueOf(i + 1), 4)
                    + " " + TextAlign.padRight(level.name(), 18)
                    + " " + TextAlign.padRight(level.difficulty(), 8)
                    + " " + TextAlign.padRight(String.valueOf(level.boxCount()), 4)
                    + " " + TextAlign.padRight(best, 8));
        }
        io.println("提示：最短解由 BFS 离线求出；游戏内可用 hint 查看下一步。");
    }
}
