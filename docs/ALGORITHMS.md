# 算法详解（ALGORITHMS）

> 本文档解释 `java-game-collection` 中两个核心算法：推箱子的**广度优先搜索 + 死锁剪枝**，以及五子棋的**Minimax + α-β 剪枝 + 迭代加深 + 置换表**。
> 代码实现位于 `src/main/java/com/sunyxc/games/sokoban/` 与 `src/main/java/com/sunyxc/games/gomoku/`。
> 实测数据（节点数、耗时、解的长度）以 [TESTING.md](TESTING.md) 与 [IMPLEMENTATION_LOG.md](IMPLEMENTATION_LOG.md) 为准，本文只讨论算法与量级。

## 0. 两类搜索问题

| | 推箱子 | 五子棋 |
|---|---|---|
| 搜索类型 | 单智能体状态空间搜索 | 双人完全信息对抗搜索 |
| 状态 | 玩家位置 + 箱子分布 | 15×15 棋盘落子 |
| 目标 | 所有箱子在目标格 | 五连（或棋盘下满） |
| 核心算法 | BFS 求最短解 | Minimax + α-β + 迭代加深 + 置换表 |
| 关键优化 | 状态编码去重、角落死锁剪枝、状态/时间上限 | 候选点邻域与排序、时间预算、Zobrist 置换表 |
| 主要理论依据 | [1][2][4][5] | [3][6][7][8][9][10] |

## 1. 推箱子：BFS 求解

### 1.1 问题形式化

设关卡地形为网格，每个格子的地形 `tile(x, y)` 取值于 `{WALL, FLOOR, GOAL}`。一个状态定义为：

```
S = (p, B)
```

- `p`：玩家位置（一维编码 `pos = row * width + col`，且不是墙）；
- `B`：箱子位置集合，`B` 中每个位置互不相同、均不是墙。

步数与推动次数作为统计量附在状态上，但不参与"状态是否等价"的判定。目标测试：

```
goal(S) ⇔ 对任意 b ∈ B，tile(b) = GOAL
```

一次移动 `move(S, d)`（`d ∈ {UP, DOWN, LEFT, RIGHT}`）等价于：

1. 令 `q = p + d`；
2. 若 `tile(q) = WALL`，移动非法；
3. 若 `q ∈ B`：
   - 再令 `r = q + d`；
   - 若 `tile(r) = WALL` 或 `r ∈ B`，移动非法（箱子推不动或后面有箱子）；
   - 否则把箱子从 `q` 移到 `r`，玩家到 `q`，推动次数 +1；
4. 否则玩家到 `q`。

实现中越界坐标由 `Level.tileAt` 统一视为墙，因此"贴边"与"越界"用同一套逻辑处理，不需要在移动代码里到处判断边界。

### 1.2 为什么用 BFS

推箱子每一"步"（玩家移动一格）代价相同，是**无权图上的最短路径问题**。BFS 按层扩展，具有如下性质：

- **引理（层序性）**：BFS 中若状态 `u` 先于 `v` 出队，则 `dist(u) ≤ dist(v)`（初始状态距离为 0，每条边代价 1）。
- **定理（首次到达即最短）**：设 `t` 是 BFS 第一次出队的目标状态，则 `dist(t)` 等于从初始状态到任何目标状态的最短距离。

证明思路（对距离归纳）：BFS 维护"已发现集合" `parentKey`。假设所有距离小于 `k` 的状态都已被正确标记最短距离，则距离为 `k` 的状态只能通过距离 `k-1` 的状态扩展到达；BFS 在扩展完第 `k-1` 层后才扩展第 `k` 层，因此任一距离为 `k` 的状态首次被发现时距离恰为 `k`；目标状态第一次出队时，其距离即最短距离。文献 [1] 第 22 章给出了标准证明。

因此本项目对**小规模原创关卡**使用 BFS 精确求最短步数解；`.sol` 预计算解也由该求解器生成。若需要"最少推动次数"而非"最少步数"，则边权不再是 1（走路 0、推箱 1），可改用 0-1 BFS 或 Dijkstra——这属于扩展方向，不在当前实现范围内。

### 1.3 BFS 伪代码

```text
function solve(start, stateLimit, timeLimitMs):
    queue     := empty FIFO queue
    parentKey := { start.key() : null }         // 子状态键 -> 父状态键（兼作去重集合）
    parentDir := {}                              // 子状态键 -> 走向子状态的方向
    visited   := 0
    deadline  := timeLimitMs > 0 ? now() + timeLimitMs : never
    queue.add(start)

    while queue is not empty:
        if now() > deadline:                     // 时间上限保护
            return LIMIT_REACHED(visited, elapsed)

        s := queue.poll()
        visited := visited + 1

        if s.isSolved():                         // 出队时判胜 => 首次到达即最短
            return SOLVED(rebuild(s.key(), parentKey, parentDir), visited, elapsed)

        for dir in [UP, DOWN, LEFT, RIGHT]:
            r := s.move(dir)
            if not r.isMoved():
                continue                         // 撞墙 / 推不动
            n := r.state()
            if r.isPushed() and n.hasCornerDeadlock():
                continue                         // 角落死锁剪枝：只有推箱才可能造成死锁
            key := n.key()
            if key in parentKey:
                continue                         // 等价状态已访问
            if parentKey.size() >= stateLimit:   // 状态数上限保护
                return LIMIT_REACHED(visited, elapsed)
            parentKey[key] := s.key()
            parentDir[key] := dir
            queue.add(n)

    return UNSOLVABLE(visited, elapsed)
```

说明：求解器先入队起点、出队时才检查是否通关，因此"起点即通关"的空关卡也能正确返回空解；`visited` 统计的是**出队并扩展的状态数**，与 `SolveResult.visitedStates()` 对应。

### 1.4 状态编码与去重

BFS 必须回答"这个局面是否访问过"。实现上使用 `SokobanState.key()` 生成的**紧凑定长键**：

1. 每个位置用一维编码：`pos = row * width + col`（由 `Level.posOf` 提供）；
2. 键的第 1 个字符是**玩家位置** `playerPos`；
3. 其后是**升序排列**的箱子位置，逐个作为字符追加；
4. 键长度固定为 `1 + 箱子数`，直接作为 `HashMap<String, ...>` 的键。

例如玩家在位置 44、两个箱子在位置 25 和 45，则键是三个 `char` 组成的序列（玩家 44，箱子升序 25、45）。它看似字符串，实际是**定长字符序列**，每个 `char` 承载一个位置整数（位置编号小于 65536，实际关卡远小于此上限）。

编码正确性依赖两点：

- **箱子顺序必须规范化**：箱子在集合中是无序的，同一局面若因 `HashSet` 迭代顺序不同产生不同键，就会造成重复搜索。`key()` 先排序再追加，保证"同一局面 ⇒ 同一键"。
- **编码必须单射**：定长 + 位置值域小于 `char` 上限 + 排序，保证不同局面不会编码成同一个键。

求解器同时维护两张 `HashMap`：`parentKey`（子键 → 父键）既充当访问集合，又用于从目标状态反向回溯出方向序列；`parentDirection`（子键 → 方向）保存每一步的方向。相比把 `SokobanState` 直接放进 `HashSet`，字符串键更省内存、比较更快，也便于输出调试。

若追求更高性能，可把位置编码打包进 `long`（每格若干位）再哈希；本项目状态规模不需要这种优化，紧凑字符串键已足够。

### 1.5 死锁剪枝

**角落死锁（corner deadlock）**：若一个箱子被推到一个**非目标**的角落格（上/左或上/右或下/左或下/右均为墙），则这个箱子永远无法再被推动（推动需要箱子背后有空间，而角落的两个垂直方向都被墙封死），关卡必然不可解。

形式化地，对箱子位置 `b`（`tile(b) ≠ GOAL`），若 `b` 的上下方向至少有一面墙、左右方向也至少有一面墙：

```
(墙(b.up) 或 墙(b.down)) 且 (墙(b.left) 或 墙(b.right))
```

则 `b` 被卡死在角落，状态 `S` 是死状态，剪掉。实现位于 `SokobanState.isCornerBox(int pos)` 与 `SokobanState.hasCornerDeadlock()`：

```
function isCornerBox(pos):
    if pos not in boxes or level.isGoal(pos):
        return false
    blockedUp    := level.tileAt(pos.up)    = WALL
    blockedDown  := level.tileAt(pos.down)  = WALL
    blockedLeft  := level.tileAt(pos.left)  = WALL
    blockedRight := level.tileAt(pos.right) = WALL
    return (blockedUp or blockedDown) and (blockedLeft or blockedRight)
```

求解器**只在推动箱子之后**检查死锁（`if (r.isPushed() && n.hasCornerDeadlock())`）：普通走动不会改变箱子位置，不可能凭空产生死锁，这样可省去大量无意义的检测。

该剪枝是**安全**的：被剪掉的状态确实不可能到达目标，因此不会丢掉最优解。它计算代价低（O(箱子数)），在扩展前即可判定，能显著减少无效状态。文献 [5] 系统讨论了推箱子死锁识别与领域知识剪枝。

**更严格的冻结死锁**（多个箱子相互卡住、无法再移动，或 2×2 死锁模式）需要连通块分析，实现复杂度高；本项目按契约实现角落死锁，冻结死锁保留为扩展方向（见 [DESIGN.md](DESIGN.md) 第 9 节）。

### 1.6 预计算解与提示

每一关旁边提供 `.sol` 文件（位于 `src/main/resources/levels/<关卡id>.sol`），内容是 `SokobanSolver` 对该关初始状态求出的最短方向序列。文件以 `;` 开头的行为说明，其余行的 `w/a/s/d` 字符按顺序拼接即为完整解法（`SokobanSolutions.parse` 负责解析）。`hint` 命令优先读取预计算解：

- 预计算解存在：按当前步数取出剩余方向，直接给出下一步，响应快；
- 预计算解缺失或玩家已偏离预计算路径：实时求解，但受状态数上限（500,000，与整关求解一致）与 2 秒时间上限保护，超过上限则提示"暂无可用提示"。

`.sol` 存在的好处是：demo 时提示稳定、不依赖运行时机器性能，同时让求解器本身仍可被测试独立验证（解法由 BFS 离线生成，可被回放测试再次确认）。

### 1.7 复杂度

设关卡共有 `N` 个非墙格，箱子数为 `k`，则状态数上界为：

```
V ≤ N × C(N, k)          // 玩家位置 × 箱子分布
```

- 时间：BFS 为 `O(V + E)`，`E ≤ 4V`，故 `O(V)`；
- 空间：`O(V)`（队列 + 前驱表 + 方向表）；
- 编码/去重单次 `O(k log k)`（箱子排序）或 `O(k)`（若已有序）。

推箱子一般问题是 PSPACE-complete 的 [4]，`V` 随箱子数组合爆炸，因此"状态数上限"不是性能补丁而是**正确性边界**：超过上限时明确返回 `LIMIT_REACHED`，而不是返回错误解。实现默认状态数上限为 `SokobanSolver.DEFAULT_STATE_LIMIT`（500,000，内置最难关卡约需 35 万状态），并额外支持毫秒级时间上限（`hint` 等交互场景使用），二者任一触发即停止搜索。

### 1.8 正确性验证

| 测试 | 验证内容 |
|---|---|
| `SokobanStateTest` | 移动、推箱、撞墙、推箱入死角判定、撤销恢复、通关判定 |
| `SokobanSolverTest` | 内置关卡均可解；解可逐步回放且每步合法；解长度与 BFS 最优性一致 |
| `LevelParserTest` | 合法关卡解析；重复玩家、箱数不等、非法字符报错 |

"解可回放"是最强的端到端验证：从初始状态出发依次执行解中的方向，必须每一步合法，最终恰好通关，且中间不出现重复状态。

## 2. 五子棋：Minimax + α-β 剪枝

### 2.1 博弈树与两层评分

五子棋是双人、完全信息、零和、确定性的回合制游戏。设 AI 执白、玩家执黑：

- **极大层**：轮到 AI，选择使评估值最大的走法；
- **极小层**：轮到玩家，选择使评估值最小的走法。

本项目的评分分成两层，各司其职：

1. **叶子评估 `Evaluator.score(board, me)`**：搜索到达深度上限时，用"五格窗口"统计局面分，返回从 `me` 视角看的分值（见 2.7）。
2. **单点棋型 `PatternCounter.pointScore(board, row, col, stone)`**：用于**候选点排序**，估计"若某颜色落在该空点"的价值（见 2.7 的棋型表）。它不参与叶子评估，但决定先搜哪些走法，直接影响 α-β 剪枝率。

评估值统一从 AI 视角返回（`me` 固定为 AI 的颜色）；极大/极小只影响取最大还是取最小。

### 2.2 Minimax / α-β 伪代码

`alpha` 为"当前节点已知能保证的下界"，`beta` 为"上界"。极大层若某子节点返回值 `≥ beta`，父节点（极小层）不会选择该分支，可立即剪枝；极小层对称。

```text
function minimax(board, toMove, me, depth, alpha, beta):
    if timeout: throw SearchTimeout
    if depth <= 0: return Evaluator.score(board, me)
    if board.isFull(): return 0

    maximizing := toMove == me
    key := board.zobristKey() ^ (maximizing ? SIDE_KEY : 0)
    if transposition has key with entry.depth >= depth:
        return entry.score

    moves := generateCandidates(board, toMove, aiLevel.innerCandidates)
    // 已按"己方进攻分 × 2 + 对手防守分"降序排序

    best := maximizing ? -INF : +INF
    alphaStart := alpha
    betaStart := beta
    cutoff := false
    for move in moves:
        board.place(move, toMove)
        if GomokuJudge.isWinningMove(board, move):
            score := maximizing ? WIN_SCORE - depth : -WIN_SCORE + depth
        else:
            score := minimax(board, toMove.opposite(), me, depth - 1, alpha, beta)
        board.remove(move)

        if maximizing:
            best := max(best, score)
            alpha := max(alpha, best)
        else:
            best := min(best, score)
            beta := min(beta, best)

        if alpha >= beta:                     // α-β 剪枝
            cutoff := true
            break

    // 只缓存"精确值"：必须严格落在本次搜索的原始窗口内
    if not cutoff and best > alphaStart and best < betaStart:
        transposition.put(key, Entry(depth, best))
    return best
```

根节点单独处理（`searchRoot`）：先尝试每个候选点，若直接成五则记为 `WIN_SCORE`，否则调用 `minimax`；记录最高分走法。AI 在进入搜索前还会做两步确定性检查：

1. **一步成五**：遍历候选点，若 AI 落子即胜，直接返回；
2. **堵对手成五**：扫描对手的一步成五点，有则堵（取棋型分最高的堵点）。

因此"能赢必赢、对手要赢必堵"不依赖搜索深度，任何难度都成立（简单难度也保留这两步检查）。

### 2.3 剪枝正确性

α-β 剪枝只跳过"不可能影响根节点最终选择"的分支。以极大层为例：当前节点的下界已经是 `alpha`，而其父节点（极小层）当前上界为 `beta`。若 `alpha ≥ beta`，说明父节点已经有不超过 `beta` 的更优选择，不会再选择当前分支，因此本节点剩余子节点可以安全跳过。

Knuth 与 Moore 证明了：**无论走法排序如何，α-β 返回的根值都与完整 Minimax 相同**；走法排序只影响剪枝率，不影响正确性 [7]。这与 [6] 中的标准论述一致。

实现中的一个细节是：**只有结果严格落在本次搜索原始 `[alphaStart, betaStart]` 窗口内时，才把节点写入置换表**：

```text
if not cutoff and best > alphaStart and best < betaStart:
    transposition.put(key, Entry(depth, best))
```

原因是搜索过程中 `alpha/beta` 会被不断收窄，节点返回的 `best` 可能只是"上界/下界"而非精确值；若直接复用会污染后续搜索。早期实现只判断"未剪枝"就缓存，导致困难难度出现"越深越弱"的问题，修正后 HARD 才稳定强于 NORMAL（详见 [IMPLEMENTATION_LOG.md](IMPLEMENTATION_LOG.md) 第 4.4 节）。本项目采用"只缓存精确值"的保守策略，宁可少命中也不缓存错误值。

### 2.4 迭代加深与时间预算

普通/困难难度采用**偶数层迭代加深**：从深度 2 开始，每次加 2，困难难度迭代到深度 6（代码另设 8 的硬上限），或直到时间预算耗尽。搜索中每个节点检查 `deadlineNanos`，超时立即抛出内部 `SearchTimeout` 异常向上回卷；外层捕获后**丢弃当前这一层的不完整结果**，保留上一层完整结果：

```text
function chooseMove(board, me):
    if 棋盘为空: return 天元
    if 一步成五: return 该点
    if 对手一步成五: return 堵点
    if level.depth == 0: return pickGreedy(candidates)   // 简单难度
    return searchBest(board, me)

function searchBest(board, me):
    transposition.clear()
    deadline := now() + level.timeBudgetMs
    best := first candidate
    for depth in [2, 4, 6, ... up to min(level.depth, 8)]:
        try:
            candidate := searchRoot(board, me, depth)
        catch SearchTimeout:
            break                    // 丢弃不完整的一层
        best := candidate
        if now() >= deadline: break
    return best
```

三档难度的实际参数（定义在 `AiLevel`）：

| 难度 | 深度 | 时间预算 | 根候选数 | 内部候选数 | 行为 |
|---|---|---|---|---|---|
| `EASY` 简单 | 0 | 80 ms | 6 | 4 | 一步成五/必堵后，在前三候选中 70% 取最优、30% 随机（固定种子，可复现） |
| `NORMAL` 普通 | 2 | 500 ms | 10 | 8 | 深度 2 α-β，能看一步交换 |
| `HARD` 困难 | 6 | 2000 ms | 12 | 10 | 迭代加深 2 → 4 → 6，能识别双三/双四等复合威胁 |

时间预算是"单步思考上限"而不是"固定等待时间"：如果搜索提前完成，AI 会立即落子；`AiLevel.timeBudgetMs()` 只是安全阀。迭代加深的思想来自 [3]。

### 2.5 候选点生成与排序

15×15 棋盘共 225 个空点，若每层全展开，深度 6 的分支因子不可接受。本项目采用**邻域裁剪**：

1. 若棋盘为空，直接落天元（`(7,7)`，即 `H8`）；
2. 否则只考虑**周围 2 格内已有棋子**的空点（`Board.hasNeighbor(row, col, 2)`），既紧贴已有棋形，又留出做棋空间；
3. 对每个候选点计算 `PatternCounter.pointScore`：
   - `attack` = 己方落在该点的棋型分；
   - `defend` = 对手落在该点的棋型分；
   - 排序分 = `attack * 2 + defend`（进攻略优先于防守）；
4. 按排序分降序取前 `rootCandidates()` / `innerCandidates()` 个。

排序（越可能好的越先搜索）能显著提高 α-β 剪枝率 [7][10]。排序只是优化：即使排序很差，α-β 结果依然正确，只是访问节点更多。

### 2.6 置换表与 Zobrist 哈希

同一局面可能在搜索中以不同落子顺序到达（五子棋换序局面非常多）。置换表（transposition table）缓存"局面 → 已知搜索结果"，避免重复搜索。

- **Zobrist 哈希**：为每个 `(位置, 棋子颜色)` 组合预生成一个 64 位随机数；局面哈希 = 所有棋子随机数的异或和。`Board.place/remove` 时异或对应随机数，`O(1)` 增量更新 [9]。
- **固定种子**：随机数用固定种子 `2026-12-06` 生成，保证同一程序不同运行之间哈希稳定，便于调试与复现。
- **区分行棋方**：棋盘哈希本身只含棋子分布，不含"轮到谁走"；搜索用 `key = board.zobristKey() ^ (maximizing ? SIDE_KEY : 0)`，把极大/极小层区分开，避免不同层的同局局面混用。
- **表项**：保存搜索深度与精确分值；命中条件为 `entry.depth >= depth`。
- **精确值条件**：只有未剪枝、且结果严格落在本次搜索原始 `[alphaStart, betaStart]` 窗口内的值才写入；剪枝边界值只代表上界/下界，不能复用。
- **替换与容量**：条目数超过 `TT_LIMIT`（200,000）时清空整表，防止内存无限增长；每次进入搜索（`searchBest`）时也清空，避免跨局/跨步污染。
- **风险**：64 位哈希碰撞概率极低，但不为零；若发生只可能导致某条分支的分数略有偏差，不影响合法性（走法仍经棋盘校验）。

与标准实现相比，本项目没有使用"下界/上界"标记（只缓存精确值），因此置换表的命中率不是最优，但实现更简单、更不易出错；带边界标志的置换表属于改进方向。

### 2.7 评估函数与棋型表

#### 2.7.1 叶子评估：五格窗口权重

`Evaluator.score(board, me)` 对四个方向（横、竖、正斜、反斜）枚举所有长度为 5 的窗口：

1. 若窗口内同时有双方棋子，该窗口无价值，跳过；
2. 否则统计窗口内 `me` 的棋子数 `k`，按权重表累加；
3. 同样统计对手的窗口分，最终 `score = 己方窗口分 - 对手窗口分 × 1.0`（`DEFENSE_FACTOR = 1.0`，进攻与防守对称计分；早期版本用 1.2，实测困难难度过于保守，见 [IMPLEMENTATION_LOG.md](IMPLEMENTATION_LOG.md) 第 4.4 节）；
4. 结果饱和到 `int` 范围，避免溢出。

窗口权重表（`Evaluator.WINDOW_WEIGHTS`）：

| 窗口内己方棋子数 | 0 | 1 | 2 | 3 | 4 | 5 |
|---|---|---|---|---|---|---|
| 权重 | 0 | 10 | 100 | 1,000 | 10,000 | 1,000,000（`FIVE_SCORE`） |

这个评估不做棋型状态机（不区分活四/冲四），只按"窗口里有多少颗自己的子"给非线性分数；优点是实现简单、速度快，缺点是棋感较粗，靠搜索深度和候选排序弥补。

#### 2.7.2 单点棋型分：成五 / 活四 / 冲四 / 活三 / 眠三 / 活二

`PatternCounter.pointScore` 假设某颜色落在空点后，对四个方向分别统计"连续同色长度"与"两端是否为空"，再查表得分，四方向求和。棋型分值表（`PatternCounter.patternScore`）：

| 棋型 | 连续长度 | 开放端数 | 分值 | 说明 |
|---|---|---|---|---|
| 成五 | ≥ 5 | — | 10,000,000 | 直接获胜，最高优先 |
| 活四 | 4 | 2 | 1,000,000 | 两端均可延伸，对方无法同时堵 |
| 冲四 | 4 | 1 | 100,000 | 仅一端可延伸，对方必须应手 |
| 活三 | 3 | 2 | 50,000 | 下一手可成活四 |
| 眠三 | 3 | 1 | 5,000 | 威胁较小 |
| 活二 | 2 | 2 | 1,000 | 布局价值 |
| 眠二 | 2 | 1 | 200 | 接近无效 |
| 活一 | 1 | 2 | 20 | 占位价值 |
| 眠一 | 1 | 1 | 5 | 边缘价值 |
| 死型 | — | 0 | 0 | 两端被堵，无延伸价值 |

测试 `EvaluatorTest` 断言的关键序关系为：**成五 > 活四 > 冲四 > 活三**，对应契约第 5 节的评估序要求。

补充说明：

- **双三、四三等组合威胁**：本实现通过各方向分值累加与搜索深度自然体现，不单独建组合棋型表；这是教学级实现的简化。
- **跳子棋型**（如 `X_XX`）不被单点棋型识别，由搜索深度弥补；这是评估函数的主要局限之一。
- **三套分值刻度**：叶子评估的 `FIVE_SCORE = 1,000,000`、AI 的 `WIN_SCORE = 5,000,000`、棋型表的成五 `10,000,000` 分别服务于"叶子评估 / 搜索胜负 / 候选排序"，互不冲突；搜索层的胜负分始终高于任何普通评估值，保证"能赢的分支"不会被误判为劣势。

### 2.8 判胜

`GomokuJudge.isWinningMove(board, row, col)` 只从**最后一手**出发判断，不扫描全盘：

1. 取最后落子的颜色 `c` 与坐标 `(r, c)`；
2. 对四个方向 `(0,1) (1,0) (1,1) (1,-1)`：沿正方向计数连续 `c` 的棋子数 `a`，沿反方向计数 `b`；
3. 若某方向 `a + b + 1 ≥ 5`，判胜（长连也判胜，符合无禁手规则）。

`Board.get` 对越界返回 `EMPTY`，因此边界判断不需要额外特判，也不会数组越界。单次判胜最多 4×15 次比较，优于全盘扫描；`hasWinner` 仅用于测试与观战场景的整盘检查。

### 2.9 复杂度与性能量级

- 设分支因子为 `b`（困难难度根节点 ≤ 12、内部节点 ≤ 10），搜索深度为 `d`（困难难度 ≤ 6，代码硬上限 8）；
- 无剪枝：`O(b^d)` 个节点；
- α-β 最佳情况（走法排序理想）：约 `O(b^(d/2))` [7]；
- 每个叶节点评估为 `O(4 × N × N × 5)` 级别的窗口扫描（15×15 棋盘下约数千次格子访问）；
- 置换表把重复局面的搜索次数降为一次；
- 空间：递归栈 `O(d)` + 置换表 `O(访问节点数)`，置换表条目上限 200,000；
- 时间：由 `AiLevel.timeBudgetMs()` 硬性限制（困难 2 秒），超时自动回退到上一层结果。

实测参考（完整数据见 [TESTING.md](TESTING.md) 第 5 节）：困难难度对简单/普通均保持全胜，固定种子基准中平均每手约 236–342 ms、平均完成深度约 5；推箱子 8 关最短解为 2/10/7/17/15/16/23/36 步，最难的 07 关约 35 万状态、0.5 秒。不同机器会带来数值差异，但量级关系（困难 > 普通 > 简单）稳定。

## 3. 两类算法的对比与工程取舍

| 维度 | 推箱子 BFS | 五子棋 α-β |
|---|---|---|
| 最优性 | 最短步数**最优** | 非全局最优，深度受限的启发式最优 |
| 完备性 | 状态上限内完备 | 非完备（受深度/时间/候选裁剪限制） |
| 状态复用 | 不可变状态 + 键去重 | 可变棋盘 + 落子/撤销回溯 |
| 剪枝依据 | 死锁（可证明的不可解） | α-β 边界（不影响根值） |
| 缓存 | 访问键集合 + 父指针 | 置换表 + Zobrist |
| 失败模式 | 状态/时间超限返回"未解" | 时间耗尽返回上一层完整结果 |
| 可复现性 | 解确定且最短 | 困难/普通确定；简单难度固定种子可复现 |

工程上的共同点：**先保证结果正确、再优化性能**。推箱子先保证"解可回放、确实通关"，五子棋先保证"合法走法、能堵必堵、能赢必赢"，性能优化都在测试保护下进行。

## 4. 正确性验证思路

1. **单元测试**：状态移动、解析、判胜、评估序、AI 必杀/必堵等（见 [TESTING.md](TESTING.md)）。
2. **回放验证**：求解器输出的解逐步执行，必须每步合法并最终通关；这是对 BFS 与状态转移的联合验证。
3. **最优性验证**：对已知最短解的关卡，比较 BFS 解长度（测试中预置期望值由求解器与人工核对共同确定）。
4. **AI 行为验证**：构造"AI 一步成五"与"玩家一步成五"局面，断言 AI 必下/必堵；连续多局 AI 对局能正常结束、不出现非法落子或越界。
5. **稳定性验证**：输入 EOF、非法坐标、满盘等边界场景，程序正常退出且退出码正确。

## 5. 参考文献

本文引用的文献编号与 [REFERENCES.md](REFERENCES.md) 一致：

- [1] Cormen 等，《算法导论》——BFS 与复杂度分析；
- [2] Hart, Nilsson, Raphael（1968）——A* 与启发式搜索背景；
- [3] Korf（1985）——迭代加深；
- [4] Culberson（1998）——Sokoban PSPACE-complete；
- [5] Junghanns & Schaeffer（2001）——Sokoban 领域知识与死锁；
- [6] Russell & Norvig（2020）——博弈树、Minimax、α-β；
- [7] Knuth & Moore（1975）——α-β 剪枝分析；
- [8] Allis（1994）——五子棋/连珠搜索；
- [9] Zobrist（1970）——Zobrist 哈希；
- [10] Reinefeld（1993）——节点排序对搜索效率的影响。
