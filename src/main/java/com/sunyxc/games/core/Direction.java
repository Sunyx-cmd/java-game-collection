/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.core;

import java.util.Locale;

/**
 * 控制台游戏中使用的四个移动方向。
 *
 * <p>{@code dx/dy} 遵循屏幕坐标系：{@code y} 向下为正。方向键字母采用
 * 经典 WASD 布局（{@code w/a/s/d}），也支持方向符号
 * {@code ↑ ↓ ← →} 直接输入。</p>
 */
public enum Direction {

    UP(0, -1, 'w', '↑', "上"),
    DOWN(0, 1, 's', '↓', "下"),
    LEFT(-1, 0, 'a', '←', "左"),
    RIGHT(1, 0, 'd', '→', "右");

    private final int dx;
    private final int dy;
    private final char key;
    private final char arrow;
    private final String label;

    Direction(int dx, int dy, char key, char arrow, String label) {
        this.dx = dx;
        this.dy = dy;
        this.key = key;
        this.arrow = arrow;
        this.label = label;
    }

    /** 列方向增量（左为 -1）。 */
    public int dx() {
        return dx;
    }

    /** 行方向增量（上为 -1）。 */
    public int dy() {
        return dy;
    }

    /** WASD 键盘字符。 */
    public char key() {
        return key;
    }

    /** 终端可显示的方向箭头。 */
    public char arrow() {
        return arrow;
    }

    /** 中文名称，用于提示信息。 */
    public String label() {
        return label;
    }

    /** 反方向。 */
    public Direction opposite() {
        switch (this) {
            case UP:
                return DOWN;
            case DOWN:
                return UP;
            case LEFT:
                return RIGHT;
            default:
                return LEFT;
        }
    }

    /**
     * 把用户输入解析为方向。
     *
     * @param key 单个字符，支持 w/a/s/d、W/A/S/D 与 ↑↓←→
     * @return 对应方向；无法识别时返回 {@code null}
     */
    public static Direction fromKey(char key) {
        switch (Character.toLowerCase(key)) {
            case 'w':
                return UP;
            case 's':
                return DOWN;
            case 'a':
                return LEFT;
            case 'd':
                return RIGHT;
            case '↑':
                return UP;
            case '↓':
                return DOWN;
            case '←':
                return LEFT;
            case '→':
                return RIGHT;
            default:
                return null;
        }
    }

    /**
     * 把命令解析为方向：支持 {@code w/a/s/d}、{@code up/down/left/right}
     * 以及中文 {@code 上/下/左/右}。
     *
     * @param word 用户输入的命令
     * @return 对应方向；无法识别时返回 {@code null}
     */
    public static Direction fromWord(String word) {
        if (word == null) {
            return null;
        }
        String text = word.trim().toLowerCase(Locale.ROOT);
        switch (text) {
            case "w":
            case "up":
            case "上":
                return UP;
            case "s":
            case "down":
            case "下":
                return DOWN;
            case "a":
            case "left":
            case "左":
                return LEFT;
            case "d":
            case "right":
            case "右":
                return RIGHT;
            default:
                return null;
        }
    }
}
