/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.cli;

import com.sunyxc.games.core.ConsoleIO;
import com.sunyxc.games.core.ProjectInfo;
import com.sunyxc.games.core.RecordStore;
import com.sunyxc.games.core.StatsService;
import com.sunyxc.games.gomoku.GomokuConsole;
import com.sunyxc.games.sokoban.LevelLibrary;
import com.sunyxc.games.sokoban.SokobanConsole;

/**
 * 主菜单：装配各模块并分发用户选择。
 */
public final class MainMenu {

    private static final int MAX_NAME_LENGTH = 16;

    private final ConsoleIO io;
    private final RecordStore store;
    private final LevelLibrary library;
    private final StatsService stats;

    private String playerName = "玩家";

    public MainMenu(ConsoleIO io, RecordStore store, LevelLibrary library) {
        this.io = io;
        this.store = store;
        this.library = library;
        this.stats = new StatsService(store);
    }

    /** 运行主循环，直到用户退出或输入结束。 */
    public void run() {
        printBanner();
        if (store.loadWarning() != null) {
            io.println("[提示] " + store.loadWarning());
        }
        String name = io.readLine("请输入你的名字（回车使用默认「玩家」）: ");
        if (name == null) {
            io.println();
            io.println("再见！");
            return;
        }
        if (!name.isEmpty()) {
            playerName = name.length() > MAX_NAME_LENGTH ? name.substring(0, MAX_NAME_LENGTH) : name;
        }
        io.println("你好，" + playerName + "！已加载 " + library.size() + " 个推箱子关卡。");

        while (true) {
            io.println();
            io.println("=============== 主菜单 ===============");
            io.println(" 1. 推箱子（Sokoban）");
            io.println(" 2. 五子棋（Gomoku · AI 对战）");
            io.println(" 3. 成绩统计");
            io.println(" 4. 游戏说明");
            io.println(" 0. 退出");
            String choice = io.readCommand("请选择: ");
            if (choice == null) {
                io.println();
                io.println("再见！");
                return;
            }
            switch (choice) {
                case "1":
                    new SokobanConsole(io, store, playerName, library).run();
                    break;
                case "2":
                    new GomokuConsole(io, store, playerName).run();
                    break;
                case "3":
                    stats.printReport(io);
                    break;
                case "4":
                    HelpText.print(io);
                    break;
                case "0":
                case "q":
                case "quit":
                case "exit":
                    io.println("感谢游玩，再见！");
                    return;
                default:
                    io.println("无效的选择，请输入 0~4。");
            }
        }
    }

    private void printBanner() {
        io.println("====================================================");
        io.println("                  " + ProjectInfo.PROJECT_NAME);
        io.println("                  " + ProjectInfo.ENGLISH_NAME);
        io.println("        Java 编程期末项目 · 控制台版");
        io.println("   作者：" + ProjectInfo.authorLine() + "   版本 v" + ProjectInfo.VERSION);
        io.println("====================================================");
    }
}
