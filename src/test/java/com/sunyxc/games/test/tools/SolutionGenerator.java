/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.test.tools;

import com.sunyxc.games.sokoban.Level;
import com.sunyxc.games.sokoban.LevelLibrary;
import com.sunyxc.games.sokoban.SokobanSolutions;
import com.sunyxc.games.sokoban.SokobanSolver;
import com.sunyxc.games.sokoban.SolveResult;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

/**
 * 离线解法生成器：用 BFS 求出每个关卡的最短解并写入
 * {@code src/main/resources/levels/<id>.sol}。
 *
 * <p>只在开发期运行；游戏运行时 {@code hint} 优先读取这些预计算文件，
 * 避免每次提示都重新搜索。<b>关卡文件修改后必须重新运行本工具。</b></p>
 *
 * <p>运行方式（仓库根目录）：</p>
 * <pre>
 * java -cp "out/main;out/test" com.sunyxc.games.test.tools.SolutionGenerator
 * </pre>
 */
public final class SolutionGenerator {

    private SolutionGenerator() {
        // 工具类，禁止实例化
    }

    public static void main(String[] args) throws IOException {
        Path levelsDirectory = Paths.get(args.length > 0 ? args[0] : "src/main/resources/levels");
        int stateLimit = args.length > 1 ? Integer.parseInt(args[1]) : SokobanSolver.DEFAULT_STATE_LIMIT;
        LevelLibrary library = LevelLibrary.loadFromDirectory(levelsDirectory);
        int failures = 0;
        long totalMs = 0L;

        for (Level level : library.levels()) {
            SolveResult result = SokobanSolver.solve(
                    com.sunyxc.games.sokoban.SokobanState.initial(level), stateLimit, 0L);
            totalMs += result.elapsedMs();
            if (!result.isSolved()) {
                System.err.printf(Locale.ROOT, "关卡 %s 求解失败：%s%n", level.id(), result);
                failures++;
                continue;
            }
            Path target = levelsDirectory.resolve(level.id() + ".sol");
            Files.writeString(target, SokobanSolutions.toFileContent(level, result.moves()),
                    StandardCharsets.UTF_8);
            System.out.printf(Locale.ROOT, "%-18s 最短 %3d 步，访问 %6d 状态，%4d ms%n",
                    level.id(), result.length(), result.visitedStates(), result.elapsedMs());
        }
        System.out.printf(Locale.ROOT, "共 %d 关，失败 %d 关，总耗时 %d ms%n",
                library.size(), failures, totalMs);
        if (failures > 0) {
            System.exit(1);
        }
    }
}
