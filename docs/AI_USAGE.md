# AI 使用与贡献说明

> 本文件**如实**记录项目里 AI 工具的使用情况，以及作者（学生）实际做了什么。
> 课程要求"程序内容必须由作者本人撰写；使用他人或网络公开程序必须注明"，AI 辅助代码同样应当主动说明。
> **按模块的分工总表见 [ATTRIBUTION.md](ATTRIBUTION.md)**；请你在提交前继续按真实情况更新本文状态。

## 1. 当前真实状态（重要）

| 项目 | 实际情况 |
|---|---|
| 选题与需求 | 学生提出"控制台推箱子 + 五子棋 AI、中档难度、只做控制台"，其余细节由 AI 协助细化 |
| 源码初版 | 除本人亲手编写的 `core/ProjectInfo.java`（标记 B）外，其余 49 个 Java 文件由 **AI 编程助手（DeepSeek）生成**（标记 C） |
| 文档初版 | 由 AI 起草（README、设计、算法、测试、实施日志、参考文献） |
| 学生已完成 | 明确选题与约束、确认功能范围、试玩验收、发现并反馈 H8 坐标 bug、决定更名与署名、**亲手编写 `core/ProjectInfo.java` 与 `ProjectInfoTest`**、执行构建与上传 |
| 学生待完成 | **逐文件通读、亲手修改/重写、跑通测试、能口头解释**（见第 4 节） |
| 网络/开源代码 | **未复制**任何网络或开源项目的代码；参考文献只用于理论背景，正文中没有搬运代码 |
| 第三方依赖 | 无（只用 JDK 标准库） |

**结论**：代码主体是"AI 生成初版、本人审核测试"，其中 `core/ProjectInfo.java` 由本人亲手编写并标记为 `B`。
任课教师允许使用 AI 与网络教程，因此本项目按 [ATTRIBUTION.md](ATTRIBUTION.md) 如实标明分工；
如果换到"完全禁止 AI"的课程，需按第 4 节重写核心代码后再提交。

## 2. 标注分级

| 标记 | 含义 | 答辩要求 |
|---|---|---|
| `A` 本人独立编写 | 没有用 AI/网络代码，自己设计并实现 | 能解释每一行 |
| `B` AI 辅助 | AI 给初稿，本人读懂、修改、测试过 | 能解释主要逻辑与修改点 |
| `C` AI 生成（未审） | 能运行，但本人尚未逐行理解 | 不建议提交 |
| `D` 参考网络/开源 | 复制或改写了他人的代码 | 必须注明来源与许可证 |
| `X` 直接提交他人成果 | — | 不要做 |

## 3. 逐文件状态（当前 = 初版来源）

> 现状：`core/ProjectInfo.java` 已是 **B（本人编写，AI 讲解）**；其余源码为 `C`。目标：简单文件由你亲手重写后改 `A`，核心算法文件读懂并修改后改 `B`。
>
> 另外：**每个 `.java` 文件头部都已经加了一行贡献说明**（`贡献说明：本文件初版由 AI 编程助手生成……`）。
> 你亲手重写某个文件后，把那一行改成：`贡献说明：本文件由本人独立编写（2026-12-xx），未使用 AI 生成代码。`

| 文件 | 当前 | 建议目标 |
|---|---|---|
| `cli/Main.java` | C | A（很短，建议重写） |
| `cli/MainMenu.java` | C | B |
| `cli/HelpText.java` | C | **A（文本类，建议自己写）** |
| **`core/ProjectInfo.java`** | **B（本人编写）** | 已达成 |
| `core/Ansi.java` | C | B |
| `core/ConsoleIO.java` | C | B |
| `core/Direction.java` | C | **A（枚举，建议重写）** |
| `core/DurationText.java` | C | **A（工具方法，建议重写）** |
| `core/GameRecord.java` | C | **A（简单数据类）** |
| `core/Json.java` | C | C→B（较难，读懂即可） |
| `core/RecordStore.java` | C | B |
| `core/StatsService.java` | C | B |
| `core/TextAlign.java` | C | B |
| `sokoban/Tile.java` | C | **A（枚举）** |
| `sokoban/Level.java` | C | B |
| `sokoban/LevelFormatException.java` | C | **A（异常类）** |
| `sokoban/LevelParser.java` | C | B |
| `sokoban/LevelLibrary.java` | C | B |
| `sokoban/MoveResult.java` | C | **A（简单结果类）** |
| `sokoban/SokobanState.java` | C | C→B（核心，重点读懂） |
| `sokoban/SokobanSolver.java` | C | C→B（核心，重点读懂） |
| `sokoban/SolveResult.java` | C | B |
| `sokoban/SokobanSolutions.java` | C | B |
| `sokoban/SokobanGame.java` | C | B |
| `sokoban/SokobanConsole.java` | C | B |
| `gomoku/Stone.java` | C | **A（枚举）** |
| `gomoku/Move.java` | C | **A（简单数据类）** |
| `gomoku/CoordinateParser.java` | C | **A（简单解析类，建议重写）** |
| `gomoku/Zobrist.java` | C | B |
| `gomoku/Board.java` | C | B |
| `gomoku/GomokuJudge.java` | C | **A（规则简单，建议重写）** |
| `gomoku/PatternCounter.java` | C | B |
| `gomoku/Evaluator.java` | C | B |
| `gomoku/AiLevel.java` | C | **A（枚举）** |
| `gomoku/AlphaBetaAi.java` | C | C→B（核心，重点读懂） |
| `gomoku/GomokuGame.java` | C | B |
| `gomoku/GomokuConsole.java` | C | B |
| `test/Test.java`、`Assert.java`、`TestRunner.java` | C | B |
| **`test/ProjectInfoTest.java`** | **B（本人编写）** | 已达成 |
| 构建脚本、关卡、`.sol` | C | B（至少能解释） |

## 4. 如何把它变成"你自己的项目"（推荐路线）

### 第 1 步：先跑起来（30 分钟）

```powershell
cd D:\deepseek\java-game-collection
build.bat test     # 应该看到 61/61 通过
build.bat run      # 玩一局推箱子、一局五子棋
```

### 第 2 步：重写"简单文件"（1~2 天，约 600 行）

按 [CODE_GUIDE.md](CODE_GUIDE.md) 的顺序阅读后，**不看原代码、自己重写**下面这些文件：

1. `core/Direction.java`、`core/DurationText.java`、`core/TextAlign.java`
2. `sokoban/Tile.java`、`sokoban/LevelFormatException.java`、`sokoban/MoveResult.java`
3. `gomoku/Stone.java`、`gomoku/Move.java`、`gomoku/AiLevel.java`
4. `cli/HelpText.java`、`core/GameRecord.java`、`test/Assert.java`

重写一个就运行一次 `build.bat test`，全部通过后在本文表格里把该文件改成 **A**，并在 commit 信息里写明"本人重写 XXX"。
这十几处完成后，你就真正拥有了项目中相当一部分代码。

### 第 3 步：核心文件"读懂 + 修改"（3~5 天）

对 `SokobanState.java`、`SokobanSolver.java`、`AlphaBetaAi.java`、`GomokuJudge.java`、`Board.java`：

- 用 [CODE_GUIDE.md](CODE_GUIDE.md) 的解释对照源码，给每个方法写一行自己的注释；
- 至少做一处小改动（改数值、加校验、改提示文案都可以），跑测试确认没破坏功能；
- 在答辩前能脱稿讲清"输入 → 处理 → 输出"。

完成后状态改为 **B**。

### 第 4 步：更新声明与提交记录

- 更新本文件第 3 节的状态列；
- README 第 10 节的"原创性声明"同步改为你的真实贡献；
- 用分阶段 commit 记录过程（见 [GITHUB_UPLOAD.md](GITHUB_UPLOAD.md)），这比一次提交更像真实开发。

### 如果课程明确禁止 AI

请不要直接提交。两个选择：

1. 先和老师说明情况，询问是否接受"AI 辅助 + 本人说明"；
2. 把本项目当作"参考实现"，按照 [CODE_GUIDE.md](CODE_GUIDE.md) 从零重写一遍（约 2~3 周），重写过程中不要复制原代码。

## 5. 答辩自查清单

- [ ] 能在 2 分钟内讲清推箱子一局的数据流（`Main → MainMenu → SokobanConsole → SokobanGame → SokobanState`）
- [ ] 能解释 BFS 为什么能保证"最短解"、状态去重为什么必要、角落死锁怎么剪枝
- [ ] 能解释五子棋 AI 的"候选点 → 排序 → α-β → 评估"流程，以及为什么困难难度更强
- [ ] 能解释置换表存什么、为什么不缓存剪枝边界值
- [ ] 能解释 `data/records.json` 的读写与损坏恢复
- [ ] 能现场改一个小功能（改提示文案、加一关、调 AI 难度）并跑通测试
- [ ] 能说出每一行代码对应的课程知识点（集合、文件 I/O、异常、枚举、递归、搜索算法）

## 6. 提交前检查

- [ ] 本文件表格已按真实情况更新（不要留下与事实不符的 `A`）
- [ ] README 的原创性声明与本文一致
- [ ] 没有 `out/`、`dist/`、`data/` 进入仓库
- [ ] 若使用了他人的代码片段，已加 `D` 标记并注明来源与许可证
