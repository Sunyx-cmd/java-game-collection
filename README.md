# 推箱子与五子棋

**Sokoban & Gomoku** —— Java 编程期末项目 · 纯 JDK · 零第三方依赖 · 控制台双游戏

| 项目 | 内容 | 项目 | 内容 |
|---|---|---|---|
| 仓库名 | `java-game-collection` | 项目形态 | 单一 `main` 入口的控制台应用 |
| 中文名 | 推箱子与五子棋 | 课程 | 2026 学年第二学期 Java 编程 |
| 技术栈 | Java 11 语法兼容 / JDK 17 实测 | 依赖 | 仅 JDK 标准库（无 Maven/Gradle/JUnit） |
| 游戏 | 推箱子 Sokoban + 五子棋 Gomoku AI | 构建 | `javac` + 自研 `TestRunner` + 双平台脚本 |
| 作者 | 순위에신（学号 24215790） | 许可 | [MIT License](LICENSE) |

> 一个 Java 进程里装下两个经典游戏：推箱子用 **BFS 求最短解**，五子棋用 **Minimax + α-β 剪枝 + 迭代加深 + 置换表** 实现可调难度的 AI。
> 项目重点不在"能玩"，而在**把课程学到的面向对象、集合、文件 I/O、异常处理、递归与算法分析，落到一个结构清晰、可测试、可交付的工程里**。

## 特性一览

- **推箱子**：内置 8 关原创关卡，选关界面显示每关 BFS 预计算最短步数；支持移动、撤销、重开、`hint` 提示；自动检测"箱子被推进角落"死局并提醒。
- **五子棋**：15×15 标准棋盘，人机对战三档难度（简单 / 普通 / 困难），还可观看 AI 互相对局；支持悔棋、重开；坐标既可直接输入 `8 8`，也可输入 `H8`。
- **AI 算法**：邻域候选点裁剪 + 棋型排序 + α-β 剪枝 + 迭代加深 + Zobrist 置换表；一步成五必下，对手一步成五必堵。
- **成绩统计**：每局结果写入 `data/records.json`，可查看总场次、各游戏胜负、胜率、平均步数、最近 5 局。
- **零依赖**：JSON 解析器、测试框架、构建脚本全部自研；`javac` 直接编译，不联网、不装工具即可运行。
- **可脚本化**：输入 EOF 安全退出、输出重定向时自动关闭 ANSI 颜色，便于自动化测试与截图。
- **双平台构建**：Windows 用 `build.ps1`，macOS/Linux 用 `build.sh`，命令一一对应。
- **文档完备**：设计、算法、测试、实施日志、参考文献均在 [`docs/`](docs/) 下，截图见 [`docs/images/`](docs/images/)。

## 目录

- [课程要求对照](#课程要求对照)
- [1. 项目主题与选择理由](#1-项目主题与选择理由)
- [2. 相关研究](#2-相关研究)
- [3. 程序设计](#3-程序设计)
- [4. 实现](#4-实现)
- [5. 程序运行与结果](#5-程序运行与结果)
- [6. 结果分析与讨论](#6-结果分析与讨论)
- [7. 参考文献](#7-参考文献)
- [8. 源代码结构与注释规范](#8-源代码结构与注释规范)
- [9. 附加材料](#9-附加材料)
- [10. 原创性与引用声明](#10-原创性与引用声明)
- [English Summary](#english-summary)

## 课程要求对照

| 课程要求 | 对应章节 | 交付物 |
|---|---|---|
| 1. 项目主题与选择理由 | [第 1 节](#1-项目主题与选择理由) | 本文 |
| 2. 相关研究 | [第 2 节](#2-相关研究) | 本文 + [docs/REFERENCES.md](docs/REFERENCES.md) |
| 3. 程序设计（架构、类图、数据结构、模块划分） | [第 3 节](#3-程序设计) | 本文 + [docs/DESIGN.md](docs/DESIGN.md) |
| 4. 实现（关键技术、代码片段、设计模式） | [第 4 节](#4-实现) | 本文 + 源码 |
| 5. 程序运行与结果（命令、真实输出、截图） | [第 5 节](#5-程序运行与结果) | 本文 + [docs/images/](docs/images/) |
| 6. 结果分析与讨论（正确性、性能、局限、改进） | [第 6 节](#6-结果分析与讨论) | 本文 + [docs/TESTING.md](docs/TESTING.md) |
| 7. 参考文献 | [第 7 节](#7-参考文献) | [docs/REFERENCES.md](docs/REFERENCES.md) |
| 8. 源代码与注释说明 | [第 8 节](#8-源代码结构与注释规范) | 源码 + 本文 |
| 9. 附加材料 | [第 9 节](#9-附加材料) | `docs/` 全部文档 |
| 10. 原创性与引用声明 | [第 10 节](#10-原创性与引用声明) | 本文 + [LICENSE](LICENSE) |

## 1. 项目主题与选择理由

### 1.1 项目主题

`推箱子与五子棋` 是一个**纯控制台**的 Java 小游戏集合，包含两个子游戏：

1. **推箱子（Sokoban）**：在网格地图上推动箱子到目标点。玩家只能推、不能拉，箱子被推到墙角或箱堆里就可能形成死局。
2. **五子棋（Gomoku）**：15×15 棋盘，黑白轮流落子，先连成五子者获胜；提供人机对战与 AI 观战。

两个游戏共享一套公共层：控制台 I/O、方向定义、成绩记录与统计，因此它们不是两个孤立的小练习，而是一个**有统一入口、统一数据、统一错误处理**的完整项目。

### 1.2 为什么选择"推箱子 + 五子棋"

选择这两个题材，核心考虑是"**课程知识覆盖 + 算法深度 + 工程可控性**"三者的平衡：

| 考虑 | 推箱子 | 五子棋 |
|---|---|---|
| 算法类型 | 单智能体状态空间搜索（BFS） | 双人对抗搜索（Minimax / α-β） |
| 可验证性 | 最短解可回放、可逐步断言 | 可构造"一步成五""必须堵"等确定性局面 |
| 数据结构 | 不可变状态、集合、哈希去重、队列 | 二维数组、博弈树、置换表、哈希 |
| 规则复杂度 | 规则少，但状态空间大（PSPACE-complete） | 规则少，但分支因子大、需要评估函数 |
| 控制台友好度 | 字符地图可读性强 | 15×15 棋盘可完整显示 |

具体理由：

1. **两类搜索互补，覆盖课程核心算法**。推箱子是"无权图最短路 + 去重 + 剪枝"，五子棋是"博弈树 + 极大极小 + α-β"，正好对应数据结构与算法课程中图搜索和递归回溯两条主线。只做一个游戏，算法面会偏窄。
2. **规则简单、结果可判定，适合做正确性验证**。推箱子的 BFS 解可以逐步回放验证；五子棋的"必杀/必堵"可以人工构造断言。相比"画面好看但难验证"的题材，这两个游戏更能体现工程测试能力。
3. **纯控制台，聚焦程序结构本身**。没有图形库、没有框架，所有复杂度都落在"如何分层、如何设计状态、如何写测试"上，符合期末项目考察 Java 语言与工程能力的目标。
4. **规模可控，可在课程周期内做扎实**。不联网、不建数据库、不做复杂框架；把时间投入算法正确性、异常处理、文档与测试，而不是堆功能。
5. **有真实可查的算法背景**。推箱子的计算复杂度、Sokoban 领域知识、α-β 剪枝、五子棋搜索、Zobrist 哈希都有经典文献，便于撰写"相关研究"并说明本项目与已有工作的关系（见[第 2 节](#2-相关研究)与 [docs/REFERENCES.md](docs/REFERENCES.md)）。

### 1.3 与 Java 课程知识点的对应

| 课程知识点 | 项目中的落点 |
|---|---|
| 类、对象、封装、继承、多态 | 分层包结构；枚举与值对象；`LevelFormatException` 继承受检异常 |
| 枚举 | `Direction`、`Tile`、`Stone`、`AiLevel`、`SolveResult.Status` |
| 集合框架 | `List`/`Set`/`Map`/`Deque`/`ArrayDeque`/`HashMap`/`LinkedHashMap`；不可变集合 |
| 泛型与接口 | `RecordStore` 记录列表、`Json` 的 `Map<String,Object>`、候选点排序的 `List.sort` 比较器 Lambda |
| 异常处理 | 受检异常 `LevelFormatException`；对 EOF、非法输入、损坏 JSON、写盘失败的失败路径 |
| 文件 I/O 与 NIO | classpath 资源加载（`getResourceAsStream`）、`Files`/`Path` 读写、临时文件原子替换 |
| 字符串与正则 | 关卡文本解析、命令解析、坐标解析、JSON 转义 |
| 递归与回溯 | 五子棋 Minimax 递归、落子/撤销回溯 |
| 算法与复杂度 | BFS 最优性、状态编码与去重、角落死锁剪枝、α-β 复杂度 |
| 注解与反射 | 自研 `TestRunner` 通过 `@Test` 注解 + 反射收集测试方法 |
| 时间与日期 | `java.time.LocalDateTime` 生成记录时间戳、统计展示 |
| 编码规范与文档 | 全量 Javadoc、中文注释解释"为什么"、README/设计/算法文档 |

## 2. 相关研究

本项目的两个算法核心都有成熟的理论背景。以下按主题综述，编号与 [docs/REFERENCES.md](docs/REFERENCES.md) 一致。

### 2.1 推箱子求解：从复杂度到搜索

推箱子看起来像"小游戏"，但一般化后的判定问题是 **PSPACE-complete** 的 [4]：不存在已知的多项式时间算法能对任意关卡判断是否有解，这意味着**不能指望一个通用高效算法**，只能针对小规模关卡做精确搜索，或者用启发式方法求"大概率可行"的解。

针对单智能体搜索，Junghanns 与 Schaeffer 系统研究了如何把推箱子的领域知识融入通用搜索：死锁识别、宏动作、推箱顺序约束等都能显著降低搜索量 [5]。这给本项目的直接启示是：**BFS 本身不难，难点在剪枝**——如果一个箱子被推进非目标角落，状态就永久不可解，可以立即丢弃。

在通用图搜索方面，《算法导论》给出了 BFS 的层序扩展与最短路径最优性证明 [1]；A* 通过可采纳的启发式函数在加权图上求最优解 [2]；迭代加深与 IDA* 则在空间受限时用"逐层加深"换取深度线性空间 [3][10]。本项目对推箱子选择 BFS 而非 A*，原因是关卡规模小（箱子数少）、移动边权相同，BFS 实现简单且最优性可严格论证；A* 与 IDA* 作为未来处理更大关卡的改进方向。

### 2.2 五子棋 AI：博弈树与模式评估

五子棋是双人、完全信息、零和、确定性的回合制游戏，天然适合用**博弈树搜索**求解。经典教材系统讲解了 Minimax、α-β 剪枝、评估函数与时间预算 [6]；Knuth 与 Moore 对 α-β 剪枝做了严格分析，证明"无论走法顺序如何，α-β 的根值都与完整 Minimax 相同"，并给出最佳情况下约 `O(b^(d/2))` 的复杂度界 [7]。

五子棋/连珠本身也已被深入研究：Allis 的博士论文系统讨论了威胁空间搜索与棋型概念，并给出了五子棋先手必胜的求解结果 [8]。这说明"五子棋的完美解"早已存在，本项目并不追求击败职业棋手，而是实现一个**教学级、可解释、可测试**的 α-β AI：用棋型评估 + 候选点排序 + 迭代加深，在有限时间内给出合理走法。

在工程优化上：

- **Zobrist 哈希** [9] 用随机数异或维护局面哈希，落子/撤销只需一次异或即可增量更新，是置换表的标准做法；
- **节点排序**对搜索效率影响巨大 [10]，本项目按"己方进攻分 × 2 + 对手防守分"对候选点排序，好棋先搜，提高 α-β 剪枝率；
- **候选点邻域裁剪**把每层分支从 225 个空点压缩到十几个，是让深度 6 搜索在秒级内完成的关键。

### 2.3 本项目的定位与取舍

| 主题 | 已有工作 | 本项目 |
|---|---|---|
| 推箱子 | PSPACE-complete [4]；领域知识搜索 [5] | 小关卡 BFS 精确最短解 + 角落死锁剪枝 + 状态上限保护 |
| 五子棋 | 已被严格求解 [8]；α-β 理论成熟 [6][7] | 15×15、深度 2/4、迭代加深 + 置换表 + 棋型排序 |
| 数据结构 | 通用算法教材 [1][2][3] | 不可变状态、紧凑状态编码、Zobrist 置换表 |
| 工程实现 | 各类开源实现 | 零依赖、自研 JSON/TestRunner、中文控制台、完整文档 |

本项目的目标不是复现论文中的最强求解器，而是**在课程规模内把经典算法实现正确、解释清楚、测试充分**。这也是选择 BFS（而非更复杂的 A*/IDA*）与深度 6 α-β（而非 MCTS）的原因：它们足够体现算法思想，又能在几十行核心代码内保持可读与可验证。

## 3. 程序设计

### 3.1 分层架构

```
┌───────────────────────────────────────────────────────────────┐
│ cli 入口层                                                    │
│   Main（装配） ──► MainMenu（主菜单） ──► HelpText（说明）      │
└──────────────────────┬───────────────────────┬────────────────┘
                       │                       │
       ┌───────────────▼─────────────┐  ┌──────▼─────────────────┐
       │ sokoban 推箱子               │  │ gomoku 五子棋           │
       │  SokobanConsole  关卡菜单    │  │  GomokuConsole  难度菜单 │
       │  SokobanGame     对局流程    │  │  GomokuGame     对局流程 │
       │  SokobanSolver    BFS 求解   │  │  AlphaBetaAi    α-β 搜索 │
       │  SokobanState     不可变状态 │  │  Evaluator/Pattern      │
       │  Level/Parser/Library        │  │  Board/Judge/Move       │
       │  MoveResult/SolveResult      │  │  Stone/AiLevel/Zobrist  │
       └───────────────┬─────────────┘  └──────┬─────────────────┘
                       │                       │
                       └──────────┬────────────┘
                    ┌─────────────▼─────────────┐
                    │ core 公共层                │
                    │  ConsoleIO / Ansi（I/O）  │
                    │  Direction（四方向）       │
                    │  GameRecord / RecordStore  │
                    │  StatsService / Json       │
                    └─────────────┬─────────────┘
                                  │
                    ┌─────────────▼─────────────┐
                    │ JDK 标准库（java.util /    │
                    │ java.io / java.nio /      │
                    │ java.time / java.util.regex）│
                    └───────────────────────────┘
```

**依赖规则**：`cli → {sokoban, gomoku} → core → JDK`，单向依赖、无环；`sokoban` 与 `gomoku` 互不依赖；算法类（`SokobanSolver`、`AlphaBetaAi`、`Evaluator`、`GomokuJudge`）不接触控制台，可独立单元测试。

### 3.2 类图

```mermaid
classDiagram
    direction TB

    class Main { +main(String[] args) void }
    class MainMenu { +run() void }
    class HelpText { +print(ConsoleIO io) void }

    class ConsoleIO {
        +print(String text) void
        +println(String text) void
        +printf(String format, Object... args) void
        +readLine() String
        +readCommand(String prompt) String
    }
    class Ansi {
        +isEnabled() boolean
        +paint(String style, String text) String
    }
    class RecordStore {
        +add(GameRecord record) void
        +records() List~GameRecord~
        +loadWarning() String
    }
    class StatsService { +printReport(ConsoleIO io) void }
    class GameRecord
    class Json { +toJson(Object value) String; +parseObject(String text) Map }

    class SokobanConsole { +run() void }
    class SokobanGame { +play(Level level, int number, List~Direction~ solution) void }
    class SokobanState {
        +move(Direction direction) MoveResult
        +isSolved() boolean
        +key() String
        +hasCornerDeadlock() boolean
    }
    class MoveResult
    class SokobanSolver {
        +solve(Level level) SolveResult
        +solve(SokobanState start, int stateLimit, long timeLimitMs) SolveResult
    }
    class SolveResult {
        +status() Status
        +moves() List~Direction~
        +visitedStates() int
        +elapsedMs() long
    }
    class Level { +width() int; +height() int; +tileAt(int row, int col) Tile }
    class LevelParser { +parse(String id, String text) Level }
    class LevelLibrary { +loadDefault() LevelLibrary; +size() int; +get(int index) Level }
    class SokobanSolutions { +load(String levelId) List~Direction~ }

    class GomokuConsole { +run() void }
    class GomokuGame {
        +playHumanVsAi(AiLevel level) void
        +playAiVsAi(AiLevel black, AiLevel white) void
    }
    class Board {
        +place(int row, int col, Stone stone) void
        +remove(int row, int col) void
        +zobristKey() long
        +hasNeighbor(int row, int col, int radius) boolean
    }
    class GomokuJudge { +isWinningMove(Board board, int row, int col) boolean }
    class CoordinateParser { +parse(String input, int size) int[] }
    class AlphaBetaAi {
        +chooseMove(Board board, Stone me) Move
        +generateCandidates(Board board, Stone toMove, int limit) List~Move~
    }
    class AiLevel {
        <<enumeration>>
        EASY
        NORMAL
        HARD
    }
    class Evaluator { +score(Board board, Stone me) int }
    class PatternCounter { +pointScore(Board board, int row, int col, Stone stone) int }
    class Zobrist { +value(Stone stone, int row, int col) long }
    class Move
    class Stone {
        <<enumeration>>
        BLACK
        WHITE
        EMPTY
    }

    Main --> MainMenu
    Main --> ConsoleIO
    Main --> RecordStore
    MainMenu --> SokobanConsole
    MainMenu --> GomokuConsole
    MainMenu --> StatsService
    MainMenu --> HelpText
    SokobanConsole --> SokobanGame
    SokobanConsole --> LevelLibrary
    SokobanConsole --> SokobanSolutions
    SokobanGame --> SokobanState
    SokobanGame --> SokobanSolver
    SokobanGame --> RecordStore
    SokobanSolver --> SokobanState
    SokobanSolver --> SolveResult
    SokobanState --> MoveResult
    LevelLibrary --> LevelParser
    LevelParser ..> Level
    GomokuConsole --> GomokuGame
    GomokuGame --> Board
    GomokuGame --> AlphaBetaAi
    GomokuGame --> GomokuJudge
    GomokuGame --> CoordinateParser
    GomokuGame --> RecordStore
    AlphaBetaAi --> Evaluator
    AlphaBetaAi --> PatternCounter
    AlphaBetaAi --> AiLevel
    AlphaBetaAi --> Move
    Board --> Stone
    Board --> Zobrist
    RecordStore --> GameRecord
    RecordStore --> Json
    StatsService --> RecordStore
```

> 更完整的类图、时序图与错误处理设计见 [docs/DESIGN.md](docs/DESIGN.md)。

### 3.3 模块职责

| 包 | 类 | 职责 |
|---|---|---|
| `com.sunyxc.games.cli` | `Main` | 解析命令行参数，装配 `ConsoleIO`、`RecordStore`、`LevelLibrary`，启动主菜单 |
| | `MainMenu` | 主循环：推箱子 / 五子棋 / 成绩统计 / 游戏说明 / 退出；处理非法输入与 EOF |
| | `HelpText` | 集中维护游戏说明文本，保证菜单与 README 一致 |
| `com.sunyxc.games.core` | `ConsoleIO` | 统一控制台 I/O；EOF 安全；脚本输入可用 `-Dsunyxc.echo=true` 回显 |
| | `Ansi` | ANSI 颜色常量与自动开关（重定向/CI 自动关闭） |
| | `Direction` | 四方向枚举：`dx/dy`、WASD 与方向键映射、反向 |
| | `GameRecord` | 单局记录值对象：游戏、结果、步数、耗时、时间戳 |
| | `RecordStore` | `data/records.json` 读写；原子写入；损坏文件备份重建 |
| | `StatsService` | 汇总报表：场次、胜率、通关、平均步数、最近 5 局 |
| | `Json` | 手写 JSON 序列化/反序列化（对象/数组/字符串/数字/布尔/null） |
| | `DurationText` | 时长格式化：小于 1 秒显示毫秒，否则显示秒（实现补充类） |
| | `TextAlign` | 中英混排按显示宽度补齐，避免终端表格错位（实现补充类） |
| `com.sunyxc.games.sokoban` | `Tile` | 地形枚举：墙 / 地板 / 目标点 |
| | `Level` | 不可变关卡：地形、初始玩家与箱子、目标数；一维位置编码 |
| | `LevelParser` | 解析 `.sok` 文本，校验唯一玩家、箱数=目标数、合法字符 |
| | `LevelFormatException` | 受检异常：关卡格式错误 |
| | `LevelLibrary` | 按 `index.txt` 顺序从 classpath/目录加载关卡 |
| | `SokobanSolutions` | 读取/生成 `.sol` 预计算最短解 |
| | `SokobanState` | 不可变状态：`move` 返回结果、`key` 编码、角落死锁检测 |
| | `MoveResult` | 移动结果：新状态、是否移动、是否推箱、是否被挡 |
| | `SokobanSolver` | BFS 求解：状态去重、角落死锁剪枝、状态/时间上限 |
| | `SolveResult` | 求解结果：状态枚举（有解/无解/超限）、解序列、访问数、耗时 |
| | `SokobanGame` | 单局流程：渲染、命令、撤销、重开、提示、结算 |
| | `SokobanConsole` | 关卡列表与选择 |
| `com.sunyxc.games.gomoku` | `Stone` | 棋子枚举：黑 / 白 / 空 |
| | `Move` | 一步落子：坐标 + 棋色；`H8` 坐标显示 |
| | `Board` | 15×15 可变棋盘：落子/撤销、Zobrist 增量哈希、邻居查询 |
| | `GomokuJudge` | 从最后一手沿四方向判五连；整盘扫描（测试用） |
| | `Evaluator` | 叶子局面评估：五格窗口权重，己方分 − 对手分 × 1.0 |
| | `PatternCounter` | 单点棋型分：连续长度 + 开放端数，用于候选排序 |
| | `Zobrist` | 固定种子的 64 位随机数表 |
| | `AiLevel` | 难度枚举：深度、时间预算、根/内部候选上限 |
| | `AlphaBetaAi` | Minimax + α-β + 迭代加深 + 置换表；必杀/必堵检查 |
| | `GomokuGame` | 单局流程：玩家落子、AI 思考、悔棋、重开、结算 |
| | `GomokuConsole` | 难度菜单与 AI 观战 |

### 3.4 关键数据结构选型

| 数据 | 选型 | 理由 |
|---|---|---|
| 关卡地形 | `Tile[][]` 二维枚举矩阵 | 枚举类型安全；`tileAt` 统一把越界当墙，移动逻辑无需到处判边界 |
| 位置表示 | 一维编码 `pos = row * width + col` | 可直接放进 `Set<Integer>` / `Map`；也是状态编码和 Zobrist 的基础 |
| 箱子集合 | `Set<Integer>`（构造时不可变） | 判重/去重高频；一维编码比坐标对象更省内存 |
| BFS 队列 | `ArrayDeque` 作为 FIFO | 比 `LinkedList` 常数更小，JDK 推荐用作队列/栈 |
| 已访问集合 | `HashMap<String, String>`（状态键 → 父键） | 一张表同时完成去重与解路径回溯，避免两套结构 |
| 五子棋棋盘 | `Stone[15][15]` 可变数组 | 搜索中反复落子/撤子，可变 + 回溯比每层复制更省 GC |
| 棋谱历史 | `Deque<Move>` | 栈式悔棋；一次可退两手 |
| 置换表 | `HashMap<Long, Entry>`（Zobrist 键） | 64 位键节省内存；增量哈希 O(1) 更新；容量上限防膨胀 |
| 成绩记录 | `List<GameRecord>`（追加） | 只追加、顺序读取；统计时一次遍历 |
| JSON | 手写递归下降解析器 | 零依赖；只需要 JSON 子集，约 200 行即可覆盖并便于测试 |

### 3.5 设计思想

- **不可变值对象**：`SokobanState`、`GameRecord`、`Move`、`Level` 不可变，便于做 BFS 访问键、历史快照与测试断言。
- **门面（Facade）**：`ConsoleIO` 把 `System.in/out`、EOF、回显、大小写统一收口，游戏类不直接碰流。
- **策略参数化**：`AiLevel` 把难度抽象成"深度 + 时间预算 + 候选上限"的参数组，而不是写三个 AI 类。
- **工具类**：`LevelParser`、`SokobanSolver`、`Json`、`Evaluator`、`GomokuJudge` 等私有构造 + 静态方法，无状态、易测试。
- **受检异常用于可恢复的格式错误**：`LevelFormatException` 强制调用方处理非法关卡；而 AI 搜索超时用内部异常快速回卷，不暴露给用户。
- **分层与依赖倒置**：算法类不依赖控制台；持久化集中到 `RecordStore`，未来换存储格式不影响游戏逻辑。分层、门面与参数化策略的取舍参考了经典设计模式著作 [12]。

## 4. 实现

本节选取几处关键实现，代码片段来自 `src/main/java` 真实源码（为控制篇幅做了删减，完整实现见对应文件）。

### 4.1 不可变状态与"移动结果"

推箱子的状态由"玩家位置 + 箱子集合 + 步数/推动次数"组成。所有移动都在**新状态**上表达，原状态保持不变，避免撤销与 BFS 去重被共享引用破坏：

```java
public MoveResult move(Direction direction) {
    int nextRow = row() + direction.dy();
    int nextCol = col() + direction.dx();
    if (level.tileAt(nextRow, nextCol).isWall()) {
        return MoveResult.blocked(this);
    }
    int nextPos = level.posOf(nextRow, nextCol);
    if (boxes.contains(nextPos)) {
        int boxTarget = level.posOf(nextRow + direction.dy(),
                                    nextCol + direction.dx());
        if (level.tileAt(boxTarget).isWall() || boxes.contains(boxTarget)) {
            return MoveResult.blocked(this);
        }
        Set<Integer> nextBoxes = new HashSet<>(boxes);
        nextBoxes.remove(nextPos);
        nextBoxes.add(boxTarget);
        return MoveResult.moved(new SokobanState(level, nextPos, nextBoxes,
                moves + 1, pushes + 1), true);
    }
    return MoveResult.moved(new SokobanState(level, nextPos, boxes,
            moves + 1, pushes), false);
}
```

要点：`MoveResult` 同时回答"是否移动、是否推箱、新状态是什么"，调用方不需要先判断再移动；非法移动返回原状态，历史栈只需保存旧状态引用即可实现撤销。

### 4.2 紧凑状态编码与 BFS 去重

BFS 的性能取决于"判重"是否快。这里没有把整个状态对象塞进 `HashSet`，而是用固定长度的字符序列做键：

```java
public String key() {
    int[] sorted = new int[boxes.size()];
    int index = 0;
    for (int box : boxes) {
        sorted[index++] = box;
    }
    Arrays.sort(sorted);
    StringBuilder builder = new StringBuilder(sorted.length + 1);
    builder.append((char) playerPos);
    for (int box : sorted) {
        builder.append((char) box);
    }
    return builder.toString();
}
```

箱子先排序再编码，保证"同一局面 ⇒ 同一键"；求解器用两张 `HashMap` 分别保存"子键 → 父键"与"子键 → 方向"，命中目标后反向回溯即可得到解序列。

### 4.3 角落死锁剪枝

被推进非目标角落的箱子永远推不出来，这样的状态可直接丢弃：

```java
public boolean isCornerBox(int pos) {
    if (!boxes.contains(pos) || level.isGoal(pos)) {
        return false;
    }
    int row = level.rowOf(pos);
    int col = level.colOf(pos);
    boolean blockedUp = level.tileAt(row - 1, col).isWall();
    boolean blockedDown = level.tileAt(row + 1, col).isWall();
    boolean blockedLeft = level.tileAt(row, col - 1).isWall();
    boolean blockedRight = level.tileAt(row, col + 1).isWall();
    return (blockedUp || blockedDown) && (blockedLeft || blockedRight);
}
```

求解器只在**推动箱子之后**调用 `hasCornerDeadlock()` 检查：普通走动不会改变箱子位置，不会凭空产生死锁，这样能省掉大量无意义检测。

### 4.4 BFS 求解主循环

求解器是静态工具类，支持"整关求解"和"从当前局面求解"两种入口，并带状态数与时间上限：

```java
while (!queue.isEmpty()) {
    if (System.nanoTime() > deadline) {
        return SolveResult.limitReached(visited, elapsedMs(begin));
    }
    SokobanState current = queue.poll();
    visited++;
    if (current.isSolved()) {
        List<Direction> path = reconstruct(current.key(), parentKey, parentDirection);
        return SolveResult.solved(path, visited, elapsedMs(begin));
    }
    for (Direction direction : Direction.values()) {
        MoveResult result = current.move(direction);
        if (!result.isMoved()) {
            continue;
        }
        SokobanState next = result.state();
        if (result.isPushed() && next.hasCornerDeadlock()) {
            continue;
        }
        String key = next.key();
        if (parentKey.containsKey(key)) {
            continue;
        }
        if (parentKey.size() >= stateLimit) {
            return SolveResult.limitReached(visited, elapsedMs(begin));
        }
        parentKey.put(key, current.key());
        parentDirection.put(key, direction);
        queue.add(next);
    }
}
return SolveResult.unsolvable(visited, elapsedMs(begin));
```

`SolveResult` 用 `Status` 区分**有解 / 无解 / 达到上限**三种结局。达到上限时明确返回"没算完"，绝不返回半成品解——这是交互式 `hint` 不卡死、测试可断言的前提。

### 4.5 α-β 搜索、迭代加深与置换表

AI 先做两类确定性检查（一步成五、堵对手成五），再按难度进入贪心或搜索。搜索采用**偶数层迭代加深**，超时抛出内部异常，保留上一层完整结果：

```java
private Move searchBest(Board board, Stone me, List<Move> candidates) {
    transposition.clear();
    deadlineNanos = System.nanoTime() + level.timeBudgetMs() * 1_000_000L;
    Move best = candidates.get(0);
    int maxDepth = Math.min(level.depth(), 8);
    for (int depth = 2; depth <= maxDepth; depth += 2) {
        Move iterationBest;
        try {
            iterationBest = searchRoot(board, me, depth);
        } catch (SearchTimeout timeout) {
            break;                       // 丢弃不完整的一层
        }
        if (iterationBest != null) {
            best = iterationBest;
        }
        if (System.nanoTime() >= deadlineNanos) {
            break;
        }
    }
    return best;
}
```

Minimax 主体用 α-β 窗口剪枝；命中置换表且深度足够时直接复用结果。写表时只接受**严格落在本次搜索原始窗口内**的分值：

```java
boolean maximizing = toMove == me;
long key = board.zobristKey() ^ (maximizing ? SIDE_KEY : 0L);
Entry cached = transposition.get(key);
if (cached != null && cached.depth >= depth) {
    return cached.score;
}
int alphaStart = alpha;
int betaStart = beta;
...
if (alpha >= beta) {
    cutoff = true;
    break;                               // α-β 剪枝
}
if (!cutoff && best > alphaStart && best < betaStart) {
    transposition.put(key, new Entry(depth, best));   // 只缓存精确值
}
```

**为什么要加 `alphaStart/betaStart` 条件**：搜索过程中 `alpha`/`beta` 会被不断收窄，节点返回的 `best` 可能只是"上界"或"下界"而不是精确分值。早期实现只判断 `!cutoff` 就写表，导致边界值被后续搜索当作精确值复用，困难难度因此出现"越深越弱"的现象（见 [docs/IMPLEMENTATION_LOG.md](docs/IMPLEMENTATION_LOG.md) 第 4.4 节）。修正后只有严格落在原始窗口内的精确值才写入置换表，这是修复 AI 强度问题的关键改动之一。

`Board` 在落子/撤销时异或 Zobrist 随机数，`zobristKey()` 始终 O(1) 可得；置换表用"Zobrist 键 + 行棋方随机位"区分极大/极小层，避免不同层的同局局面混用。

### 4.6 候选点生成与棋型排序

15×15 全空点展开分支太大，AI 只考虑**已有棋子周围 2 格**内的空点，并按"己方进攻 × 2 + 对手防守"排序：

```java
int attack = PatternCounter.pointScore(board, row, col, toMove);
int defend = PatternCounter.pointScore(board, row, col, toMove.opposite());
scored.add(new ScoredMove(new Move(row, col, toMove), attack * 2 + defend));
```

`PatternCounter` 用"连续长度 + 开放端数"查表得到棋型分：

```java
public static int patternScore(int length, int openEnds) {
    if (length >= 5) {
        return WIN_SCORE;                                  // 成五
    }
    if (length == 4) {
        return openEnds >= 2 ? 1_000_000 : openEnds == 1 ? 100_000 : 0;
    }
    if (length == 3) {
        return openEnds >= 2 ? 50_000 : openEnds == 1 ? 5_000 : 0;
    }
    if (length == 2) {
        return openEnds >= 2 ? 1_000 : openEnds == 1 ? 200 : 0;
    }
    if (length == 1) {
        return openEnds >= 2 ? 20 : openEnds == 1 ? 5 : 0;
    }
    return 0;
}
```

### 4.7 局面评估函数

叶子节点的分数不只看"一颗子"，而是扫描四个方向上所有长度 5 的窗口：窗口内没有对手棋子时，按己方棋子数 `k` 查非线性权重表 `{0, 10, 100, 1_000, 10_000, 1_000_000}` 累加；最终分数为"己方窗口总分 − 对手窗口总分 × 1.0"，即进攻与防守对称计分。早期版本曾用 1.2 的防守系数，实测困难难度过于保守（见 [docs/IMPLEMENTATION_LOG.md](docs/IMPLEMENTATION_LOG.md) 第 4.4 节），改为 1.0 后 HARD 才稳定强于 NORMAL。

### 4.8 无依赖 JSON 持久化

`Json` 是一个手写的递归下降解析器：对象 → `LinkedHashMap`，数组 → `ArrayList`，整数 → `Long`，小数 → `Double`，字符串支持全部标准转义。记录文件结构稳定且带版本号：

```json
{"version":1,"records":[{"game":"SOKOBAN","player":"玩家","result":"WIN","detail":"第1关 初识推箱","moves":12,"durationMs":34567,"timestamp":"2026-12-06T10:00:00"}]}
```

`RecordStore` 写入时先写临时文件再原子替换，读到损坏文件时自动备份为 `records.corrupt-时间戳.json` 并重建，避免"一次异常导致成绩全丢"。

### 4.9 优雅的输入处理

`ConsoleIO` 对所有读取做 EOF 保护；输入重定向时可加 `-Dsunyxc.echo=true` 让读入内容回显，从而得到像真实会话的脚本输出；默认为关，避免 IDE 控制台重复显示。

```java
// ConsoleIO 构造：回显默认关闭，显式属性才打开
this.echoInput = Boolean.parseBoolean(System.getProperty("sunyxc.echo", "false"));
...
public String readLine() {
    try {
        return reader.readLine();
    } catch (IOException e) {
        return null;                 // EOF / 读取失败都返回 null，由调用方安全退出
    }
}
```

配合 `MainMenu` 对 `null` 的处理，程序在输入结束时打印"再见"并正常退出（退出码 0），不会抛 `NullPointerException`。

### 4.10 自研测试框架

项目不依赖 JUnit：`@Test` 注解标记测试方法，`TestRunner` 用反射收集并执行，`Assert` 提供 `assertEquals` / `assertTrue` / `assertFalse` / `assertNull` / `assertThrows` 等断言，输出 PASS/FAIL 与耗时，任一失败则以非零退出码结束。测试套件包含 11 个测试类、共 61 个用例，实测全部通过，覆盖方向、JSON、关卡解析、状态移动、BFS 解回放、判胜、评估序、AI 必杀/必堵、记录持久化与损坏恢复等（详见 [docs/TESTING.md](docs/TESTING.md)）。

## 5. 程序运行与结果

### 5.1 环境要求

| 项目 | 要求 |
|---|---|
| JDK | **JDK 11 或更高**；本项目在 JDK 17（`javac 17.0.21`）上实测通过，代码按 Java 11 语法编写（不使用 `record`、`switch` 表达式、文本块） |
| 操作系统 | Windows / macOS / Linux；提供 PowerShell 与 bash 双构建脚本 |
| 终端 | 支持 UTF-8 输出；ANSI 颜色在非交互终端（重定向、CI）下自动关闭 |
| 其他 | 无需 Maven、Gradle、JUnit，无需联网 |

### 5.2 构建与运行命令

Windows PowerShell：

| 目的 | 命令 |
|---|---|
| 清理构建产物（`out/`、`dist/`） | `.\build.ps1 clean` |
| 编译主程序到 `out/main` | `.\build.ps1 compile` |
| 编译并运行全部测试 | `.\build.ps1 test` |
| 直接启动游戏（可追加程序参数） | `.\build.ps1 run` |
| 测试 + 打包为 JAR | `.\build.ps1 package` |
| 测试 + 打包（一步完成） | `.\build.ps1 all` |
| 已编译后直接启动 | `.\run.bat` |
| 运行打包好的 JAR | `java -jar dist\java-game-collection.jar` |
| 手动启动（不打包） | `java -cp out\main com.sunyxc.games.cli.Main` |

> 如果 PowerShell 执行策略限制脚本运行，可用 `.\build.bat <任务>`（内部以 `-ExecutionPolicy Bypass` 调用 `build.ps1`）。

macOS / Linux：

| 目的 | 命令 |
|---|---|
| 清理构建产物（`out/`、`dist/`） | `./build.sh clean` |
| 编译主程序到 `out/main` | `./build.sh compile` |
| 编译并运行全部测试 | `./build.sh test` |
| 直接启动游戏（可追加程序参数） | `./build.sh run` |
| 测试 + 打包为 JAR | `./build.sh package` |
| 测试 + 打包（一步完成） | `./build.sh all` |
| 已编译后直接启动 | `./run.sh` |
| 运行打包好的 JAR | `java -jar dist/java-game-collection.jar` |
| 手动启动（不打包） | `java -cp out/main com.sunyxc.games.cli.Main` |

命令行选项：

| 选项 | 说明 |
|---|---|
| `--no-color` | 强制关闭 ANSI 颜色 |
| `--data-dir=<目录>` | 指定成绩记录目录（默认 `./data`） |
| `-h` / `--help` | 打印用法并退出 |
| `--version` / `-V` | 打印版本号与作者信息后退出 |

> 脚本化演示时可在 `java` 命令上追加 JVM 参数 `-Dsunyxc.echo=true`，让重定向输入的内容被回显，输出更像一次真实会话（默认为关）。

### 5.3 两个游戏的操作方式

**推箱子**（主菜单 `1`）：先选择关卡编号，然后输入 `w/a/s/d`（也接受 `up/down/left/right` 与中文 `上/下/左/右`）移动；命令包括 `undo` 撤销、`restart` 重开、`hint` 提示、`quit` 退出。棋盘用双字符表示：`##` 墙、`..` 目标、`[]` 箱子、`{}` 箱子在目标上、`()` 玩家、`@@` 玩家在目标上。

**五子棋**（主菜单 `2`）：选择难度后，玩家执黑先行，输入坐标如 `8 8` 或 `H8`（列 A~O，行 1~15）；命令包括 `undo`（一次撤回双方各一手）、`restart`、`quit`。AI 落子后会显示本手思考耗时。

**成绩统计**（主菜单 `3`）：显示总场次、推箱子通关数与最少步数、五子棋胜负平与胜率、平均步数、最近 5 局记录。

### 5.4 运行截图

以下截图均由本项目程序真实运行输出生成（`docs/images/`，截图制作工具见 `tools/CaptureScreenshots.java`）。

| 截图 | 文件 | 说明 |
|---|---|---|
| 主菜单与说明 | `docs/images/screenshot-main-menu.png` | 主菜单五项功能、游戏说明文本与退出提示 |
| 推箱子 | `docs/images/screenshot-sokoban.png` | 第 3 关对局：棋盘图例、步数/推动/归位计数、`hint` 提示与通关结算 |
| 五子棋 | `docs/images/screenshot-gomoku.png` | 人机对战（普通）中盘：15×15 棋盘、坐标提示与输入/命令行 |
| AI 对局 | `docs/images/screenshot-ai-vs-ai.png` | AI 观战完整对局：普通（黑）vs 简单（白），17 手黑胜 |
| 成绩统计 | `docs/images/screenshot-stats.png` | 总场次、推箱子通关/最少步数、五子棋胜负平与胜率、平均步数、最近记录 |
| 测试 | `docs/images/screenshot-tests.png` | 自研 `TestRunner` 的逐用例 PASS 输出与汇总（`build.ps1 test`） |

![主菜单截图](docs/images/screenshot-main-menu.png)

*图 5-1　主菜单与游戏说明：展示主菜单五项功能（推箱子 / 五子棋 / 成绩统计 / 游戏说明 / 退出）与完整的规则说明文本。*

![推箱子截图](docs/images/screenshot-sokoban.png)

*图 5-2　推箱子：关卡以双字符绘制墙体、目标、箱子与玩家，界面实时显示步数、推动次数与归位进度；`hint` 按预计算最短解提示下一步，通关后给出结算并写入成绩记录。*

![五子棋截图](docs/images/screenshot-gomoku.png)

*图 5-3　五子棋：人机对战（普通难度）中盘（下到第 2 手后输入 `quit` 退出）。棋盘标注 A~O 列与 1~15 行，落子后会回显你输入的坐标，AI 每手显示思考耗时。*

![AI 对局截图](docs/images/screenshot-ai-vs-ai.png)

*图 5-4　AI 观战完整对局：普通难度（黑）对简单难度（白），17 手黑胜。逐手输出落子坐标与耗时，最后展示棋盘与胜者，用于观察两种难度的棋力差异。*

![成绩统计截图](docs/images/screenshot-stats.png)

*图 5-5　成绩统计：读取 `data/records.json` 汇总历史记录（总场次、推箱子通关数与最少步数、五子棋胜负平与胜率、平均步数），并列出最近若干局明细。*

![测试截图](docs/images/screenshot-tests.png)

*图 5-6　自动化测试：自研 `TestRunner` 输出每个用例的 PASS/FAIL 与耗时，末行汇总用例总数、通过数与失败数。*

> 截图中的具体步数、耗时、用例数量等实测数据以 [docs/TESTING.md](docs/TESTING.md) 与 [docs/IMPLEMENTATION_LOG.md](docs/IMPLEMENTATION_LOG.md) 为准；本文不另行编造数字。

### 5.5 退出码

| 退出码 | 含义 |
|---|---|
| `0` | 正常退出（包括输入 EOF 后的安全退出） |
| `1` | 运行时内部异常（如关卡资源缺失） |
| `2` | 命令行参数错误（未知参数、`--data-dir` 为空等） |

## 6. 结果分析与讨论

### 6.1 正确性如何验证

1. **算法层单测**：`SokobanStateTest` 覆盖移动/推箱/撞墙/死角/撤销/通关；`SokobanSolverTest` 对内置关卡求解并**逐步回放**解序列，断言每步合法、最终通关、长度与 BFS 最优性一致；`GomokuJudgeTest` 覆盖横/竖/斜/反斜五连、长连、边界与满盘；`GomokuAiTest` 构造"AI 一步成五"与"对手一步成五"局面，断言 AI 必下/必堵；`EvaluatorTest` 断言"活四 > 冲四 > 活三"的棋型分值序。
2. **解回放**：BFS 求出的解不是"看起来对"，而是从初始状态逐步执行、验证状态一致后通关——这同时验证了求解器与状态转移。
3. **评估序**：测试断言"成五 > 活四 > 冲四 > 活三"的棋型分值序，防止调参时破坏基本棋感。
4. **持久化**：`RecordStoreTest` 验证 JSON 读写往返、损坏文件备份恢复与统计报表；`JsonTest` 单独覆盖 JSON 解析/转义边界。
5. **端到端脚本**：用管道输入跑完整菜单流程，检查无异常、退出码为 0、记录文件正确生成（详见 [docs/TESTING.md](docs/TESTING.md)）。

实测：11 个测试类、61 个用例全部通过，总耗时约 1.2 秒（详见 [docs/TESTING.md](docs/TESTING.md) 第 4 节）。

### 6.2 实测量级与性能讨论

以下数据均来自 [docs/TESTING.md](docs/TESTING.md) 的真实运行结果：

| 项目 | 实测结果 |
|---|---|
| 单元测试 | 11 个测试类、61 个用例，61/61 通过，总耗时约 1.2 秒 |
| 推箱子 BFS | 8 关最短步数 2 / 10 / 7 / 17 / 15 / 16 / 23 / 36；最难的第 7 关约 35 万状态、0.5 秒 |
| 求解器基准 | 8 关 × 3 次，平均约 200 ms/次、平均访问约 8.9 万状态 |
| 五子棋 AI | HARD(黑) 对 EASY 3:0（平均 236 ms/手、平均完成深度 5）；HARD(黑) 对 NORMAL 2:0（平均 342 ms/手）；NORMAL 对 EASY 3:0；颜色互换时 HARD 执白 24 手战胜 NORMAL 执黑 |
| 端到端验收 | 12 个脚本化场景（启动、选关、通关、非法输入、悔棋、AI 观战、统计、EOF、损坏存档等）退出码均为 0 |

- **推箱子 BFS**：状态上界为"玩家位置数 × 箱子分布组合数"，最坏指数级（PSPACE-complete [4]），但内置关卡箱子数不超过 3，配合状态去重与角落死锁剪枝后可在可接受状态数内求出最短解；整关求解与 `hint` 实时兜底均使用默认上限 500,000 状态（`hint` 另加 2 秒时间上限），超限会明确提示"暂无可用提示"而不是卡死。
- **五子棋 AI**：困难难度迭代加深至深度 6（实际按 2 → 4 → 6 逐层加深），单步时间预算 2 秒；候选点邻域裁剪把分支压到每层约 10 个，α-β 在理想排序下复杂度约 `O(b^(d/2))` [7]，只缓存精确值的置换表进一步减少换序局面的重复搜索。上述基准中 HARD 平均每手仅需数百毫秒，说明多数局面在到达时间上限前已完成搜索。

### 6.3 局限

1. **纯控制台形态**：没有图形界面，交互依赖键盘输入与字符渲染；对不熟悉命令行的用户不够友好。
2. **推箱子规模上限**：BFS 只适合小关卡；箱子数或地图增大时状态数组合爆炸，可能触发上限保护。冻结死锁（多箱互卡）未实现，仍有部分无效状态被搜索。
3. **五子棋 AI 强度有限**：评估函数是窗口权重 + 单点棋型，不识别跳子棋型（如 `X_XX`），没有威胁空间搜索与开局库；深度 2/6 在高手面前仍弱，且"必胜"判定只是搜索范围内的必胜。
4. **规则简化**：五子棋未实现连珠禁手（长连判胜），也不支持自定义棋盘大小、计时规则等。
5. **无存档与回放**：对局结束写记录，但未保存完整棋谱/步序，无法回放；推箱子只有完成记录，没有断点续玩。
6. **单机、无联网**：无排行榜、无多人对战。

### 6.4 可改进方向

| 方向 | 具体设想 |
|---|---|
| 图形界面 | 用 Swing/JavaFX 替换 `ConsoleIO` 的呈现层；算法与状态类不依赖控制台，可原样复用 |
| 推箱子求解增强 | A*/IDA* [2][3]、冻结死锁与 2×2 死锁检测、宏动作、推箱顺序剪枝 [5]；更大关卡可分块求解 |
| 五子棋 AI 增强 | Killer/History 启发、置换表的上下界标志、威胁空间搜索 [8]、MCTS、开局库；评估加入跳子棋型 |
| 存档与回放 | 保存五子棋棋谱（Move 列表）与推箱子步序，支持回放与"每日挑战" |
| 玩法扩展 | 五子棋禁手规则、自定义棋盘大小、推箱子撤销树/最优解对比、排行榜（本地） |
| 工程化 | 已提供 Linux + Windows 双平台 CI（`.github/workflows/build.yml`）；后续可增加代码覆盖率、静态检查与发布流水线；把 `ConsoleIO` 抽象为接口以支持更多 UI；补充属性测试/随机关卡生成 |

### 6.5 讨论

从工程角度看，本项目最重要的经验是**把"正确性"与"性能"分开验证**：先用测试锁定"移动规则、判胜、解可回放"等正确性，再在正确性保护下做剪枝、缓存和排序优化。推箱子的状态上限与五子棋的时间预算都属于"有边界的失败"——宁可明确告诉用户"这次没算出来"，也不返回一个可能错误的结果。这比单纯追求"跑得快"更符合课程对工程质量的要求。

## 7. 参考文献

完整的出版信息与"本文用到了什么"说明见 [docs/REFERENCES.md](docs/REFERENCES.md)。

1. Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C. *Introduction to Algorithms* (3rd ed.). MIT Press, 2009. —— BFS 与最短路径最优性 [1]
2. Hart, P. E., Nilsson, N. J., & Raphael, B. A formal basis for the heuristic determination of minimum cost paths. *IEEE Transactions on Systems Science and Cybernetics*, 1968. —— A* 与启发式搜索 [2]
3. Korf, R. E. Depth-first iterative-deepening: An optimal admissible tree search. *Artificial Intelligence*, 1985. —— 迭代加深 [3]
4. Culberson, J. Sokoban is PSPACE-complete. *Proceedings of the International Conference on Fun with Algorithms (FUN'98)*, 1998. —— 推箱子计算复杂度 [4]
5. Junghanns, A., & Schaeffer, J. Sokoban: Enhancing general single-agent search methods using domain knowledge. *Artificial Intelligence*, 2001. —— 死锁与领域知识剪枝 [5]
6. Russell, S., & Norvig, P. *Artificial Intelligence: A Modern Approach* (4th ed.). Pearson, 2020. —— 博弈树、Minimax、α-β [6]
7. Knuth, D. E., & Moore, R. W. An analysis of alpha-beta pruning. *Artificial Intelligence*, 1975. —— α-β 正确性与复杂度 [7]
8. Allis, L. V. *Searching for Solutions in Games and Artificial Intelligence* (PhD thesis). University of Limburg, 1994. —— 五子棋/连珠搜索与求解 [8]
9. Zobrist, A. L. *A New Hashing Method with Application for Game Playing*. Technical Report 88, University of Wisconsin, 1970. —— Zobrist 哈希 [9]
10. Reinefeld, A. Complete solution of the eight-puzzle and the benefit of node ordering in IDA*. *IJCAI-93*, 1993. —— 节点排序对搜索效率的影响 [10]
11. Oracle. *Java SE 17 API Specification*. <https://docs.oracle.com/en/java/javase/17/docs/api/> —— Java 标准库 API [11]
12. Gamma, E., Helm, R., Johnson, R., & Vlissides, J. *Design Patterns: Elements of Reusable Object-Oriented Software*. Addison-Wesley, 1994. —— 分层与设计思想 [12]

## 8. 源代码结构与注释规范

### 8.1 目录结构

```
java-game-collection/
├─ README.md                     # 本文件：课程交付主文档
├─ LICENSE                       # MIT 许可
├─ .gitignore                    # 忽略构建产物、运行时数据、IDE 文件
├─ .gitattributes                # 行尾规范（.sh/.sok/.sol 用 LF，.bat/.ps1 用 CRLF）
├─ .github/workflows/build.yml   # GitHub Actions：Linux + Windows 双平台编译测试
├─ build.ps1 / build.sh          # Windows / Unix 构建、测试、运行、打包
├─ build.bat                     # Windows 下绕过执行策略的 build.ps1 包装
├─ run.bat / run.sh              # 已编译后直接启动
├─ src/
│  ├─ main/
│  │  ├─ java/com/sunyxc/games/
│  │  │  ├─ cli/                 # Main、MainMenu、HelpText
│  │  │  ├─ core/                # ConsoleIO、Ansi、Direction、GameRecord、
│  │  │  │                       # RecordStore、StatsService、Json、
│  │  │  │                       # DurationText、TextAlign、ProjectInfo（本人编写）
│  │  │  ├─ sokoban/             # 关卡、状态、BFS 求解、对局与菜单
│  │  │  └─ gomoku/              # 棋盘、判胜、评估、α-β AI、对局与菜单
│  │  └─ resources/levels/       # 关卡 .sok、索引 index.txt、预计算解 .sol
│  └─ test/java/com/sunyxc/games/ # 自研 TestRunner、Assert、各模块测试
│                                # （tools/ 下含 AiBenchmark、SolutionGenerator）
├─ docs/
│  ├─ PROJECT_CONTRACT.md        # 内部实现契约
│  ├─ DESIGN.md                  # 架构、类图、时序图、错误处理
│  ├─ ALGORITHMS.md              # BFS、死锁剪枝、α-β、评估、复杂度
│  ├─ TESTING.md                 # 测试策略、用例清单、实测结果
│  ├─ IMPLEMENTATION_LOG.md      # 实施过程与问题记录
│  ├─ REFERENCES.md              # 参考文献与引用声明
│  ├─ AI_USAGE.md                # AI 使用与逐文件贡献状态
│  ├─ ATTRIBUTION.md             # AI 与本人分工总表（按模块）
│  ├─ CODE_GUIDE.md              # 小白代码导读与答辩 10 问
│  ├─ GITHUB_UPLOAD.md           # GitHub 上传保姆级教程
│  └─ images/                    # 真实运行截图
└─ tools/
   └─ CaptureScreenshots.java    # 把真实控制台文本渲染为 PNG 截图
```

### 8.2 包说明

| 包 | 说明 | 依赖 |
|---|---|---|
| `com.sunyxc.games.cli` | 程序入口与菜单，装配各模块 | 依赖 core、sokoban、gomoku |
| `com.sunyxc.games.core` | 可复用的控制台、方向、持久化、统计、JSON 与对齐/时长工具 | 只依赖 JDK |
| `com.sunyxc.games.sokoban` | 推箱子规则、关卡、BFS 求解与对局 | 依赖 core |
| `com.sunyxc.games.gomoku` | 五子棋棋盘、判胜、评估、α-β AI 与对局 | 依赖 core |

### 8.3 编码与注释规范

1. **命名**：类用大驼峰，方法与变量用小驼峰，常量全大写下划线；包名全小写。类名直接表达职责（`SokobanSolver`、`PatternCounter`），避免 `Util`、`Manager` 等空泛命名。
2. **注释语言**：说明文字以中文为主，技术术语保留英文；公共类与公共方法使用 Javadoc（`@param`/`@return`/`@throws`），解释"为什么这样做"而不只是"做了什么"。例如 `SokobanSolver` 的类注释解释了"为什么用 BFS 而不是 A*"。
3. **不可变优先**：对外暴露的集合使用 `Collections.unmodifiableSet/List` 或返回副本，防止调用方意外修改内部状态。
4. **无魔法值**：分值、权重、上限等集中在常量或枚举中（如 `Evaluator.FIVE_SCORE`、`SokobanSolver.DEFAULT_STATE_LIMIT`、`AiLevel` 参数）。
5. **异常分层**：可恢复的格式错误用受检异常（`LevelFormatException`）；编程错误用 `IllegalArgumentException`/`IllegalStateException`；I/O 异常在边界处转换为用户可读提示。
6. **单一职责**：菜单类只管交互，对局类只管流程，算法类只管计算；`Main` 保持"薄"，只做装配与顶层异常处理。
7. **Java 11 兼容**：不使用 `record`、`switch` 表达式、文本块等新语法，保证旧教学环境可编译；标准库 API 范围以 Java SE 17 官方文档 [11] 为准，且不超出 Java 11 已提供的 API。
8. **测试与实现分离**：每个算法类都有对应测试；测试不依赖控制台，直接构造状态/棋盘断言。

## 9. 附加材料

| 文档 | 内容 |
|---|---|
| [docs/PROJECT_CONTRACT.md](docs/PROJECT_CONTRACT.md) | 内部实现契约：结构、类职责、关键约定、测试验收标准 |
| [docs/DESIGN.md](docs/DESIGN.md) | 程序设计详解：分层架构、类图、模块依赖、时序图、状态表示、错误处理、扩展点 |
| [docs/ALGORITHMS.md](docs/ALGORITHMS.md) | 算法详解：BFS 最优性证明、状态编码、死锁剪枝、α-β 伪代码、迭代加深、置换表、评估函数、复杂度 |
| [docs/TESTING.md](docs/TESTING.md) | 测试策略、用例清单、运行方式与真实实测结果 |
| [docs/IMPLEMENTATION_LOG.md](docs/IMPLEMENTATION_LOG.md) | 实施过程、遇到的问题与解决、构建与测试记录 |
| [docs/REFERENCES.md](docs/REFERENCES.md) | 参考文献完整条目与原创性/引用声明 |
| [docs/FINAL_CHECKLIST.md](docs/FINAL_CHECKLIST.md) | **最终验收清单**：构建运行方式、验收结果、功能清单、提交说明 |
| [docs/ATTRIBUTION.md](docs/ATTRIBUTION.md) | **AI 与本人分工总表**：按模块标明本人编写 / AI 生成 / 网络参考 |
| [docs/AI_USAGE.md](docs/AI_USAGE.md) | **AI 使用与作者贡献声明**：逐文件状态、如何把项目真正变成自己的 |
| [docs/CODE_GUIDE.md](docs/CODE_GUIDE.md) | 代码导读：三条核心数据流、重点文件阅读顺序、答辩 10 问、动手练习 |
| [docs/GITHUB_UPLOAD.md](docs/GITHUB_UPLOAD.md) | 上传 GitHub 的保姆级步骤（GitHub Desktop / Git 命令行两种方式） |
| [docs/images/](docs/images/) | 真实运行截图（主菜单、推箱子、五子棋、AI 观战、统计、测试） |
| [.github/workflows/build.yml](.github/workflows/build.yml) | GitHub Actions 持续集成：Linux 与 Windows 双平台自动编译并运行测试 |

## 10. 原创性与引用声明

1. **AI 使用披露（重要）**：本项目源码与文档的**初版由 AI 编程助手（DeepSeek）生成**；作者负责选题与需求、方案取舍、运行验证与审核修改，并**亲手编写了 `core/ProjectInfo.java`**（项目名/作者/学号/版本号）。逐文件状态、贡献分级与"如何真正变成自己的项目"见 [docs/AI_USAGE.md](docs/AI_USAGE.md)，按模块的分工总表见 [docs/ATTRIBUTION.md](docs/ATTRIBUTION.md)。**未复制**任何开源项目、商业游戏或网络代码；参考文献仅用于理论背景。
2. **零第三方依赖**：项目不包含任何第三方库、二进制包或资源文件；构建与测试只依赖 JDK，因此仓库中不存在第三方许可证文件。
3. **关卡原创**：`src/main/resources/levels/` 下的推箱子关卡为原创设计，预计算解 `.sol` 由本项目 `SokobanSolver` 离线生成；未使用网络关卡包。
4. **截图真实**：`docs/images/` 下的运行截图均由本项目程序真实运行输出生成；如为排版做过缩放/裁剪，不改变程序输出内容。
5. **引用规范**：项目文档中引用的书籍、论文与官方文档均为真实可查资料，仅用于理论背景与术语规范，未直接引用其代码实现；完整条目与用途说明见 [docs/REFERENCES.md](docs/REFERENCES.md)。
6. **GitHub 提交说明**：仓库按"骨架与公共层 → 推箱子 → 五子棋 → 测试与脚本 → 文档与截图"的阶段提交；`.gitattributes` 规范行尾，`.github/workflows/build.yml` 在 push/PR 时用 Linux 与 Windows 双平台自动编译并运行测试；`out/`、`dist/`、`data/`、`.capture/`、IDE 配置等生成物已在 `.gitignore` 中排除，仓库只保留源码、资源、文档与截图。
7. **许可证**：本项目以 [MIT License](LICENSE) 开源，版权归 순위에신（学号 24215790）所有。

## English Summary

- **Project**: Sokoban & Gomoku, a pure-JDK console application containing two classic games: Sokoban and Gomoku, with one `main` entry point and zero third-party dependencies.
- **Sokoban**: Immutable game states, compact state encoding for de-duplication, breadth-first search for provably shortest solutions, corner-deadlock pruning, and state/time limits for interactive hints.
- **Gomoku**: 15×15 board with a human-vs-AI mode in three difficulties and an AI-vs-AI watch mode; coordinates accept both `8 8` and `H8`.
- **AI**: Minimax with alpha-beta pruning, iterative deepening under a per-move time budget, Zobrist-hashed transposition table, and neighborhood candidate ordering based on pattern scores.
- **Evaluation**: Sliding five-cell windows with non-linear weights for leaf evaluation; point-level pattern scores (five, open four, closed four, open three, etc.) for move ordering.
- **Features**: menu system, undo/restart/hint, command-line options (`--no-color`, `--data-dir`, `--help`), persistent JSON records, and statistics reports.
- **Robustness**: EOF-safe input, illegal-input handling, corrupt-record backup and recovery, atomic file writes, and automatic ANSI color disabling when output is redirected.
- **Engineering**: layered packages (`cli`, `core`, `sokoban`, `gomoku`), Java 11-compatible code tested on JDK 17, self-built `TestRunner` with reflection-based `@Test` discovery, and cross-platform build scripts.
- **Verification**: unit tests for movement, parsing, solving replay, win detection, evaluation ordering, AI must-win/must-block behavior, JSON round trips, and corrupt-file recovery.
- **Docs**: README plus `docs/DESIGN.md`, `docs/ALGORITHMS.md`, `docs/TESTING.md`, `docs/IMPLEMENTATION_LOG.md`, `docs/REFERENCES.md`, and real console screenshots.
- **License**: MIT, copyright 순위에신（学号 24215790）, 2026.
