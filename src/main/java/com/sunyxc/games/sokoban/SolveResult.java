/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.sokoban;

import com.sunyxc.games.core.Direction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * BFS 求解器的结果。
 *
 * <p>用状态枚举区分"有解 / 无解 / 达到搜索上限"三种情况。搜索上限与时间上限
 * 是面向交互式提示的保护：宁可告诉玩家"这次没算出来"，也不让界面卡死。</p>
 */
public final class SolveResult {

    /** 求解状态。 */
    public enum Status {
        /** 找到最短解。 */
        SOLVED,
        /** 搜索完整个可达状态空间仍无解。 */
        UNSOLVABLE,
        /** 触发状态数或时间上限，未得出最终结论。 */
        LIMIT_REACHED
    }

    private final Status status;
    private final List<Direction> moves;
    private final int visitedStates;
    private final long elapsedMs;

    private SolveResult(Status status, List<Direction> moves, int visitedStates, long elapsedMs) {
        this.status = status;
        this.moves = Collections.unmodifiableList(new ArrayList<>(moves));
        this.visitedStates = visitedStates;
        this.elapsedMs = elapsedMs;
    }

    public static SolveResult solved(List<Direction> moves, int visitedStates, long elapsedMs) {
        return new SolveResult(Status.SOLVED, moves, visitedStates, elapsedMs);
    }

    public static SolveResult unsolvable(int visitedStates, long elapsedMs) {
        return new SolveResult(Status.UNSOLVABLE, Collections.emptyList(), visitedStates, elapsedMs);
    }

    public static SolveResult limitReached(int visitedStates, long elapsedMs) {
        return new SolveResult(Status.LIMIT_REACHED, Collections.emptyList(), visitedStates, elapsedMs);
    }

    public Status status() {
        return status;
    }

    public boolean isSolved() {
        return status == Status.SOLVED;
    }

    /** 最短解（被挡住的移动不会出现在解中）。 */
    public List<Direction> moves() {
        return moves;
    }

    /** 解法长度（移动步数）。 */
    public int length() {
        return moves.size();
    }

    /** 解法对应的 wasd 字符串。 */
    public String solutionLetters() {
        return SokobanSolutions.toLetters(moves);
    }

    /** 搜索访问过的状态数，用于性能分析。 */
    public int visitedStates() {
        return visitedStates;
    }

    public long elapsedMs() {
        return elapsedMs;
    }

    @Override
    public String toString() {
        switch (status) {
            case SOLVED:
                return "有解：长度 " + moves.size() + "，访问状态 " + visitedStates
                        + "，耗时 " + elapsedMs + "ms";
            case UNSOLVABLE:
                return "无解，访问状态 " + visitedStates + "，耗时 " + elapsedMs + "ms";
            default:
                return "达到搜索上限，访问状态 " + visitedStates + "，耗时 " + elapsedMs + "ms";
        }
    }
}
