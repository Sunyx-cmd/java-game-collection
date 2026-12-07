/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.cli;

import com.sunyxc.games.core.Ansi;
import com.sunyxc.games.core.ConsoleIO;
import com.sunyxc.games.core.ProjectInfo;
import com.sunyxc.games.core.RecordStore;
import com.sunyxc.games.sokoban.LevelLibrary;

import java.nio.file.Paths;

/**
 * 程序入口。
 *
 * <p>职责：解析命令行参数 → 装配公共组件 → 进入主菜单。
 * 所有业务逻辑都在各自模块中，{@code main} 保持"薄"是可维护性的关键。</p>
 */
public final class Main {

    private Main() {
        // 工具类，禁止实例化
    }

    public static void main(String[] args) {
        boolean noColor = false;
        String dataDirectory = null;

        for (String arg : args) {
            if ("--no-color".equals(arg)) {
                noColor = true;
            } else if ("--help".equals(arg) || "-h".equals(arg)) {
                printUsage();
                return;
            } else if ("--version".equals(arg) || "-V".equals(arg)) {
                System.out.println(ProjectInfo.versionLine());
                System.out.println("作者：" + ProjectInfo.authorLine());
                return;
            } else if (arg.startsWith("--data-dir=")) {
                dataDirectory = arg.substring("--data-dir=".length());
                if (dataDirectory.isEmpty()) {
                    System.err.println("--data-dir 不能为空");
                    System.exit(2);
                }
            } else {
                System.err.println("未知参数：" + arg);
                printUsage();
                System.exit(2);
            }
        }

        if (noColor) {
            Ansi.setEnabled(false);
        }
        if (dataDirectory != null) {
            System.setProperty("sunyxc.data.dir", Paths.get(dataDirectory).toString());
        }

        try (ConsoleIO io = ConsoleIO.stdio()) {
            RecordStore store = RecordStore.defaultStore();
            LevelLibrary library = LevelLibrary.loadDefault();
            new MainMenu(io, store, library).run();
        } catch (RuntimeException e) {
            System.err.println("程序运行失败：" + e.getMessage());
            System.exit(1);
        }
    }

    private static void printUsage() {
        System.out.println(ProjectInfo.PROJECT_NAME + " —— " + ProjectInfo.ENGLISH_NAME);
        System.out.println("作者：" + ProjectInfo.authorLine() + "    版本：" + ProjectInfo.VERSION);
        System.out.println();
        System.out.println("用法：java -jar java-game-collection.jar [选项]");
        System.out.println("选项：");
        System.out.println("  --no-color        关闭 ANSI 颜色（重定向输出时自动关闭）");
        System.out.println("  --data-dir=<目录>  指定成绩记录目录（默认 ./data）");
        System.out.println("  -h, --help        显示本帮助并退出");
        System.out.println("  --version, -V     显示版本号并退出");
        System.out.println();
        System.out.println("也可以不打包，直接运行：");
        System.out.println("  java -cp out/main com.sunyxc.games.cli.Main");
    }
}
