/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.sokoban;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 关卡库：从 classpath（打包后）或磁盘目录（开发/测试时）加载关卡列表。
 *
 * <p>{@code levels/index.txt} 按顺序列出关卡文件名，保证菜单顺序稳定、
 * 与文件系统枚举顺序无关。关卡与预计算解法一起放在 {@code src/main/resources/levels}。</p>
 */
public final class LevelLibrary {

    private static final String INDEX_RESOURCE = "/levels/index.txt";

    private final List<Level> levels;

    private LevelLibrary(List<Level> levels) {
        this.levels = Collections.unmodifiableList(new ArrayList<>(levels));
    }

    /** 读取 classpath 中的内置关卡（游戏运行时的默认入口）。 */
    public static LevelLibrary loadDefault() {
        try (InputStream in = LevelLibrary.class.getResourceAsStream(INDEX_RESOURCE)) {
            if (in == null) {
                throw new IllegalStateException("找不到关卡索引 " + INDEX_RESOURCE
                        + "，请确认 resources/levels 已被加入 classpath");
            }
            return new LevelLibrary(loadFromIndex(new BufferedReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8)), null));
        } catch (IOException e) {
            throw new IllegalStateException("读取内置关卡失败：" + e.getMessage(), e);
        }
    }

    /** 从磁盘目录加载关卡（单元测试与关卡编辑器使用）。 */
    public static LevelLibrary loadFromDirectory(Path directory) throws IOException {
        Path index = directory.resolve("index.txt");
        return new LevelLibrary(loadFromIndex(Files.newBufferedReader(index, StandardCharsets.UTF_8), directory));
    }

    private static List<Level> loadFromIndex(BufferedReader reader, Path directory) throws IOException {
        List<Level> result = new ArrayList<>();
        try (BufferedReader in = reader) {
            String fileName;
            while ((fileName = in.readLine()) != null) {
                String trimmed = fileName.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                String id = trimmed.replaceFirst("\\.sok$", "");
                String text = directory == null
                        ? readResource("/levels/" + trimmed)
                        : Files.readString(directory.resolve(trimmed), StandardCharsets.UTF_8);
                try {
                    result.add(LevelParser.parse(id, text));
                } catch (LevelFormatException e) {
                    throw new IOException("关卡文件 " + trimmed + " 格式非法：" + e.getMessage(), e);
                }
            }
        }
        if (result.isEmpty()) {
            throw new IOException("关卡索引为空，至少需要一个关卡");
        }
        return result;
    }

    private static String readResource(String path) throws IOException {
        try (InputStream in = LevelLibrary.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IOException("找不到资源 " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public int size() {
        return levels.size();
    }

    /** 按下标取关卡（0 起）。 */
    public Level get(int index) {
        return levels.get(index);
    }

    /** 全部关卡（只读）。 */
    public List<Level> levels() {
        return levels;
    }
}
