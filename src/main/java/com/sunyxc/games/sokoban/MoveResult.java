/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.sokoban;

/**
 * 一次移动的结果。
 *
 * <p>三种情况：被挡住（{@link #isMoved()} 为 false）、普通走动、
 * 推动箱子。状态本身不可变，因此结果中携带的是"移动后的新状态"。</p>
 */
public final class MoveResult {

    private final SokobanState state;
    private final boolean moved;
    private final boolean pushed;

    private MoveResult(SokobanState state, boolean moved, boolean pushed) {
        this.state = state;
        this.moved = moved;
        this.pushed = pushed;
    }

    /** 被墙或箱子挡住，状态保持不变。 */
    public static MoveResult blocked(SokobanState state) {
        return new MoveResult(state, false, false);
    }

    /** 成功移动；{@code pushed} 表示是否推动了箱子。 */
    public static MoveResult moved(SokobanState state, boolean pushed) {
        return new MoveResult(state, true, pushed);
    }

    /** 移动后的状态（被挡住时即原状态）。 */
    public SokobanState state() {
        return state;
    }

    public boolean isMoved() {
        return moved;
    }

    public boolean isPushed() {
        return pushed;
    }

    public boolean isBlocked() {
        return !moved;
    }
}
