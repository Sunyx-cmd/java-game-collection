/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.sokoban;

import com.sunyxc.games.core.Direction;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 推箱子求解器：广度优先搜索（BFS）求最短移动步数解。
 *
 * <h2>为什么用 BFS</h2>
 * 每条移动边代价为 1，BFS 第一次到达"所有箱子在目标点"的状态时，路径必然最短。
 * DFS 需要遍历全部状态才能比较长度，A* 则需要设计一致性启发函数；
 * 对本项目的小规模关卡（箱子数 ≤ 4）BFS 足够快，且最优性可以严格论证。
 *
 * <h2>去重与剪枝</h2>
 * <ul>
 *   <li>状态编码 {@link SokobanState#key()}：玩家位置 + 升序箱子位置；
 *       相同编码即等价状态，用 {@code HashMap} 去重，避免指数级重复；</li>
 *   <li>角落死锁剪枝：箱子被推入"两面靠墙且不在目标点"的格子后永远无法
 *       再被推动，此类后继状态直接丢弃；</li>
 *   <li>状态数与时间上限：交互式 {@code hint} 场景下防止长时间卡顿。</li>
 * </ul>
 *
 * <h2>复杂度</h2>
 * 状态上界为 {@code 玩家位置数 × C(空地数, 箱子数)}，最坏指数级；
 * 实际关卡经剪枝后通常在数百到数万状态内求解。
 */
public final class SokobanSolver {

    /** 默认状态数上限：防止病态关卡耗尽内存（内置最难关卡约需 35 万状态）。 */
    public static final int DEFAULT_STATE_LIMIT = 500_000;

    private SokobanSolver() {
        // 工具类，禁止实例化
    }

    /** 以默认参数求解一个关卡。 */
    public static SolveResult solve(Level level) {
        return solve(SokobanState.initial(level), DEFAULT_STATE_LIMIT, 0L);
    }

    /** 从任意局面求解（用于游戏中偏离预计算解后的提示）。 */
    public static SolveResult solve(SokobanState start) {
        return solve(start, DEFAULT_STATE_LIMIT, 0L);
    }

    /**
     * 从任意局面求解。
     *
     * @param start        起始局面
     * @param stateLimit   最多扩展的状态数
     * @param timeLimitMs  时间上限（毫秒）；{@code <= 0} 表示不限制时间
     */
    public static SolveResult solve(SokobanState start, int stateLimit, long timeLimitMs) {
        long begin = System.nanoTime();
        long deadline = timeLimitMs > 0 ? begin + timeLimitMs * 1_000_000L : Long.MAX_VALUE;

        Map<String, String> parentKey = new HashMap<>();
        Map<String, Direction> parentDirection = new HashMap<>();
        Deque<SokobanState> queue = new ArrayDeque<>();

        String startKey = start.key();
        parentKey.put(startKey, null);
        queue.add(start);

        int visited = 0;
        while (!queue.isEmpty()) {
            if (System.nanoTime() > deadline) {
                return SolveResult.limitReached(visited, elapsedMs(begin));
            }
            SokobanState current = queue.poll();
            visited++;

            if (current.isSolved()) {
                List<Direction> path = reconstruct(current.key(), parentKey, parentDirection);
                return SolveResult.solved(path, visited, elapsedMs(begin));
            }

            for (Direction direction : Direction.values()) {
                MoveResult result = current.move(direction);
                if (!result.isMoved()) {
                    continue;
                }
                SokobanState next = result.state();
                if (result.isPushed() && next.hasCornerDeadlock()) {
                    continue; // 角落死锁：此路永远无法通关
                }
                String key = next.key();
                if (parentKey.containsKey(key)) {
                    continue;
                }
                if (parentKey.size() >= stateLimit) {
                    return SolveResult.limitReached(visited, elapsedMs(begin));
                }
                parentKey.put(key, current.key());
                parentDirection.put(key, direction);
                queue.add(next);
            }
        }
        return SolveResult.unsolvable(visited, elapsedMs(begin));
    }

    /** 从目标状态沿父指针回溯并反转，得到从起点出发的移动序列。 */
    private static List<Direction> reconstruct(String solvedKey,
                                               Map<String, String> parentKey,
                                               Map<String, Direction> parentDirection) {
        List<Direction> reversed = new ArrayList<>();
        String key = solvedKey;
        while (key != null) {
            Direction direction = parentDirection.get(key);
            if (direction == null) {
                break; // 已回溯到起点
            }
            reversed.add(direction);
            key = parentKey.get(key);
        }
        Collections.reverse(reversed);
        return reversed;
    }

    private static long elapsedMs(long beginNanos) {
        return (System.nanoTime() - beginNanos) / 1_000_000L;
    }
}
