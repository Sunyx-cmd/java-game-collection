/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.sokoban;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 推箱子关卡文本解析器。
 *
 * <p>关卡文件格式（字符含义与业界通用的 Sokoban 文本格式兼容）：</p>
 * <pre>
 * ; name: 初识推箱
 * ; author: 순위에신
 * ; difficulty: ★
 * #######
 * #     #
 * #  $  #
 * #  .  #
 * #  @  #
 * #######
 * </pre>
 * <ul>
 *   <li>{@code #} 墙，{@code 空格} 地板，{@code .} 目标点</li>
 *   <li>{@code $} 箱子，{@code *} 箱子已在目标点</li>
 *   <li>{@code @} 玩家，{@code +} 玩家站在目标点</li>
 *   <li>以 {@code ;} 开头的行为元数据注释</li>
 * </ul>
 *
 * <p>解析器会校验：只有一个玩家、箱子数与目标点数一致且大于 0、字符合法。
 * 这些校验把"格式错误"与"玩法错误"尽早分开，避免后期出现难以定位的异常。</p>
 */
public final class LevelParser {

    private static final String META_PREFIX = ";";

    private LevelParser() {
        // 工具类，禁止实例化
    }

    /**
     * 解析一个关卡。
     *
     * @param id   关卡标识（通常为文件名去扩展名）
     * @param text 关卡文本
     * @return 不可变关卡对象
     * @throws LevelFormatException 文本格式非法时抛出
     */
    public static Level parse(String id, String text) throws LevelFormatException {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(text, "text");

        Map<String, String> meta = new LinkedHashMap<>();
        List<String> rows = extractRows(text, meta);
        if (rows.isEmpty()) {
            throw new LevelFormatException("关卡「" + id + "」没有任何地图内容");
        }

        int width = 0;
        for (String row : rows) {
            width = Math.max(width, row.length());
        }
        if (width == 0) {
            throw new LevelFormatException("关卡「" + id + "」地图宽度为 0");
        }

        int height = rows.size();
        Tile[][] tiles = new Tile[height][width];
        Set<Integer> boxes = new HashSet<>();
        int playerPos = -1;
        int boxCount = 0;
        int goalCount = 0;

        for (int row = 0; row < height; row++) {
            String line = rows.get(row);
            for (int col = 0; col < width; col++) {
                char c = col < line.length() ? line.charAt(col) : ' ';
                int pos = row * width + col;
                switch (c) {
                    case '#':
                        tiles[row][col] = Tile.WALL;
                        break;
                    case ' ':
                        tiles[row][col] = Tile.FLOOR;
                        break;
                    case '.':
                        tiles[row][col] = Tile.GOAL;
                        goalCount++;
                        break;
                    case '$':
                        tiles[row][col] = Tile.FLOOR;
                        boxes.add(pos);
                        break;
                    case '*':
                        tiles[row][col] = Tile.GOAL;
                        boxes.add(pos);
                        goalCount++;
                        break;
                    case '@':
                        tiles[row][col] = Tile.FLOOR;
                        if (playerPos >= 0) {
                            throw new LevelFormatException("关卡「" + id + "」存在多个玩家");
                        }
                        playerPos = pos;
                        break;
                    case '+':
                        tiles[row][col] = Tile.GOAL;
                        if (playerPos >= 0) {
                            throw new LevelFormatException("关卡「" + id + "」存在多个玩家");
                        }
                        playerPos = pos;
                        goalCount++;
                        break;
                    default:
                        throw new LevelFormatException("关卡「" + id + "」第 " + (row + 1)
                                + " 行第 " + (col + 1) + " 列出现非法字符 '" + c + "'");
                }
                if (c == '$' || c == '*') {
                    boxCount++;
                }
            }
        }

        if (playerPos < 0) {
            throw new LevelFormatException("关卡「" + id + "」缺少玩家（@ 或 +）");
        }
        if (boxCount == 0) {
            throw new LevelFormatException("关卡「" + id + "」没有箱子");
        }
        if (boxCount != goalCount) {
            throw new LevelFormatException("关卡「" + id + "」箱子数(" + boxCount
                    + ")与目标点数(" + goalCount + ")不一致");
        }

        String name = meta.getOrDefault("name", id);
        String author = meta.getOrDefault("author", "Sunyx-cmd");
        String difficulty = meta.getOrDefault("difficulty", "★");
        return new Level(id, name, author, difficulty, tiles, boxes, playerPos);
    }

    /** 拆分注释与地图行，并去掉地图首尾的空行。 */
    private static List<String> extractRows(String text, Map<String, String> meta) {
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n');
        List<String> rows = new ArrayList<>();
        boolean insideMap = false;
        for (String rawLine : normalized.split("\n", -1)) {
            String line = stripTrailingWhitespace(rawLine);
            if (!insideMap && line.trim().startsWith(META_PREFIX)) {
                parseMeta(line.trim().substring(META_PREFIX.length()).trim(), meta);
                continue;
            }
            if (!insideMap && line.trim().isEmpty()) {
                continue;
            }
            insideMap = true;
            rows.add(line);
        }
        while (!rows.isEmpty() && rows.get(rows.size() - 1).trim().isEmpty()) {
            rows.remove(rows.size() - 1);
        }
        return rows;
    }

    private static void parseMeta(String line, Map<String, String> meta) {
        int colon = line.indexOf(':');
        if (colon < 0) {
            return; // 纯注释行，忽略
        }
        String key = line.substring(0, colon).trim().toLowerCase(Locale.ROOT);
        String value = line.substring(colon + 1).trim();
        if (key.equals("name") || key.equals("author") || key.equals("difficulty")) {
            meta.put(key, value);
        }
    }

    private static String stripTrailingWhitespace(String line) {
        int end = line.length();
        while (end > 0 && Character.isWhitespace(line.charAt(end - 1))) {
            end--;
        }
        return line.substring(0, end);
    }
}
