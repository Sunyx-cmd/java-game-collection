/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.gomoku;

import com.sunyxc.games.core.ConsoleIO;
import com.sunyxc.games.core.RecordStore;

/**
 * 五子棋菜单：选择人机难度或观看 AI 对局。
 */
public final class GomokuConsole {

    private final ConsoleIO io;
    private final RecordStore store;
    private final String playerName;

    public GomokuConsole(ConsoleIO io, RecordStore store, String playerName) {
        this.io = io;
        this.store = store;
        this.playerName = playerName;
    }

    /** 进入五子棋菜单；返回时结束。 */
    public void run() {
        GomokuGame game = new GomokuGame(io, store, playerName);
        while (true) {
            io.println();
            io.println("=============== 五子棋 ===============");
            io.println(" 1. 人机对战 · 简单");
            io.println(" 2. 人机对战 · 普通");
            io.println(" 3. 人机对战 · 困难");
            io.println(" 4. 观看 AI 对局（普通 vs 简单）");
            io.println(" 0. 返回主菜单");
            String choice = io.readCommand("请选择: ");
            if (choice == null) {
                return;
            }
            switch (choice) {
                case "1":
                    game.playHumanVsAi(AiLevel.EASY);
                    break;
                case "2":
                    game.playHumanVsAi(AiLevel.NORMAL);
                    break;
                case "3":
                    game.playHumanVsAi(AiLevel.HARD);
                    break;
                case "4":
                    game.playAiVsAi(AiLevel.NORMAL, AiLevel.EASY);
                    break;
                case "0":
                case "q":
                case "quit":
                case "exit":
                    return;
                default:
                    io.println("无效的选择，请输入 0~4。");
            }
        }
    }
}
