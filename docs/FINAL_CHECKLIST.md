# 最终验收清单（提交版）

> 本文件用于课程最终提交前的自检，记录项目信息、构建方式、验收结果与提交说明。

## 1. 项目信息

| 项目 | 内容 |
|---|---|
| 项目名称 | 推箱子与五子棋（Sokoban & Gomoku） |
| 作者 | 순위에신（学号 24215790） |
| 课程 | 2026 学年第二学期 Java 编程期末项目 |
| 仓库地址 | <https://github.com/Sunyx-cmd/java-game-collection> |
| 当前版本 | v1.0.0 |
| 完成日期 | 2026-12-08 |
| 技术栈 | Java 11 语法兼容 / JDK 17 实测；零第三方依赖 |
| 许可证 | MIT |

## 2. 构建与运行（评审可直接照做）

环境要求：JDK 11 或更高（推荐 JDK 17），无需 Maven/Gradle/JUnit，无需联网。

Windows PowerShell：

```powershell
cd java-game-collection
.\build.bat test      # 编译并运行全部单元测试（61 个）
.\build.bat run       # 启动游戏
.\build.bat package   # 测试 + 打包 dist/java-game-collection.jar
```

macOS / Linux：

```bash
cd java-game-collection
./build.sh test
./build.sh run
./build.sh package
```

游戏操作：启动后输入名字 → `1` 推箱子 / `2` 五子棋 / `3` 成绩统计 / `4` 说明 / `0` 退出。

## 3. 验收结果

| 验收项 | 结果 |
|---|---|
| 单元测试 | **61/61 通过**（约 1.2 秒） |
| 推箱子关卡 | 8 个原创关卡，全部可解；BFS 最短解已预计算（`.sol`） |
| 五子棋 AI | 三档难度（简单/普通/困难），困难难度迭代加深至 6 层 |
| 端到端实测 | 主菜单、推箱子通关、五子棋人机/观战、成绩统计均正常，退出码 0 |
| GitHub Actions | Linux + Windows 双平台自动构建通过 |
| 截图 | `docs/images/` 下 6 张截图均为真实运行输出渲染 |
| 协作规范 | 分阶段提交记录完整；AI 与本人分工见 `docs/ATTRIBUTION.md` |

## 4. 功能清单

- [x] 推箱子：选关、移动、推箱、撤销、重开、`hint` 提示、死局提醒、通关结算
- [x] 推箱子：8 个原创关卡 + 每关预计算最短解
- [x] 五子棋：15×15 棋盘、坐标输入（`8 8` / `H8`）、悔棋、重开
- [x] 五子棋：三档 AI（贪心 / 2 层 α-β / 迭代加深至 6 层）
- [x] 五子棋：AI 观战模式
- [x] 成绩统计：`data/records.json` 持久化、损坏自动恢复、统计报表
- [x] 命令行参数：`--no-color`、`--data-dir=`、`--version`、`--help`
- [x] 双平台构建脚本与 GitHub Actions CI
- [x] 文档：README、设计、算法、测试、实施日志、参考文献、AI 分工、代码导读

## 5. AI 使用与本人分工（课程要求）

- 本人亲手编写：`src/main/java/com/sunyxc/games/core/ProjectInfo.java`、`src/test/java/com/sunyxc/games/test/ProjectInfoTest.java`
- 本人完成：选题、需求、试玩验收、发现并反馈 `H8` 坐标 bug、决定项目更名与署名、审核文档、执行构建与上传
- AI 生成初版、本人审核测试：其余 Java 源码、关卡、测试、文档
- 网络资料：仅参考算法理论，未复制代码
- 完整分工表：`docs/ATTRIBUTION.md`；逐文件状态：`docs/AI_USAGE.md`

## 6. 提交说明

本项目最终以 **GitHub 仓库地址**提交：

<https://github.com/Sunyx-cmd/java-game-collection>

仓库包含：完整源码、8 个关卡与预计算解、61 个单元测试、6 张真实运行截图、课程要求的全部文档（主题理由/相关研究/设计/实现/运行结果/结果分析/参考文献/源码注释/附加材料），以及 AI 使用与本人分工说明。

## 7. 已知限制

- 纯控制台界面，无图形界面与联网功能；
- 推箱子 BFS 面向小规模关卡（≤ 3 箱），更大关卡需改用推箱 BFS/A*；
- 五子棋 AI 为教学级 α-β 实现，棋力有限；
- 未实现连珠禁手规则。
