/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.sokoban;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 一个推箱子关卡的静态信息：地形、目标点、初始箱子与玩家位置。
 *
 * <p>坐标采用"一维位置编码"：{@code pos = row * width + col}。
 * 相比到处传递 {@code (row, col)} 二元组，一维编码可以直接放进
 * {@code Set<Integer>}/{@code HashMap}，也便于把局面状态编码成字符串做去重。</p>
 *
 * <p>本类不可变：棋盘地形与初始箱子的副本都在构造时生成，防止外部修改。</p>
 */
public final class Level {

    private final String id;
    private final String name;
    private final String author;
    private final String difficulty;
    private final Tile[][] tiles;
    private final Set<Integer> initialBoxes;
    private final int initialPlayerPos;
    private final int width;
    private final int height;
    private final int goalCount;

    Level(String id, String name, String author, String difficulty,
          Tile[][] tiles, Set<Integer> initialBoxes, int initialPlayerPos) {
        this.id = id;
        this.name = name;
        this.author = author;
        this.difficulty = difficulty;
        this.height = tiles.length;
        this.width = height == 0 ? 0 : tiles[0].length;
        this.tiles = new Tile[height][width];
        int goals = 0;
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                Tile tile = tiles[row][col];
                if (tile == null) {
                    tile = Tile.WALL;
                }
                this.tiles[row][col] = tile;
                if (tile.isGoal()) {
                    goals++;
                }
            }
        }
        this.goalCount = goals;
        this.initialBoxes = Collections.unmodifiableSet(new HashSet<>(initialBoxes));
        this.initialPlayerPos = initialPlayerPos;
    }

    /** 关卡标识（文件名去扩展名），用于定位预计算解法。 */
    public String id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String author() {
        return author;
    }

    /** 难度星级，例如 {@code "★★"}。 */
    public String difficulty() {
        return difficulty;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /** 棋盘格子总数。 */
    public int cellCount() {
        return width * height;
    }

    /** 二进制位置编码的行号。 */
    public int rowOf(int pos) {
        return pos / width;
    }

    /** 二进制位置编码的列号。 */
    public int colOf(int pos) {
        return pos % width;
    }

    /** 由行列计算一维位置编码。 */
    public int posOf(int row, int col) {
        return row * width + col;
    }

    public boolean inBounds(int row, int col) {
        return row >= 0 && row < height && col >= 0 && col < width;
    }

    /** 按一维位置取地形；越界视为墙。 */
    public Tile tileAt(int pos) {
        return tileAt(rowOf(pos), colOf(pos));
    }

    /** 按行列取地形；越界视为墙，便于移动逻辑统一处理边界。 */
    public Tile tileAt(int row, int col) {
        if (!inBounds(row, col)) {
            return Tile.WALL;
        }
        return tiles[row][col];
    }

    /** 某一维位置是否为目标点。 */
    public boolean isGoal(int pos) {
        return tileAt(pos).isGoal();
    }

    /** 初始箱子位置（只读）。 */
    public Set<Integer> initialBoxes() {
        return initialBoxes;
    }

    /** 初始玩家位置。 */
    public int initialPlayerPos() {
        return initialPlayerPos;
    }

    /** 目标点数量。 */
    public int goalCount() {
        return goalCount;
    }

    /** 箱子数量（与目标点数量相等，由解析器保证）。 */
    public int boxCount() {
        return initialBoxes.size();
    }

    @Override
    public String toString() {
        return "#" + id + " " + name + " (" + difficulty + ")";
    }
}
