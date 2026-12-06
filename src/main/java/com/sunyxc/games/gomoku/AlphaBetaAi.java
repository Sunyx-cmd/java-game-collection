/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.gomoku;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Objects;
import java.util.Random;

/**
 * 基于 Minimax + α-β 剪枝的五子棋 AI。
 *
 * <h2>决策流程</h2>
 * <ol>
 *   <li><b>必胜检查</b>：能一步成五直接下；</li>
 *   <li><b>必防检查</b>：对手一步成五，则堵住其成五点；</li>
 *   <li><b>贪心/搜索</b>：简单难度按棋型分随机取优；普通/困难难度进入
 *       α-β 搜索（迭代加深，偶数层递增，困难难度最多到 6 层、2 秒时间预算）；</li>
 *   <li><b>候选点裁剪</b>：只考虑已有棋子周围 2 格内的空点，并按
 *       "己方进攻分 × 2 + 对手防守分"排序，限制每层分支数。</li>
 * </ol>
 *
 * <h2>α-β 剪枝</h2>
 * 极大层维护下界 α、极小层维护上界 β；一旦 {@code α ≥ β}，当前节点的
 * 后续兄弟节点不可能影响上层决策，直接剪掉。配合候选点排序（好棋先搜），
 * 剪枝效率显著提高，等效于在相同时间内搜索更深。
 *
 * <h2>置换表</h2>
 * 用 Zobrist 哈希缓存"已精确求值"的局面结果，避免不同落子顺序到达同一
 * 局面时重复搜索（五子棋中换序局面非常多）。
 */
public final class AlphaBetaAi {

    /** 搜索层判定为必胜/必败的分值。 */
    public static final int WIN_SCORE = 5_000_000;

    /** 置换表容量上限，超过后清空，避免内存无限增长。 */
    private static final int TT_LIMIT = 200_000;

    private static final long SIDE_KEY = 0x9E37_79B9_7F4A_7C15L;

    private final AiLevel level;
    private final Random random;
    private final Map<Long, Entry> transposition = new HashMap<>();

    private long deadlineNanos;
    private int lastCompletedDepth;

    public AlphaBetaAi(AiLevel level) {
        this(level, 2026_12_06L);
    }

    /**
     * @param level 难度
     * @param seed  随机种子；简单难度有随机性，固定种子保证可复现
     */
    public AlphaBetaAi(AiLevel level, long seed) {
        this.level = Objects.requireNonNull(level, "level");
        this.random = new Random(seed);
    }

    public AiLevel level() {
        return level;
    }

    /** 最近一次 {@link #chooseMove} 完整完成的最大搜索深度，用于基准测试与调试。 */
    public int lastCompletedDepth() {
        return lastCompletedDepth;
    }

    /**
     * 为指定颜色选择一步棋。
     *
     * @param board 当前棋盘（不会被修改，搜索中会自行回溯）
     * @param me    AI 执子颜色
     * @return 选定的落子
     */
    public Move chooseMove(Board board, Stone me) {
        Objects.requireNonNull(board, "board");
        if (me == Stone.EMPTY) {
            throw new IllegalArgumentException("AI 必须执黑或执白");
        }
        if (board.isFull()) {
            throw new IllegalStateException("棋盘已满，没有可落子的点");
        }
        if (board.stoneCount() == 0) {
            return new Move(Board.SIZE / 2, Board.SIZE / 2, me);
        }

        List<Move> candidates = generateCandidates(board, me, Math.max(level.rootCandidates(), 4));
        if (candidates.isEmpty()) {
            return centerFallback(board, me);
        }

        // 1) 一步成五
        for (Move candidate : candidates) {
            if (winsIfPlaced(board, candidate.row(), candidate.col(), me)) {
                return candidate;
            }
        }
        // 2) 堵住对手一步成五
        Move blocking = findBlockingMove(board, me);
        if (blocking != null) {
            return blocking;
        }
        // 3) 简单难度：贪心 + 少量随机
        if (level.depth() <= 0) {
            return pickGreedy(candidates);
        }
        // 4) 迭代加深 α-β
        return searchBest(board, me, candidates);
    }

    // ------------------------------------------------------------------
    // 搜索
    // ------------------------------------------------------------------

    private Move searchBest(Board board, Stone me, List<Move> candidates) {
        transposition.clear();
        lastCompletedDepth = 0;
        deadlineNanos = System.nanoTime() + level.timeBudgetMs() * 1_000_000L;
        Move best = candidates.get(0);
        int maxDepth = Math.min(level.depth(), 8);
        for (int depth = 2; depth <= maxDepth; depth += 2) {
            Move iterationBest;
            try {
                iterationBest = searchRoot(board, me, depth);
            } catch (SearchTimeout timeout) {
                break;
            }
            if (iterationBest != null) {
                best = iterationBest;
                lastCompletedDepth = depth;
            }
            if (System.nanoTime() >= deadlineNanos) {
                break;
            }
        }
        return best;
    }

    private Move searchRoot(Board board, Stone me, int depth) {
        List<Move> candidates = generateCandidates(board, me, level.rootCandidates());
        int bestScore = Integer.MIN_VALUE + 2;
        Move best = null;
        for (Move move : candidates) {
            board.place(move.row(), move.col(), me);
            int score;
            if (GomokuJudge.isWinningMove(board, move.row(), move.col())) {
                score = WIN_SCORE;
            } else {
                score = minimax(board, me.opposite(), me, depth - 1,
                        Integer.MIN_VALUE + 2, Integer.MAX_VALUE - 2);
            }
            board.remove(move.row(), move.col());
            if (score > bestScore) {
                bestScore = score;
                best = move;
            }
        }
        return best;
    }

    /**
     * Minimax（带 α-β 剪枝）。分数始终从 {@code me} 的视角返回。
     */
    private int minimax(Board board, Stone toMove, Stone me, int depth, int alpha, int beta) {
        if (System.nanoTime() > deadlineNanos) {
            throw new SearchTimeout();
        }
        if (depth <= 0) {
            return Evaluator.score(board, me);
        }
        if (board.isFull()) {
            return 0;
        }
        boolean maximizing = toMove == me;
        long key = board.zobristKey() ^ (maximizing ? SIDE_KEY : 0L);
        Entry cached = transposition.get(key);
        if (cached != null && cached.depth >= depth) {
            return cached.score;
        }

        List<Move> candidates = generateCandidates(board, toMove, level.innerCandidates());
        if (candidates.isEmpty()) {
            return Evaluator.score(board, me);
        }
        int best = maximizing ? Integer.MIN_VALUE + 2 : Integer.MAX_VALUE - 2;
        int alphaStart = alpha;
        int betaStart = beta;
        boolean cutoff = false;
        for (Move move : candidates) {
            board.place(move.row(), move.col(), toMove);
            int score;
            if (GomokuJudge.isWinningMove(board, move.row(), move.col())) {
                score = toMove == me ? WIN_SCORE - depth : -WIN_SCORE + depth;
            } else {
                score = minimax(board, toMove.opposite(), me, depth - 1, alpha, beta);
            }
            board.remove(move.row(), move.col());

            if (maximizing) {
                if (score > best) {
                    best = score;
                }
                if (best > alpha) {
                    alpha = best;
                }
            } else {
                if (score < best) {
                    best = score;
                }
                if (best < beta) {
                    beta = best;
                }
            }
            if (alpha >= beta) {
                cutoff = true;
                break;
            }
        }
        // 只缓存"精确值"：落在 [alphaStart, betaStart] 之内的结果。
        // 剪枝边界值（fail-low / fail-high）不能当作精确分复用，否则会污染后续搜索。
        if (!cutoff && best > alphaStart && best < betaStart) {
            if (transposition.size() > TT_LIMIT) {
                transposition.clear();
            }
            transposition.put(key, new Entry(depth, best));
        }
        return best;
    }

    // ------------------------------------------------------------------
    // 候选点生成与辅助逻辑
    // ------------------------------------------------------------------

    /**
     * 生成候选点：已有棋子周围 2 格内的空点，按进攻/防守综合分降序排列。
     */
    public List<Move> generateCandidates(Board board, Stone toMove, int limit) {
        List<ScoredMove> scored = new ArrayList<>();
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                if (!board.isEmpty(row, col) || !board.hasNeighbor(row, col, 2)) {
                    continue;
                }
                int attack = PatternCounter.pointScore(board, row, col, toMove);
                int defend = PatternCounter.pointScore(board, row, col, toMove.opposite());
                scored.add(new ScoredMove(new Move(row, col, toMove), attack * 2 + defend));
            }
        }
        if (scored.isEmpty()) {
            return new ArrayList<>();
        }
        scored.sort((a, b) -> Integer.compare(b.score, a.score));
        int size = Math.min(Math.max(limit, 1), scored.size());
        List<Move> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            result.add(scored.get(i).move);
        }
        return result;
    }

    /** 如果对手存在一步成五的点，返回其中价值最高的堵点。 */
    private Move findBlockingMove(Board board, Stone me) {
        Stone opponent = me.opposite();
        Move best = null;
        int bestScore = Integer.MIN_VALUE;
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                if (!board.isEmpty(row, col) || !board.hasNeighbor(row, col, 2)) {
                    continue;
                }
                if (!winsIfPlaced(board, row, col, opponent)) {
                    continue;
                }
                int score = PatternCounter.pointScore(board, row, col, me);
                if (score > bestScore) {
                    bestScore = score;
                    best = new Move(row, col, me);
                }
            }
        }
        return best;
    }

    private boolean winsIfPlaced(Board board, int row, int col, Stone stone) {
        board.place(row, col, stone);
        boolean win = GomokuJudge.isWinningMove(board, row, col);
        board.remove(row, col);
        return win;
    }

    private Move pickGreedy(List<Move> candidates) {
        int bound = Math.min(3, candidates.size());
        // 70% 取最优，30% 在前三中随机——让"简单"难度有变化但不至于乱下。
        int index = random.nextInt(10) < 7 ? 0 : random.nextInt(bound);
        return candidates.get(index);
    }

    private Move centerFallback(Board board, Stone me) {
        int center = Board.SIZE / 2;
        if (board.isEmpty(center, center)) {
            return new Move(center, center, me);
        }
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                if (board.isEmpty(row, col)) {
                    return new Move(row, col, me);
                }
            }
        }
        throw new IllegalStateException("棋盘已满，没有可落子的点");
    }

    /** 带缓存的搜索异常：超时立即向上抛出，由迭代加深保留上一层结果。 */
    private static final class SearchTimeout extends RuntimeException {
        private static final long serialVersionUID = 1L;

        SearchTimeout() {
            super(null, null, false, false);
        }
    }

    /** 置换表条目：已搜索深度与精确分值。 */
    private static final class Entry {
        final int depth;
        final int score;

        Entry(int depth, int score) {
            this.depth = depth;
            this.score = score;
        }
    }

    /** 候选点 + 排序分。 */
    private static final class ScoredMove {
        final Move move;
        final int score;

        ScoredMove(Move move, int score) {
            this.move = move;
            this.score = score;
        }
    }
}
