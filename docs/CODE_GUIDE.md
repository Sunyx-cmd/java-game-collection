# 代码导读：从"看不懂"到"能讲清楚"

> 这份文档用大白话解释项目怎么跑、每个文件干什么、三条核心流程怎么走，以及答辩可能被问什么。
> 建议按顺序读，配合 `build.bat run` 实际玩一遍。

## 0. 先跑起来（5 分钟）

```powershell
cd D:\deepseek\java-game-collection
build.bat compile   # 编译
build.bat run       # 启动游戏
build.bat test      # 跑 58 个测试
```

游戏里：主菜单输入 `1` 玩推箱子，`2` 玩五子棋，`3` 看成绩，`0` 退出。

## 1. 一天看懂路线（建议按这个顺序读代码）

| 顺序 | 文件 | 看什么 |
|---|---|---|
| 1 | `cli/Main.java` | 程序从哪进来、怎么读命令行参数 |
| 2 | `cli/MainMenu.java` | 主菜单怎么循环、怎么分发到两个游戏 |
| 3 | `core/ConsoleIO.java` | 所有输入输出为什么集中在一个类里 |
| 4 | `core/Direction.java` | 一个枚举有多简单 |
| 5 | `sokoban/Level.java` + `LevelParser.java` | 关卡文本怎么变成程序里的地图 |
| 6 | `sokoban/SokobanState.java` | 推箱子的规则全在这个类里（核心） |
| 7 | `sokoban/SokobanGame.java` | 一局游戏怎么循环、怎么判通关 |
| 8 | `gomoku/Board.java` + `GomokuJudge.java` | 棋盘与"五连"怎么判 |
| 9 | `gomoku/AlphaBetaAi.java` | AI 怎么选点（核心，最难，先看流程再看细节） |
| 10 | `core/RecordStore.java` | 成绩怎么存成 JSON |

> 看不懂某个方法时，先看它的**方法名和注释**，再对照本文第 3 节的数据流，不要一上来抠每一行。

## 2. 项目地图（每个包一句话）

```
src/main/java/com/sunyxc/games/
├─ cli/      程序入口与菜单（只负责"问用户想玩什么"）
├─ core/     公共工具：控制台、方向、JSON、记录、统计、对齐
├─ sokoban/  推箱子：关卡、状态、BFS 求解、对局
└─ gomoku/   五子棋：棋盘、判胜、评估、AI、对局
```

| 类 | 一句话职责 |
|---|---|
| `Main` | 读参数、装配对象、进主菜单 |
| `MainMenu` | 主菜单循环，分发到推箱子/五子棋/统计/说明 |
| `ConsoleIO` | 统一读写控制台，处理 EOF 与回显 |
| `Direction` | 上下左右四个方向及按键映射 |
| `Json` | 手写的小型 JSON 解析/生成器 |
| `RecordStore` | 成绩文件的读写（损坏会自动备份重建） |
| `StatsService` | 把记录汇总成统计报表 |
| `TextAlign` / `DurationText` | 中文表格对齐 / 时长显示 |
| `ProjectInfo` | 项目名、作者、学号、版本号（**本人编写**） |
| `Level` / `LevelParser` / `LevelLibrary` | 关卡模型、文本解析、关卡列表 |
| `SokobanState` | 推箱子局面与移动规则（核心） |
| `SokobanSolver` | BFS 求最短解（核心） |
| `SokobanGame` / `SokobanConsole` | 一局推箱子的交互 / 选关菜单 |
| `Board` / `Stone` / `Move` | 五子棋棋盘、棋子、落子 |
| `GomokuJudge` | 判断是否五连 |
| `CoordinateParser` | 把 `8 8` / `H8` 解析成行列下标 |
| `PatternCounter` / `Evaluator` | 棋型打分 / 局面评估 |
| `AlphaBetaAi` / `AiLevel` | AI 搜索与难度参数 |
| `GomokuGame` / `GomokuConsole` | 五子棋对局流程 / 难度菜单 |
| `TestRunner` / `Assert` | 自研测试框架（不用 JUnit） |

## 3. 三条核心数据流

### 3.1 推箱子：按一次 `w` 发生了什么

```
MainMenu
  └─ SokobanConsole.run()            选关
       └─ SokobanGame.play()         一局循环：画棋盘 → 读命令 → 更新状态
            └─ SokobanState.move()   真正规则：能不能走？推没推箱子？步数+1
                 └─ 返回 MoveResult  新状态（旧状态不变，所以能 undo）
            └─ 如果 state.isSolved()  → 写成绩 + 结束
```

关键点：

- **状态不可变**：`move()` 不改旧状态，而是返回新状态；撤销只需要把旧状态取回来。
- **BFS 求解**：`SokobanSolver` 把"玩家位置 + 箱子集合"编码成字符串 key 去重，一层层扩展，第一次到达通关状态就是最短解。
- **死锁剪枝**：箱子被推进非目标角落就永远出不来，这种状态直接不搜。
- **hint**：优先读 `levels/*.sol` 里离线算好的解；没有就现场 BFS（有 2 秒/50 万状态上限）。

### 3.2 五子棋：AI 怎么决定下哪

```
GomokuGame.playHumanVsAi()
  ├─ 玩家输入坐标 → board.place() → GomokuJudge 判胜
  └─ AI 回合：AlphaBetaAi.chooseMove(board, WHITE)
       1. 能一步成五？ → 直接赢
       2. 对手能一步成五？ → 堵住
       3. 生成候选点（已有棋子周围 2 格）并按棋型分排序
       4. Minimax + α-β 搜索：假设双方都下最优棋，给每个候选点打分
       5. 迭代加深：先搜 2 层，再 4 层、6 层，时间用完就停
       6. 返回分数最高的点
```

关键点：

- **评估函数**：叶子节点用"5 格窗口"给局面打分（自己的棋型分 − 对手的棋型分）。
- **α-β 剪枝**：发现某分支不可能比已找到的更好就跳过，搜索快很多。
- **置换表**：用 Zobrist 哈希记录搜过的局面，换序到达同一局面时不重复搜。
- **三档难度**：简单=一步贪心，普通=2 层，困难=迭代加深到 6 层、2 秒预算。

### 3.3 成绩：一局结束后存了什么

```
GameRecord（一局：游戏、玩家、结果、步数、耗时、时间）
  └─ RecordStore.add()  → 追加到 data/records.json（临时文件 + 原子替换）
        └─ 主菜单 3 → StatsService.renderReport() 汇总打印
```

读坏文件时：自动改名为 `records.corrupt-时间戳.json`，然后从空记录重新开始，不会崩溃。

## 4. 关键概念白话版

| 名词 | 白话解释 | 代码位置 |
|---|---|---|
| 不可变对象 | 改它就生成新对象，旧对象不动，撤销和搜索都安全 | `SokobanState`、`Level` |
| 状态编码 | 把"玩家在哪、箱子在哪"拼成一个字符串当身份证，用来判重 | `SokobanState.key()` |
| BFS | 像水波一样一层层扩散，先到终点的一定是最短路线 | `SokobanSolver` |
| 死锁 | 箱子被推到角落后再也推不出来 | `isCornerBox()` |
| Minimax | 我走一步、假设对手走最好的一步，轮流传下去 | `AlphaBetaAi.minimax()` |
| α-β 剪枝 | 已经知道某步更差，就不用再往下算了 | `AlphaBetaAi.minimax()` |
| 迭代加深 | 先浅搜一遍拿到保底答案，再逐渐加深 | `searchBest()` |
| 置换表 | 记下算过的局面，下次直接查表 | `transposition` |
| Zobrist 哈希 | 给每个格子一个随机数，棋盘状态用异或算出一个指纹 | `Zobrist`、`Board` |
| 棋型 | 活四、冲四、活三这些"差一步就赢"的形状 | `PatternCounter` |
| 门面模式 | 把一堆复杂操作包成一个简单入口 | `ConsoleIO`、`RecordStore` |

## 5. 答辩可能被问的 10 个问题

1. **为什么用 BFS 不用 DFS/A\*？**
   BFS 每条边代价都是 1，第一次到终点就是最短；DFS 不保证最短，A* 要设计启发函数，本项目关卡小、用 BFS 最简单且可证明。
2. **怎么保证解是最短的？**
   BFS 逐层扩展；状态用 `key()` 去重，不会绕圈；第一次弹出通关状态时层数最小。
3. **状态爆炸怎么办？**
   去重 + 角落死锁剪枝 + 状态数上限（50 万）；`hint` 优先读预计算解，超限明确提示而不是卡死。
4. **为什么状态要不可变？**
   撤销直接保存旧对象；BFS 节点能安全共享；不用到处拷贝或担心被别的分支改掉。
5. **五子棋 AI 为什么能"看见"对手的杀招？**
   Minimax 会假设对手走最优；α-β 不改变结果只加速；评估函数给"活四/冲四"高分，所以它会去堵。
6. **α-β 剪枝会不会剪错？**
   不会。剪掉的分支在数学上不可能影响根节点的最终值；测试里的"必赢/必堵"用例验证了行为。
7. **置换表缓存什么？为什么不缓存所有结果？**
   缓存"精确值"；α-β 窗口收窄时得到的是上界/下界，缓存后复用会污染搜索，所以只缓存严格落在原始窗口内的结果。
8. **为什么困难难度更强？**
   搜索更深（6 层）+ 候选点按棋型排序，能看到"双三、双四"这类两步以上的威胁；时间预算保证不会卡住。
9. **程序崩溃/文件坏了怎么办？**
   输入 EOF 安全退出；记录损坏自动备份重建；关卡格式错误抛受检异常并提示。
10. **如果让你继续改进，你会做什么？**
    推箱子换 A*/宏动作、加冻结死锁；五子棋加威胁空间搜索、Killer 启发、开局库；做图形界面或存档回放。

## 6. 动手练习（从易到难）

1. 改提示文案：`HelpText.java`，运行看变化。
2. 加一关：复制一个 `.sok` 改地图，在 `levels/index.txt` 登记；运行 `SolutionGenerator` 生成 `.sol`（或让 `hint` 现场求解）。
3. 改推箱子棋盘符号：`SokobanGame.render()`，注意所有格子保持 2 字符宽。
4. 加一个命令：在 `SokobanGame.play()` 的 `switch` 里加 `case "solved"` 直接看答案。
5. 改 AI 难度：`AiLevel` 里的深度/时间/候选数，跑 `AiBenchmark` 对比。
6. 给 BFS 加统计：`SokobanSolver` 里记录"推动次数"和"扩展节点数"，在测试里打印。

每完成一个练习跑一次 `build.bat test`，通过后再继续。

## 7. 术语表

- **PSPACE-complete**：一类很难的问题；推箱子一般情况属于这类，所以大关卡不能靠暴力搜索。
- **启发式（heuristic）**：用经验规则估计"离目标还有多远"。
- **叶子节点**：搜索树最底层，没再往下展开，直接用评估函数打分。
- **剪枝**：提前放弃不可能更好的分支。
- **置换（transposition）**：不同走子顺序到达同一个局面。
- **GUI / CLI**：图形界面 / 命令行界面，本项目是 CLI。
