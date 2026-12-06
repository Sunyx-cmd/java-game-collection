/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.sokoban;

import com.sunyxc.games.core.Direction;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * 推箱子的不可变局面状态。
 *
 * <p>状态 = 玩家位置 + 箱子位置集合 + 统计步数。所有修改类操作都返回新对象，
 * 因此撤销只需保存历史状态引用，BFS 求解时也可以安全地共享状态。</p>
 *
 * <p>状态编码 {@link #key()} 用于 BFS 去重：首字符为玩家位置，
 * 其后是升序排列的箱子位置。长度固定为 1 + 箱子数，
 * 比 {@code "player=3,boxes=[5,9]"} 这类字符串更省内存、比较也更快。</p>
 */
public final class SokobanState {

    private final Level level;
    private final int playerPos;
    private final Set<Integer> boxes;
    private final int moves;
    private final int pushes;

    private SokobanState(Level level, int playerPos, Set<Integer> boxes, int moves, int pushes) {
        this.level = level;
        this.playerPos = playerPos;
        this.boxes = Collections.unmodifiableSet(boxes);
        this.moves = moves;
        this.pushes = pushes;
    }

    /** 关卡的初始局面。 */
    public static SokobanState initial(Level level) {
        Objects.requireNonNull(level, "level");
        return new SokobanState(level, level.initialPlayerPos(),
                new HashSet<>(level.initialBoxes()), 0, 0);
    }

    /**
     * 尝试朝一个方向移动。
     *
     * <p>规则：玩家前方是地板则走过去；前方是箱子且箱子再前方是空地则推动；
     * 否则被挡住。推动箱子的步数同时增加移动次数与推动次数。</p>
     */
    public MoveResult move(Direction direction) {
        int row = row();
        int col = col();
        int nextRow = row + direction.dy();
        int nextCol = col + direction.dx();
        if (level.tileAt(nextRow, nextCol).isWall()) {
            return MoveResult.blocked(this);
        }
        int nextPos = level.posOf(nextRow, nextCol);
        if (boxes.contains(nextPos)) {
            int boxRow = nextRow + direction.dy();
            int boxCol = nextCol + direction.dx();
            if (level.tileAt(boxRow, boxCol).isWall()) {
                return MoveResult.blocked(this);
            }
            int boxTarget = level.posOf(boxRow, boxCol);
            if (boxes.contains(boxTarget)) {
                return MoveResult.blocked(this);
            }
            Set<Integer> nextBoxes = new HashSet<>(boxes);
            nextBoxes.remove(nextPos);
            nextBoxes.add(boxTarget);
            return MoveResult.moved(new SokobanState(level, nextPos, nextBoxes,
                    moves + 1, pushes + 1), true);
        }
        return MoveResult.moved(new SokobanState(level, nextPos, boxes, moves + 1, pushes), false);
    }

    /** 所有箱子都在目标点上即通关。 */
    public boolean isSolved() {
        for (int box : boxes) {
            if (!level.isGoal(box)) {
                return false;
            }
        }
        return true;
    }

    /** 当前玩家所在行。 */
    public int row() {
        return level.rowOf(playerPos);
    }

    /** 当前玩家所在列。 */
    public int col() {
        return level.colOf(playerPos);
    }

    public int playerPos() {
        return playerPos;
    }

    public Level level() {
        return level;
    }

    /** 箱子位置集合（只读）。 */
    public Set<Integer> boxes() {
        return boxes;
    }

    public int boxCount() {
        return boxes.size();
    }

    public int moves() {
        return moves;
    }

    public int pushes() {
        return pushes;
    }

    /** 指定位置是否为目标点上的箱子。 */
    public boolean isBoxOnGoal(int pos) {
        return boxes.contains(pos) && level.isGoal(pos);
    }

    /** 指定位置上的箱子是否已被卡死在角落（不可再推、且不在目标点）。 */
    public boolean isCornerBox(int pos) {
        if (!boxes.contains(pos) || level.isGoal(pos)) {
            return false;
        }
        int row = level.rowOf(pos);
        int col = level.colOf(pos);
        boolean blockedUp = level.tileAt(row - 1, col).isWall();
        boolean blockedDown = level.tileAt(row + 1, col).isWall();
        boolean blockedLeft = level.tileAt(row, col - 1).isWall();
        boolean blockedRight = level.tileAt(row, col + 1).isWall();
        return (blockedUp || blockedDown) && (blockedLeft || blockedRight);
    }

    /** 是否存在任意一个卡死角落的箱子（用于搜索剪枝与死局提示）。 */
    public boolean hasCornerDeadlock() {
        for (int box : boxes) {
            if (isCornerBox(box)) {
                return true;
            }
        }
        return false;
    }

    /** 用于 BFS 去重的紧凑状态编码。 */
    public String key() {
        int[] sorted = new int[boxes.size()];
        int index = 0;
        for (int box : boxes) {
            sorted[index++] = box;
        }
        Arrays.sort(sorted);
        StringBuilder builder = new StringBuilder(sorted.length + 1);
        builder.append((char) playerPos);
        for (int box : sorted) {
            builder.append((char) box);
        }
        return builder.toString();
    }

    @Override
    public String toString() {
        return "玩家=" + playerPos + " 箱子=" + boxes + " 步数=" + moves;
    }
}
