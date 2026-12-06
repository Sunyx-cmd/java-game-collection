/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.gomoku;

/**
 * AI 难度：控制搜索深度、时间预算与候选点数量。
 *
 * <p>三档设计的目标：</p>
 * <ul>
 *   <li>{@link #EASY}：只做一步贪心（会成五、会挡五），适合新手；</li>
 *   <li>{@link #NORMAL}：深度 2 的 α-β 搜索，能看两步；</li>
 *   <li>{@link #HARD}：迭代加深至深度 6 + 2 秒时间预算，能识别双三、双四等复合威胁。</li>
 * </ul>
 */
public enum AiLevel {

    EASY("简单", 0, 80, 6, 4),
    NORMAL("普通", 2, 500, 10, 8),
    HARD("困难", 6, 2_000, 12, 10);

    private final String label;
    private final int depth;
    private final int timeBudgetMs;
    private final int rootCandidates;
    private final int innerCandidates;

    AiLevel(String label, int depth, int timeBudgetMs, int rootCandidates, int innerCandidates) {
        this.label = label;
        this.depth = depth;
        this.timeBudgetMs = timeBudgetMs;
        this.rootCandidates = rootCandidates;
        this.innerCandidates = innerCandidates;
    }

    /** 中文难度名。 */
    public String label() {
        return label;
    }

    /** 搜索深度（0 表示不做搜索，只贪心）。 */
    public int depth() {
        return depth;
    }

    /** 单步思考时间上限（毫秒）。 */
    public int timeBudgetMs() {
        return timeBudgetMs;
    }

    /** 根节点候选点数量上限。 */
    public int rootCandidates() {
        return rootCandidates;
    }

    /** 搜索内部节点候选点数量上限。 */
    public int innerCandidates() {
        return innerCandidates;
    }
}
