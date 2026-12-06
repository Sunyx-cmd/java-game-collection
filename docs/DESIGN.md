# 程序设计详解（DESIGN）

> 本文档描述 `java-game-collection` 的整体架构、包与类职责、模块依赖、关键流程、状态表示、错误处理与扩展点。
> 算法细节见 [ALGORITHMS.md](ALGORITHMS.md)，测试与实测数据见 [TESTING.md](TESTING.md)，需求契约见 [PROJECT_CONTRACT.md](PROJECT_CONTRACT.md)。

## 1. 设计目标与约束

| 目标 | 说明 |
|---|---|
| 功能完整 | 一个进程内提供推箱子与五子棋两个完整游戏，含菜单、统计、持久化 |
| 结构清晰 | 按"入口层 → 游戏层 → 公共层"单向分层，包边界明确 |
| 零依赖 | 只用 JDK 标准库，`javac` 直接编译，不引入 Maven/Gradle/JUnit |
| 可测试 | 核心逻辑（状态、解析、求解、判胜、评估）与 I/O 解耦，可被自研 `TestRunner` 直接测试 |
| 可移植 | 代码按 Java 11 语法编写，PowerShell 与 bash 双构建脚本 |
| 健壮 | 对 EOF、非法输入、损坏存档、格式错误关卡均给出明确行为，不崩溃 |

设计上刻意保持"小"：不使用框架、不做联网、不建数据库。工程复杂度集中投放在两件事上——**两个算法核心的准确性**与**失败路径的处理**。

## 2. 分层架构

```
┌──────────────────────────────────────────────────────────────────────┐
│ cli 入口层                                                           │
│   Main（解析参数、装配）──► MainMenu（主菜单）──► HelpText（帮助文本）│
└───────────────────────┬───────────────────────────┬──────────────────┘
                        │                           │
        ┌───────────────▼──────────────┐   ┌────────▼─────────────────┐
        │ sokoban 推箱子               │   │ gomoku 五子棋             │
        │  SokobanConsole  关卡菜单    │   │  GomokuConsole  难度菜单  │
        │  SokobanGame     对局流程    │   │  GomokuGame     对局流程  │
        │  SokobanSolver    BFS 求解   │   │  AlphaBetaAi    α-β 搜索  │
        │  SokobanState     不可变状态 │   │  Evaluator/Pattern        │
        │  Level/Parser/Library        │   │  Board/Judge/Move         │
        │  MoveResult/SolveResult      │   │  Stone/AiLevel/Zobrist    │
        └───────────────┬──────────────┘   └────────┬─────────────────┘
                        │                           │
                        └──────────────┬────────────┘
                                       │
                    ┌──────────────────▼──────────────────┐
                    │ core 公共层                          │
                    │  ConsoleIO / Ansi（统一 I/O 与颜色） │
                    │  Direction（四方向）                 │
                    │  GameRecord / RecordStore /          │
                    │  StatsService / Json（持久化）       │
                    └──────────────────┬──────────────────┘
                                       │
                    ┌──────────────────▼──────────────────┐
                    │ JDK 标准库（java.util / java.io /    │
                    │ java.nio / java.time / java.util.regex）│
                    └─────────────────────────────────────┘
```

**依赖规则：**

1. 依赖方向只能自上而下：`cli → {sokoban, gomoku} → core → JDK`。
2. `core` 不反向依赖任何游戏包；`sokoban` 与 `gomoku` 之间互不依赖，二者只通过 `core` 共享基础设施。
3. 同一个包内允许"菜单类调用对局类"，但算法类（`SokobanSolver`、`AlphaBetaAi`、`Evaluator`、`GomokuJudge`）不接触 `ConsoleIO`，保证可以脱离控制台单元测试。
4. 持久化统一走 `core.RecordStore`，游戏层只负责构造 `GameRecord`。

## 3. 包与类职责

### 3.1 `com.sunyxc.games.cli`（入口层）

| 类 | 主要职责 |
|---|---|
| `Main` | 解析命令行参数（`--no-color`、`--data-dir=`、`-h/--help`）；创建 `ConsoleIO`、`RecordStore`、`LevelLibrary`；启动 `MainMenu`；统一捕获 `RuntimeException` 并映射退出码 |
| `MainMenu` | 打印横幅；读取玩家名（默认"玩家"，长度上限 16）；主循环分发推箱子 / 五子棋 / 成绩统计 / 游戏说明 / 退出；提示记录恢复警告 |
| `HelpText` | 集中维护推箱子、五子棋、成绩统计的说明文本 |

入口层不包含游戏规则，只做"选择与分发"。

### 3.2 `com.sunyxc.games.core`（公共层）

| 类 | 主要职责 |
|---|---|
| `ConsoleIO` | 控制台 I/O 门面：`print/println/printf`、`readLine`、`readCommand`；EOF 返回 `null`；`-Dsunyxc.echo=true` 时回显脚本输入（默认关闭）；实现 `AutoCloseable` |
| `Ansi` | ANSI 转义常量与开关；显式系统属性优先，其次 `NO_COLOR`/`CI` 环境变量，最后要求存在真实终端；关闭时 `paint` 原样返回 |
| `Direction` | 四方向枚举：`dx/dy`、WASD 字符、终端箭头、中文名、`opposite`、`fromKey(char)`、`fromWord(String)` |
| `GameRecord` | 单局记录不可变值对象；常量 `GAME_SOKOBAN`/`GAME_GOMOKU`、`RESULT_WIN/LOSS/DRAW`；`now(...)`、`toMap`/`fromMap` |
| `RecordStore` | `data/records.json` 的加载、追加、清空；临时文件 + 原子替换写入；损坏文件备份重建；`loadWarning`/`lastSaveError` 暴露问题 |
| `StatsService` | 汇总报表：总场次、推箱子通关数与最少步数、五子棋胜负平/胜率/平均步数、平均单局用时、最近 5 局 |
| `Json` | 手写 JSON 序列化/反序列化：对象/数组/字符串/数字/布尔/null；`toJson`、`parse`、`parseObject`、`getString/getInt/getLong` |
| `DurationText` | 时长格式化：小于 1 秒显示毫秒，否则显示秒（实现补充类） |
| `TextAlign` | 按终端显示宽度对齐（CJK/全角记 2 列），避免中英混排表格错位（实现补充类） |

`core` 的关键价值是**把"控制台"与"文件"这两个不稳定的外部世界挡在算法之外**：游戏类只面对 `ConsoleIO` 的字符串，记录只面对 `RecordStore` 的列表，算法只面对内存中的状态对象。

### 3.3 `com.sunyxc.games.sokoban`（推箱子）

| 类 | 主要职责 |
|---|---|
| `Tile` | 地形枚举：`WALL` / `FLOOR` / `GOAL`；`isWall()`、`isGoal()` |
| `Level` | 不可变关卡：`id`、名称、作者、难度、地形矩阵、初始箱子集合、初始玩家位置；一维位置编码 `pos = row * width + col`；`tileAt` 越界视为墙 |
| `LevelParser` | 解析 `.sok` 文本：`#` 墙、空格地板、`.` 目标、`$` 箱子、`*` 箱子在目标、`@` 玩家、`+` 玩家在目标、`;` 元数据；校验唯一玩家、箱数=目标数且大于 0、非法字符 |
| `LevelFormatException` | 受检异常：关卡文本格式错误，携带文件名/行列等上下文 |
| `LevelLibrary` | 按 `levels/index.txt` 顺序从 classpath（或磁盘目录）加载关卡；空索引/资源缺失给出明确异常 |
| `SokobanSolutions` | 加载 `.sol` 预计算解（`;` 注释、其余字符按 `w/a/s/d` 解析）；`toLetters`/`toFileContent` 用于生成与展示 |
| `SokobanState` | 不可变状态：玩家位置 + 箱子集合 + 步数 + 推动次数；`move(Direction)` 返回 `MoveResult`；`key()` 紧凑编码；`hasCornerDeadlock()` |
| `MoveResult` | 一次移动结果：新状态、是否移动、是否推箱、是否被挡 |
| `SokobanSolver` | 静态 BFS 求解器：整关求解 / 从任意局面求解；状态去重、角落死锁剪枝、状态数与时间上限；`DEFAULT_STATE_LIMIT = 500_000` |
| `SolveResult` | 求解结果：`Status{SOLVED, UNSOLVABLE, LIMIT_REACHED}`、解序列、访问状态数、耗时；`solutionLetters()` 输出 `wasd` 字符串 |
| `SokobanGame` | 单局流程：渲染、命令、移动/撤销/重开/提示/退出；把通关记录写入 `RecordStore` |
| `SokobanConsole` | 关卡列表（序号、名称、难度、箱子数、最短解步数）与选关；缓存每关 `.sol` |

### 3.4 `com.sunyxc.games.gomoku`（五子棋）

| 类 | 主要职责 |
|---|---|
| `Stone` | 棋子枚举：`BLACK('X')` / `WHITE('O')` / `EMPTY('.')`；`opposite()` |
| `Move` | 一步落子：`row/col/stone`；`label()` 输出 `H8` 形式；实现 `equals/hashCode` |
| `CoordinateParser` | 坐标解析：`8 8`、`8,8`、`H8` 三种写法统一转成 0 起的 `{row, col}`；非法输入返回 `null`（独立类便于测试） |
| `Board` | 15×15 可变棋盘：`place`（越界/空子/占用抛异常）、`remove`、`isFull`、`inBounds`、`get`（越界返回 EMPTY）、`hasNeighbor`、`copy`、`occupied`、`toAscii`；内部维护 Zobrist 哈希 |
| `GomokuJudge` | 静态判胜：从最后一手沿横/竖/正斜/反斜计数，总和 ≥ 5 判胜；`hasWinner` 整盘扫描（测试/观战） |
| `Evaluator` | 叶子评估：四个方向所有五格窗口，按己方子数查非线性权重表累加；`score = 己方 - 对手 × 1.0`（对称计分） |
| `PatternCounter` | 单点棋型分：假设落在某空点后，四方向"连续长度 + 开放端数"查表（成五/活四/冲四/活三/眠三/活二…），用于候选排序 |
| `Zobrist` | 固定种子（2026-12-06）的 64 位随机数表；`value(stone,row,col)` |
| `AiLevel` | 难度枚举：`EASY/NORMAL/HARD`，携带深度（0/2/6）、时间预算（80/500/2000 ms）、根候选数（6/10/12）、内部候选数（4/8/10） |
| `AlphaBetaAi` | Minimax + α-β + 迭代加深 + 置换表；先做一步成五/堵对手成五检查；置换表只缓存落在原始 `[alphaStart, betaStart]` 窗口内的精确值；候选点为已有棋子周围 2 格内的空点并按棋型分排序；超时抛内部异常保留上一层结果 |
| `GomokuGame` | 单局流程：人机对战（玩家黑先、AI 白）与 AI 观战；坐标解析、悔棋（一次两手）、重开、结算写记录 |
| `GomokuConsole` | 难度菜单（1~3 人机、4 观战、0 返回） |

## 4. 类图

### 4.1 core 与 cli

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[] args) void
    }

    class MainMenu {
        -ConsoleIO io
        -RecordStore store
        -LevelLibrary library
        -String playerName
        +run() void
    }

    class HelpText {
        +print(ConsoleIO io) void
    }

    class ConsoleIO {
        -boolean echoInput
        +ConsoleIO(InputStream in, PrintStream out, boolean closeStreams)
        +stdio() ConsoleIO
        +print(String text) void
        +println() void
        +println(String text) void
        +printf(String format, Object... args) void
        +readLine() String
        +readLine(String prompt) String
        +readCommand(String prompt) String
        +close() void
    }

    class Ansi {
        +String RESET
        +String BOLD
        +String RED
        +String GREEN
        +String YELLOW
        +String CYAN
        +isEnabled() boolean
        +setEnabled(boolean value) void
        +paint(String style, String text) String
    }

    class Direction {
        <<enumeration>>
        UP
        DOWN
        LEFT
        RIGHT
        +dx() int
        +dy() int
        +key() char
        +arrow() char
        +label() String
        +opposite() Direction
        +fromKey(char key) Direction
        +fromWord(String word) Direction
    }

    class GameRecord {
        +String GAME_SOKOBAN
        +String GAME_GOMOKU
        +String RESULT_WIN
        +now(String game, String player, String result, String detail, int moves, long durationMs) GameRecord
        +toMap() Map
        +fromMap(Map map) GameRecord
    }

    class RecordStore {
        -Path file
        +RecordStore(Path file)
        +defaultStore() RecordStore
        +add(GameRecord record) void
        +records() List~GameRecord~
        +clear() void
        +loadWarning() String
        +lastSaveError() String
    }

    class StatsService {
        +renderReport() String
        +printReport(ConsoleIO io) void
    }

    class Json {
        +toJson(Object value) String
        +parse(String text) Object
        +parseObject(String text) Map
        +getString(Map object, String key) String
        +getInt(Map object, String key, int defaultValue) int
        +getLong(Map object, String key) long
    }

    class DurationText {
        +format(long millis) String
    }

    class TextAlign {
        +displayWidth(String text) int
        +padRight(String text, int width) String
        +padLeft(String text, int width) String
    }

    Main --> MainMenu : 创建
    Main --> ConsoleIO : 注入
    Main --> RecordStore : 注入
    Main --> LevelLibrary : 加载
    MainMenu --> ConsoleIO : 使用
    MainMenu --> RecordStore : 使用
    MainMenu --> StatsService : 汇总
    MainMenu --> HelpText : 打印
    RecordStore --> GameRecord : 持久化
    RecordStore --> Json : 序列化
    StatsService --> RecordStore : 读取
    StatsService ..> DurationText : 格式化耗时
    StatsService ..> TextAlign : 对齐表格
```

### 4.2 sokoban

```mermaid
classDiagram
    direction TB

    class Tile {
        <<enumeration>>
        WALL
        FLOOR
        GOAL
        +isWall() boolean
        +isGoal() boolean
    }

    class Level {
        -String id
        -String name
        -Tile[][] tiles
        -Set~Integer~ initialBoxes
        +id() String
        +name() String
        +width() int
        +height() int
        +tileAt(int row, int col) Tile
        +posOf(int row, int col) int
        +initialBoxes() Set~Integer~
        +initialPlayerPos() int
    }

    class LevelParser {
        +parse(String id, String text) Level
    }

    class LevelFormatException

    class LevelLibrary {
        +loadDefault() LevelLibrary
        +loadFromDirectory(Path directory) LevelLibrary
        +size() int
        +get(int index) Level
    }

    class SokobanSolutions {
        +load(String levelId) List~Direction~
        +parse(String text) List~Direction~
        +toLetters(List moves) String
    }

    class SokobanState {
        -int playerPos
        -Set~Integer~ boxes
        -int moves
        -int pushes
        +initial(Level level) SokobanState
        +move(Direction direction) MoveResult
        +isSolved() boolean
        +key() String
        +hasCornerDeadlock() boolean
    }

    class MoveResult {
        +state() SokobanState
        +isMoved() boolean
        +isPushed() boolean
        +isBlocked() boolean
    }

    class SokobanSolver {
        +solve(Level level) SolveResult
        +solve(SokobanState start) SolveResult
        +solve(SokobanState start, int stateLimit, long timeLimitMs) SolveResult
    }

    class SolveResult {
        +status() Status
        +isSolved() boolean
        +moves() List~Direction~
        +length() int
        +visitedStates() int
        +elapsedMs() long
    }

    class SokobanGame {
        +play(Level level, int levelNumber, List~Direction~ predefinedSolution) void
    }

    class SokobanConsole {
        +run() void
    }

    LevelParser --> Level : 产出
    LevelParser ..> LevelFormatException : 抛出
    LevelLibrary --> LevelParser : 调用
    LevelLibrary --> Level : 缓存
    SokobanConsole --> LevelLibrary : 列表
    SokobanConsole --> SokobanSolutions : 预计算解
    SokobanConsole --> SokobanGame : 开始对局
    SokobanGame --> SokobanState : 当前状态
    SokobanGame --> SokobanSolver : hint 实时求解
    SokobanGame --> MoveResult : 移动结果
    SokobanState --> MoveResult : 产出
    SokobanState --> Level : 读取地形
    SokobanSolver --> SokobanState : BFS
    SokobanSolver --> SolveResult : 产出
```

### 4.3 gomoku

```mermaid
classDiagram
    direction TB

    class Stone {
        <<enumeration>>
        BLACK
        WHITE
        EMPTY
        +symbol() char
        +opposite() Stone
    }

    class Move {
        -int row
        -int col
        -Stone stone
        +row() int
        +col() int
        +stone() Stone
        +label() String
        +columnLetter(int col) String
    }

    class Board {
        +int SIZE
        +place(int row, int col, Stone stone) void
        +remove(int row, int col) void
        +get(int row, int col) Stone
        +isEmpty(int row, int col) boolean
        +inBounds(int row, int col) boolean
        +isFull() boolean
        +hasNeighbor(int row, int col, int radius) boolean
        +zobristKey() long
        +copy() Board
    }

    class GomokuJudge {
        +isWinningMove(Board board, int row, int col) boolean
        +hasWinner(Board board) boolean
    }

    class Evaluator {
        +int FIVE_SCORE
        +score(Board board, Stone me) int
        +windowScore(Board board, Stone stone) long
    }

    class PatternCounter {
        +pointScore(Board board, int row, int col, Stone stone) int
        +patternScore(int length, int openEnds) int
    }

    class Zobrist {
        +value(Stone stone, int row, int col) long
    }

    class AiLevel {
        <<enumeration>>
        EASY
        NORMAL
        HARD
        +depth() int
        +timeBudgetMs() int
        +rootCandidates() int
        +innerCandidates() int
    }

    class AlphaBetaAi {
        +AlphaBetaAi(AiLevel level)
        +chooseMove(Board board, Stone me) Move
        +generateCandidates(Board board, Stone toMove, int limit) List~Move~
    }

    class GomokuGame {
        +playHumanVsAi(AiLevel level) void
        +playAiVsAi(AiLevel blackLevel, AiLevel whiteLevel) void
    }

    class GomokuConsole {
        +run() void
    }

    Board --> Stone : 格子
    Board --> Zobrist : 增量哈希
    GomokuJudge --> Board : 判胜
    GomokuJudge --> Move : 最后一手
    Evaluator --> Board : 窗口扫描
    PatternCounter --> Board : 单点棋型
    AlphaBetaAi --> Board : 落子/撤销
    AlphaBetaAi --> AiLevel : 参数
    AlphaBetaAi --> Evaluator : 叶子评估
    AlphaBetaAi --> PatternCounter : 候选排序
    AlphaBetaAi --> GomokuJudge : 胜负检查
    AlphaBetaAi --> Move : 返回走法
    GomokuGame --> Board : 棋局
    GomokuGame --> GomokuJudge : 判胜
    GomokuGame --> AlphaBetaAi : AI 走子
    GomokuConsole --> GomokuGame : 开始对局
```

## 5. 模块依赖

```mermaid
flowchart LR
    Main["cli.Main"] --> MainMenu["cli.MainMenu"]
    MainMenu --> SokobanConsole["sokoban.SokobanConsole"]
    MainMenu --> GomokuConsole["gomoku.GomokuConsole"]
    MainMenu --> Stats["core.StatsService"]
    MainMenu --> Help["cli.HelpText"]

    SokobanConsole --> SokobanGame["sokoban.SokobanGame"]
    SokobanConsole --> Library["sokoban.LevelLibrary"]
    SokobanConsole --> Solutions["sokoban.SokobanSolutions"]
    SokobanGame --> State["sokoban.SokobanState"]
    SokobanGame --> Solver["sokoban.SokobanSolver"]
    Library --> Parser["sokoban.LevelParser"]

    GomokuConsole --> GomokuGame["gomoku.GomokuGame"]
    GomokuGame --> Board["gomoku.Board"]
    GomokuGame --> Judge["gomoku.GomokuJudge"]
    GomokuGame --> AI["gomoku.AlphaBetaAi"]
    AI --> Eval["gomoku.Evaluator"]
    AI --> Pattern["gomoku.PatternCounter"]
    AI --> Level["gomoku.AiLevel"]

    SokobanGame --> Store["core.RecordStore"]
    GomokuGame --> Store
    MainMenu --> IO["core.ConsoleIO"]
    Store --> Record["core.GameRecord"]
    Store --> Json["core.Json"]
```

**约束：**

- `sokoban.*` 与 `gomoku.*` 之间没有边，两个游戏可独立编译、独立测试。
- 算法类不持有 `ConsoleIO`，测试可直接构造棋盘/状态数据。
- `RecordStore` 是唯一持久化出口；以后若把 JSON 换成 CSV/SQLite，只需替换该实现。

## 6. 关键时序

### 6.1 推箱子：选关与对局

```mermaid
sequenceDiagram
    autonumber
    actor Player as 玩家
    participant Menu as MainMenu
    participant Console as SokobanConsole
    participant Library as LevelLibrary
    participant Solutions as SokobanSolutions
    participant Game as SokobanGame
    participant State as SokobanState
    participant Store as RecordStore

    Player->>Menu: 输入 1
    Menu->>Console: run()
    Console->>Library: 遍历关卡
    Library-->>Console: Level 列表
    Console->>Solutions: load(levelId)
    Solutions-->>Console: 预计算解（或 null）
    Console-->>Player: 打印关卡列表（含最短解步数）
    Player->>Console: 输入关卡编号
    Console->>Game: play(level, number, solution)
    loop 直到通关 / 退出 / 重开
        Game-->>Player: 渲染棋盘（墙/目标/箱子/玩家/计数）
        Player->>Game: w/a/s/d
        Game->>State: move(Direction)
        State-->>Game: MoveResult（新状态）
        alt 被挡住
            Game-->>Player: 提示"被挡住了"
        else 成功移动
            Game->>Game: 旧状态压入历史栈
            alt 推箱后出现角落死锁
                Game-->>Player: 警告"箱子卡死角落，可 undo"
            end
            alt isSolved()
                Game->>Store: add(GameRecord WIN)
                Game-->>Player: 通关结算（步数/推动/用时）
            end
        end
    end
    Game-->>Console: 返回
```

### 6.2 推箱子：`hint` 提示

```mermaid
sequenceDiagram
    autonumber
    actor Player as 玩家
    participant Game as SokobanGame
    participant State as SokobanState
    participant Solver as SokobanSolver

    Player->>Game: hint
    alt 仍在预计算解路径上
        Game-->>Player: 预计算解的下一步与剩余步数
    else 已偏离预计算路径
        Game->>Solver: solve(state, 500_000, 2_000)
        Solver->>State: 生成后继状态 + 角落死锁剪枝
        Solver-->>Game: SolveResult（SOLVED / UNSOLVABLE / LIMIT_REACHED）
        alt 有解
            Game->>Game: 缓存新解并重置提示指针
            Game-->>Player: 下一步与最短剩余步数
        else 无解或超限
            Game-->>Player: 提示"当前局面无解或搜索超限，建议 undo / restart"
        end
    end
```

### 6.3 五子棋：人机对战一回合

```mermaid
sequenceDiagram
    autonumber
    actor Player as 玩家
    participant Game as GomokuGame
    participant Board as Board
    participant Judge as GomokuJudge
    participant AI as AlphaBetaAi
    participant Store as RecordStore

    Player->>Game: 输入坐标（8 8 / H8）
    Game->>Game: parseMove()
    Game->>Board: place(row, col, BLACK)
    Game->>Judge: isWinningMove(board, row, col)
    alt 玩家五连
        Game->>Store: add(GameRecord WIN)
        Game-->>Player: 宣布胜利
    else 未结束
        Game-->>Player: 渲染棋盘
        Game->>AI: chooseMove(board, WHITE)
        Note over AI: 一步成五 → 堵对手 → 迭代加深 α-β<br/>候选点邻域 + 棋型排序 + 置换表
        AI->>Board: place/remove（搜索回溯）
        AI-->>Game: Move
        Game->>Board: place(aiMove)
        Game->>Judge: isWinningMove(board, aiRow, aiCol)
        alt AI 五连
            Game->>Store: add(GameRecord LOSS)
            Game-->>Player: 宣布失败
        else 继续
            Game-->>Player: 轮到玩家
        end
    end
```

### 6.4 成绩统计与记录损坏恢复

```mermaid
sequenceDiagram
    autonumber
    actor Player as 玩家
    participant Menu as MainMenu
    participant Stats as StatsService
    participant Store as RecordStore
    participant FS as data/records.json

    Player->>Menu: 输入 3（成绩统计）
    Menu->>Stats: printReport(io)
    Stats->>Store: records()
    Store-->>Stats: List<GameRecord>
    Stats-->>Player: 打印场次/胜负平/胜率/平均步数/最近 5 局

    Note over Store,FS: 启动时加载记录
    Store->>FS: 读取
    alt 文件不存在或为空
        Store-->>Menu: 空记录，无警告
    else 内容非法
        Store->>FS: 重命名备份 records.corrupt-时间戳.json
        Store->>FS: 重建空记录文件
        Store-->>Menu: loadWarning（主菜单启动时提示）
    else 正常
        Store-->>Menu: 记录列表
    end
```

## 7. 状态表示与不可变性

### 7.1 推箱子状态

`SokobanState` 是本项目最重要的**不可变值对象**：

- 字段：玩家一维位置、箱子位置集合（一维编码）、步数、推动次数，另持有 `Level` 引用（关卡不可变）。
- 构造时用 `Collections.unmodifiableSet` 包装箱子集合；`move(Direction)` 不修改 `this`，而是复制集合并按需改动后返回 `MoveResult`（其中携带新状态）。
- 非法移动返回 `MoveResult.blocked(this)`，状态不变。
- 好处：
  1. BFS 可以安全地把状态放进队列，用 `key()` 去重，不会因后续移动被"篡改"；
  2. 撤销只需从历史栈弹出一份旧状态，无需反向计算；
  3. 单元测试可以同时持有"移动前/移动后"两个状态做断言；
  4. `key()` 的编码与状态一一对应，便于调试输出。

### 7.2 五子棋棋盘

`Board` 是**可变对象**，理由是搜索性能：α-β 搜索的叶节点数量远大于推箱子，若每次走子都复制 15×15 数组会带来可观的常数开销。因此：

- 搜索中以"落子 → 递归 → 撤销"成对操作回溯，而不是每层复制棋盘；
- `Board.copy()` 仍保留，用于需要快照的场景（测试、回放等）；
- 悔棋通过 `Board.remove` 与棋谱栈配合完成，人机模式一次悔两步（玩家一步 + AI 一步）；
- 每次 `place`/`remove` 同步异或 Zobrist 值，`zobristKey()` 始终有效，置换表直接取用。

两种取舍对应两种典型需求：**状态空间搜索用不可变状态换正确性与可回放性，博弈树搜索用可变棋盘换常数性能。**

### 7.3 关键数据结构选型

| 数据 | 选型 | 理由 |
|---|---|---|
| 关卡地形 | `Tile[][]` 二维枚举矩阵 | 枚举类型安全；`tileAt` 统一把越界当墙，移动逻辑无需到处判边界 |
| 位置表示 | 一维编码 `pos = row * width + col` | 可直接放进 `Set<Integer>`/`Map`；也是状态编码与 Zobrist 的基础 |
| 箱子集合 | `Set<Integer>`（不可变包装） | 判重/去重高频；一维编码比坐标对象更省内存 |
| BFS 队列 | `ArrayDeque` 作为 FIFO | 比 `LinkedList` 常数更小，JDK 推荐用作栈/队列 |
| 已访问集合 | `HashMap<String, String>`（子键 → 父键） | 一张表同时完成去重与解路径回溯，另配方向表 |
| 五子棋棋盘 | `Stone[15][15]` 可变数组 | 搜索中反复落子/撤子，可变 + 回溯比每层复制更省 GC |
| 棋谱历史 | `Deque<Move>` | 栈式悔棋；一次可退两手 |
| 置换表 | `HashMap<Long, Entry>`（Zobrist 键） | 64 位键节省内存；增量哈希 O(1) 更新；容量上限防膨胀 |
| 成绩记录 | `List<GameRecord>`（追加） | 只追加、顺序读取；统计时一次遍历 |
| JSON | 手写递归下降解析器 | 零依赖；只需 JSON 子集，约 200 行即可覆盖并便于测试 |

## 8. 错误处理策略

| 场景 | 处理方式 | 用户可见行为 |
|---|---|---|
| 菜单输入非数字/越界 | 不抛异常，打印提示后重新等待输入 | 继续当前菜单 |
| `System.in` 到达 EOF | `ConsoleIO.readLine`/`readCommand` 返回 `null`；各菜单安全返回 | 打印"再见"并正常结束，退出码 `0` |
| 不存在的命令 | 打印该游戏的命令提示 | 不改变游戏状态 |
| 推箱子撞墙/推不动 | `MoveResult.blocked`，不产生新状态 | 提示"被挡住了"，棋盘不变 |
| 推箱子把箱子推入角落 | 正常执行移动，但 `hasCornerDeadlock` 为真 | 提示"本局已无法通关，可用 undo 撤销"，不强制结束 |
| 关卡编号非法 | 提示范围（1~关卡数） | 重新选择 |
| 五子棋坐标格式错误/越界/已占用 | `CoordinateParser.parse` 返回 `null` | 提示格式并重新输入，不消耗回合 |
| 关卡文本非法 | `LevelParser` 抛 `LevelFormatException`（带行列信息） | 关加载失败，由 `Main` 捕获后打印错误，退出码 `1` |
| 关卡资源缺失/索引为空 | `LevelLibrary` 抛 `IllegalStateException` | 打印错误，退出码 `1` |
| `.sol` 预计算解缺失 | `SokobanSolutions.load` 返回 `null` | `hint` 自动改用实时求解 |
| BFS 达到状态数/时间上限 | 返回 `SolveResult.Status.LIMIT_REACHED` | 提示"无解或搜索超限"，不返回半成品解 |
| 记录文件损坏 | 备份为 `records.corrupt-时间戳.json`，重建空文件 | 主菜单启动时提示已恢复 |
| 记录保存失败（只读磁盘等） | 捕获 `IOException`，记录 `lastSaveError` | 游戏继续，结算时提示保存失败 |
| AI 搜索超时 | 内部 `SearchTimeout` 异常中断当前层，保留上一层完整结果 | 正常落子，界面无异常 |
| 棋盘已满/无候选点 | 对局层判平局；AI 用中心点或任意空点兜底 | 正常结束对局 |
| 命令行参数错误 | 打印用法 | 退出码 `2` |
| 顶层未捕获异常 | `Main` 捕获 `RuntimeException` | 打印错误信息，退出码 `1` |

## 9. 扩展点

| 扩展方向 | 接入方式 |
|---|---|
| 新增游戏 | 新建 `com.sunyxc.games.<game>` 包，实现自己的菜单与对局类，在 `MainMenu` 增加一项；记录统一走 `GameRecord`/`RecordStore` |
| 新增关卡 | 在 `src/main/resources/levels/` 增加 `.sok` 并登记到 `index.txt`；`LevelLibrary` 按索引加载，无需改代码 |
| 更强的推箱子求解 | 替换/扩展 `SokobanSolver` 内部策略（A*/IDA*、冻结死锁、宏动作），对外仍返回 `SolveResult` |
| 更强的五子棋 AI | 替换 `AlphaBetaAi` 的候选排序/剪枝策略，或新增 MCTS/威胁空间实现；`GomokuGame` 只依赖"给定棋盘返回走法"的契约 |
| 存档与回放 | 五子棋棋谱（`Deque<Move>`）与推箱子步序均可序列化；`SokobanState` 不可变、`Board` 可复现，回放成本低 |
| 图形界面 | 新增 UI 层替换 `ConsoleIO` 的呈现职责；算法与状态类不依赖控制台，可原样复用 |
| 持久化格式升级 | `RecordStore` 集中处理 `version` 字段；换存储后端只需替换该实现 |
| 难度/规则扩展 | `AiLevel` 增加档位；`Board.SIZE` 目前为常量，如需自定义棋盘需把尺寸参数化（会波及评估窗口与 Zobrist，需同步测试） |

## 10. 设计模式与设计原则

| 设计手法 | 落点 | 收益 |
|---|---|---|
| 分层架构 | `cli → game → core` | 依赖单向、可独立测试、替换 UI 不影响算法 |
| 门面（Facade） | `ConsoleIO` 封装输入输出、EOF 与可选回显 | 游戏类不直接操作流，测试可注入输入输出 |
| 不可变值对象 | `SokobanState`、`GameRecord`、`Move`、`Level` | 便于哈希去重、历史快照、并发安全与断言 |
| 策略参数化 | `AiLevel` 枚举携带深度/时间/候选数 | 难度可配置，不写三份 AI |
| 工具类（私有构造） | `LevelParser`、`SokobanSolver`、`Json`、`Evaluator`、`GomokuJudge`、`Zobrist` | 无状态、易测试、避免无意义实例 |
| 受检异常 | `LevelFormatException` | 强制处理可预期的格式错误 |
| 异常转换 | 解析/加载异常 → 用户可读提示 + 退出码 | 对外一致，内部保留原因 |
| 模板方法思想 | 自研 `TestRunner` 以注解 + 反射收集测试 | 测试框架可扩展、零依赖 |

## 11. 设计检查清单

- [x] 包依赖单向，无环；
- [x] 算法类不依赖控制台，可独立测试；
- [x] 状态对象不可变（推箱子）或提供成对的可逆操作（五子棋）；
- [x] 所有外部输入（菜单、坐标、文件）都有失败路径；
- [x] 持久化格式带 `version`，损坏可恢复，写入原子化；
- [x] 颜色在重定向时自动关闭，日志可被测试脚本解析；
- [x] 构建不依赖第三方工具，JDK 11+ 可直接编译。
