/*
 * 贡献说明：本文件初版由 AI 编程助手生成；作者审核/修改状态见 docs/AI_USAGE.md。
 */
package com.sunyxc.games.sokoban;

import com.sunyxc.games.core.ConsoleIO;
import com.sunyxc.games.core.Direction;
import com.sunyxc.games.core.DurationText;
import com.sunyxc.games.core.GameRecord;
import com.sunyxc.games.core.RecordStore;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * 推箱子的单局流程控制：渲染、命令读取、移动/撤销/提示、通关结算。
 *
 * <p>界面与规则分离：本类只管"一局游戏怎么进行"，移动规则在
 * {@link SokobanState}，求解在 {@link SokobanSolver}。这样单元测试可以直接
 * 测试规则与求解，不必模拟控制台。</p>
 */
public final class SokobanGame {

    private static final String LEGEND =
            "## 墙   .. 目标   [] 箱子   {} 箱子在目标   () 玩家   @@ 玩家在目标";

    private final ConsoleIO io;
    private final RecordStore store;
    private final String playerName;

    public SokobanGame(ConsoleIO io, RecordStore store, String playerName) {
        this.io = io;
        this.store = store;
        this.playerName = playerName;
    }

    /**
     * 开始一局。
     *
     * @param level              关卡
     * @param levelNumber        关卡序号（从 1 开始，用于显示与记录）
     * @param predefinedSolution 预计算最短解；可为 {@code null}
     */
    public void play(Level level, int levelNumber, List<Direction> predefinedSolution) {
        Deque<SokobanState> history = new ArrayDeque<>();
        SokobanState state = SokobanState.initial(level);
        List<Direction> solution = predefinedSolution == null
                ? null : new ArrayList<>(predefinedSolution);
        int hintIndex = solution == null ? -1 : 0;
        long startNanos = System.nanoTime();

        io.println();
        io.println("======== 第 " + levelNumber + " 关 · " + level.name() + " ========");
        io.println("难度 " + level.difficulty() + "   箱子 " + level.boxCount()
                + "   作者 " + level.author());
        io.println(LEGEND);

        while (true) {
            render(level, state);
            String command = io.readCommand(
                    "命令 [w/a/s/d 移动, undo 撤销, restart 重开, hint 提示, quit 退出]: ");
            if (command == null) {
                io.println("输入结束，返回菜单。");
                return;
            }
            if (command.isEmpty()) {
                continue;
            }
            switch (command) {
                case "quit":
                case "q":
                case "exit":
                    io.println("已退出本关。");
                    return;
                case "restart":
                case "r":
                    state = SokobanState.initial(level);
                    history.clear();
                    hintIndex = solution == null ? -1 : 0;
                    startNanos = System.nanoTime();
                    io.println("已重新开始本关。");
                    continue;
                case "undo":
                case "u":
                    if (history.isEmpty()) {
                        io.println("没有可以撤销的步骤。");
                    } else {
                        state = history.pop();
                        hintIndex = -1; // 局面已偏离预计算路径，提示改为实时求解
                        io.println("已撤销一步，当前 " + state.moves() + " 步。");
                    }
                    continue;
                case "hint":
                case "h":
                    if (hintIndex >= 0 && solution != null && hintIndex < solution.size()) {
                        Direction next = solution.get(hintIndex);
                        io.println("提示：下一步 " + next.arrow() + "（" + next.key()
                                + "），预计算最短解还剩 " + (solution.size() - hintIndex) + " 步。");
                    } else {
                        // 玩家偏离预计算最短解后实时兜底：给足状态上限与 2 秒时间，
                        // 内置最难关卡也能在 500,000 状态内求解完成。
                        SolveResult result = SokobanSolver.solve(state,
                                SokobanSolver.DEFAULT_STATE_LIMIT, 2_000L);
                        if (result.isSolved()) {
                            solution = new ArrayList<>(result.moves());
                            hintIndex = 0;
                            Direction next = solution.get(0);
                            io.println("提示：下一步 " + next.arrow() + "（" + next.key()
                                    + "），从当前局面最短还需 " + solution.size() + " 步。");
                        } else {
                            io.println("提示：当前局面无解，或搜索超出上限，建议 undo / restart。");
                        }
                    }
                    continue;
                default:
                    break;
            }

            Direction direction = Direction.fromWord(command);
            if (direction == null) {
                io.println("无法识别的命令，请输入 w/a/s/d 或 undo/restart/hint/quit。");
                continue;
            }
            MoveResult result = state.move(direction);
            if (!result.isMoved()) {
                io.println("被挡住了（前方是墙或箱子）。");
                continue;
            }
            history.push(state);
            state = result.state();
            if (solution != null && hintIndex >= 0) {
                if (hintIndex < solution.size() && solution.get(hintIndex) == direction) {
                    hintIndex++;
                } else {
                    hintIndex = -1;
                }
            }
            if (result.isPushed() && state.hasCornerDeadlock()) {
                io.println("警告：有箱子被卡死在角落，本局已无法通关，可用 undo 撤销。");
            }
            if (state.isSolved()) {
                render(level, state);
                long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;
                io.println("*** 恭喜通关！用时 " + DurationText.format(elapsedMs) + "，移动 "
                        + state.moves() + " 步，推动 " + state.pushes() + " 次。***");
                if (predefinedSolution != null) {
                    io.println("本关预计算最短解为 " + predefinedSolution.size() + " 步。");
                }
                store.add(GameRecord.now(GameRecord.GAME_SOKOBAN, playerName,
                        GameRecord.RESULT_WIN, "第" + levelNumber + "关 " + level.name(),
                        state.moves(), elapsedMs));
                if (store.lastSaveError() != null) {
                    io.println("（注意：成绩保存失败：" + store.lastSaveError() + "）");
                } else {
                    io.println("本局成绩已保存。");
                }
                return;
            }
        }
    }

    /** 渲染一帧棋盘。所有格子统一两字符宽，保证等宽字体下对齐。 */
    private void render(Level level, SokobanState state) {
        int onGoal = 0;
        for (int box : state.boxes()) {
            if (level.isGoal(box)) {
                onGoal++;
            }
        }
        StringBuilder out = new StringBuilder(level.height() * (level.width() * 2 + 4) + 96);
        out.append("----------------------------------------\n");
        out.append("步数 ").append(state.moves())
                .append("   推动 ").append(state.pushes())
                .append("   归位 ").append(onGoal).append('/').append(level.boxCount())
                .append('\n');
        for (int row = 0; row < level.height(); row++) {
            out.append("  ");
            for (int col = 0; col < level.width(); col++) {
                int pos = level.posOf(row, col);
                boolean goal = level.isGoal(pos);
                if (level.tileAt(row, col).isWall()) {
                    out.append("##");
                } else if (pos == state.playerPos()) {
                    out.append(goal ? "@@" : "()");
                } else if (state.boxes().contains(pos)) {
                    out.append(goal ? "{}" : "[]");
                } else {
                    out.append(goal ? ".." : "  ");
                }
            }
            out.append('\n');
        }
        io.print(out.toString());
    }
}
