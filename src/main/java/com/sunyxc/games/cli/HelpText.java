/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.cli;

import com.sunyxc.games.core.ConsoleIO;

/**
 * 帮助文本：集中维护游戏说明，便于主菜单与 README 保持一致。
 */
public final class HelpText {

    private HelpText() {
        // 工具类，禁止实例化
    }

    /** 打印完整说明。 */
    public static void print(ConsoleIO io) {
        io.println();
        io.println("=============== 游戏说明 ===============");
        io.println("【推箱子 Sokoban】");
        io.println("  目标：把所有箱子（[]）推到目标点（..）上，全部归位即通关。");
        io.println("  操作：w/a/s/d 分别向上/下/左/右移动；玩家 () 只能推箱子，不能拉。");
        io.println("  命令：undo 撤销一步，restart 重开本关，hint 提示下一步，quit 退出本关。");
        io.println("  小心：箱子被推进两面靠墙的角落后就再也推不出来了。");
        io.println();
        io.println("【五子棋 Gomoku】");
        io.println("  目标：己方棋子在横、竖、斜任意方向连成五子即获胜。");
        io.println("  坐标：行为 1~15（从上到下），列为 A~O（从左到右），例如 H8 是天元。");
        io.println("  输入：可直接输入“8 8”或“H8”落子。");
        io.println("  命令：undo 悔棋（一次撤回双方各一手），restart 重开，quit 退出。");
        io.println("  难度：简单＝一步贪心；普通＝2 层 α-β；困难＝迭代加深至 6 层（2 秒预算）。");
        io.println();
        io.println("【成绩统计】");
        io.println("  对局结果保存在 data/records.json，主菜单“成绩统计”可查看汇总。");
        io.println("=======================================");
    }
}
