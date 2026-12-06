/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.gomoku;

import java.util.ArrayList;
import java.util.List;

/**
 * 15×15 五子棋棋盘。
 *
 * <p>棋盘是可变的（AI 搜索需要反复落子/撤子），但提供了
 * {@link #copy()} 用于需要独立快照的场合。每次落子/撤子都会同步维护
 * Zobrist 哈希，置换表因此可以直接取用 {@link #zobristKey()}。</p>
 */
public final class Board {

    /** 棋盘边长（标准五子棋 15 路）。 */
    public static final int SIZE = 15;

    private final Stone[][] cells;
    private int stoneCount;
    private long zobristKey;

    /** 创建空棋盘。 */
    public Board() {
        cells = new Stone[SIZE][SIZE];
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                cells[row][col] = Stone.EMPTY;
            }
        }
    }

    /** 深拷贝当前棋盘（不含任何共享引用）。 */
    public Board copy() {
        Board copy = new Board();
        for (int row = 0; row < SIZE; row++) {
            System.arraycopy(cells[row], 0, copy.cells[row], 0, SIZE);
        }
        copy.stoneCount = stoneCount;
        copy.zobristKey = zobristKey;
        return copy;
    }

    public boolean inBounds(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    /** 取棋子；越界或空位返回 {@link Stone#EMPTY}，便于模式扫描。 */
    public Stone get(int row, int col) {
        if (!inBounds(row, col)) {
            return Stone.EMPTY;
        }
        return cells[row][col];
    }

    public boolean isEmpty(int row, int col) {
        return inBounds(row, col) && cells[row][col] == Stone.EMPTY;
    }

    /**
     * 落子。
     *
     * @throws IllegalArgumentException 坐标越界、颜色为空或该点已有棋子
     */
    public void place(int row, int col, Stone stone) {
        if (!inBounds(row, col)) {
            throw new IllegalArgumentException("落子越界: (" + row + ", " + col + ")");
        }
        if (stone == Stone.EMPTY) {
            throw new IllegalArgumentException("不能落空子");
        }
        if (cells[row][col] != Stone.EMPTY) {
            throw new IllegalStateException("位置 (" + row + ", " + col + ") 已有棋子");
        }
        cells[row][col] = stone;
        stoneCount++;
        zobristKey ^= Zobrist.value(stone, row, col);
    }

    /** 移除棋子（AI 回溯、悔棋使用）。 */
    public void remove(int row, int col) {
        Stone stone = get(row, col);
        if (stone == Stone.EMPTY) {
            return;
        }
        cells[row][col] = Stone.EMPTY;
        stoneCount--;
        zobristKey ^= Zobrist.value(stone, row, col);
    }

    public int stoneCount() {
        return stoneCount;
    }

    public boolean isFull() {
        return stoneCount >= SIZE * SIZE;
    }

    /** 当前局面哈希（不含轮到谁走）。 */
    public long zobristKey() {
        return zobristKey;
    }

    /** 全部已落子的坐标。 */
    public List<int[]> occupied() {
        List<int[]> result = new ArrayList<>(stoneCount);
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (cells[row][col] != Stone.EMPTY) {
                    result.add(new int[]{row, col});
                }
            }
        }
        return result;
    }

    /** 指定格子周围 {@code radius} 内是否存在棋子（用于候选点生成）。 */
    public boolean hasNeighbor(int row, int col, int radius) {
        for (int dr = -radius; dr <= radius; dr++) {
            for (int dc = -radius; dc <= radius; dc++) {
                if (dr == 0 && dc == 0) {
                    continue;
                }
                int r = row + dr;
                int c = col + dc;
                if (inBounds(r, c) && cells[r][c] != Stone.EMPTY) {
                    return true;
                }
            }
        }
        return false;
    }

    /** 棋盘的文本形式，便于调试与单元测试断言。 */
    public String toAscii() {
        StringBuilder builder = new StringBuilder();
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                builder.append(cells[row][col].symbol());
            }
            builder.append('\n');
        }
        return builder.toString();
    }
}
