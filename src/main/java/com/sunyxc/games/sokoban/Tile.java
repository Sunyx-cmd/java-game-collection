/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.sokoban;

/**
 * 推箱子地图的静态地形。箱子与玩家属于动态状态，不放在地形中。
 */
public enum Tile {

    /** 墙，不可通过。 */
    WALL,
    /** 普通地板。 */
    FLOOR,
    /** 目标点，箱子推到这里即算归位。 */
    GOAL;

    /** 是否不可通过。 */
    public boolean isWall() {
        return this == WALL;
    }

    /** 是否为目标点。 */
    public boolean isGoal() {
        return this == GOAL;
    }
}
