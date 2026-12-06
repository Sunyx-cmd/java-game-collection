/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.sokoban;

import com.sunyxc.games.core.Direction;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 预计算关卡解法的加载与格式化。
 *
 * <p>关卡难度较高时，BFS 在启动阶段实时求解可能花费数秒。因此在开发阶段
 * 由 {@code SolutionGenerator} 用 BFS 离线求出最短解，写入
 * {@code src/main/resources/levels/<关卡id>.sol}；游戏内 {@code hint}
 * 命令优先读取该文件，缺失时才实时求解。</p>
 *
 * <p>文件格式：以 {@code ;} 开头的说明行被忽略，其余行的
 * {@code w/a/s/d} 字符按顺序拼接即为一条完整解法。</p>
 */
public final class SokobanSolutions {

    private SokobanSolutions() {
        // 工具类，禁止实例化
    }

    /**
     * 加载指定关卡的预计算解法。
     *
     * @param levelId 关卡标识
     * @return 方向序列；资源不存在或为空时返回 {@code null}
     */
    public static List<Direction> load(String levelId) {
        String resource = "/levels/" + levelId + ".sol";
        try (InputStream in = SokobanSolutions.class.getResourceAsStream(resource)) {
            if (in == null) {
                return null;
            }
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            List<Direction> moves = parse(text);
            return moves.isEmpty() ? null : moves;
        } catch (IOException e) {
            return null;
        }
    }

    /** 从解法文本解析方向序列（忽略注释与空白）。 */
    public static List<Direction> parse(String text) {
        List<Direction> moves = new ArrayList<>();
        for (String line : text.replace("\r\n", "\n").split("\n")) {
            if (line.trim().startsWith(";")) {
                continue;
            }
            for (int i = 0; i < line.length(); i++) {
                Direction direction = Direction.fromKey(line.charAt(i));
                if (direction != null) {
                    moves.add(direction);
                }
            }
        }
        return moves;
    }

    /** 把方向序列转成 {@code wasd} 字符串。 */
    public static String toLetters(List<Direction> moves) {
        StringBuilder builder = new StringBuilder(moves.size());
        for (Direction move : moves) {
            builder.append(move.key());
        }
        return builder.toString();
    }

    /** 生成保存用的解法文件内容。 */
    public static String toFileContent(Level level, List<Direction> moves) {
        StringBuilder builder = new StringBuilder();
        builder.append("; 关卡：").append(level.id()).append(' ').append(level.name()).append('\n');
        builder.append("; 生成方式：SokobanSolver BFS 最短解（开发期离线生成）\n");
        builder.append("; moves: ").append(moves.size()).append('\n');
        builder.append(toLetters(moves)).append('\n');
        return builder.toString();
    }

    /** 不可变空解法，避免调用方判空。 */
    public static List<Direction> empty() {
        return Collections.emptyList();
    }
}
