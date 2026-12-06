/*
 * 贡献说明：本文件由本人独立编写（AI 仅负责讲解），详见 docs/ATTRIBUTION.md。
 */
package com.sunyxc.games.core;

/**
 * 项目的基本信息：项目名、作者、学号、版本号。
 * 本文件由本人编写，AI 负责讲解与代码审查。
 */
public final class ProjectInfo {

    /** 中文项目名。 */
    public static final String PROJECT_NAME = "推箱子与五子棋";

    /** 英文项目名。 */
    public static final String ENGLISH_NAME = "Sokoban & Gomoku";

    /** 作者姓名。 */
    public static final String AUTHOR = "순위에신";

    /** 学号。 */
    public static final String STUDENT_ID = "24215790";

    /** 版本号。 */
    public static final String VERSION = "1.0.0";

    private ProjectInfo() {
        // 工具类，不需要创建对象
    }

    /** 返回“作者（学号）”格式的一句话，供游戏和帮助信息使用。 */
    public static String authorLine() {
        return AUTHOR + "（学号 " + STUDENT_ID + "）";
    }

    /** 返回“项目名 v版本号”。 */
    public static String versionLine() {
        return PROJECT_NAME + " v" + VERSION;
    }
}