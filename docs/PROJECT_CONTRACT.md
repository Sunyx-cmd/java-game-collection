# 项目实现契约（内部设计文档，供文档撰写与评审使用）

> 状态：v1.1（2026-12-06 冻结）。实现若与此契约不一致，以 `src/main/java` 实际代码为准，并在交付前同步修订本文档。

## 1. 项目定位

- 仓库名：`java-game-collection`
- 中文名：推箱子与五子棋 —— 推箱子与五子棋
- 课程：2026 学年第二学期 Java 编程期末项目
- 目标难度：**中档**（功能完整、结构清晰、文档完整；不做联网/数据库/复杂框架，但算法与工程质量明显高于普通作业）
- 运行形态：纯**控制台**应用，单一入口，一个 Java 进程内两个游戏
- 技术约束：**仅使用 JDK，零第三方依赖**；JDK 17（`javac 17.0.21`）实测通过；代码按 Java 11 语法兼容编写（不使用 record、switch 表达式、文本块），便于在旧教学环境编译
- 源码包根：`com.sunyxc.games`

## 2. 仓库结构（交付时）

```
java-game-collection/
├─ README.md                    # 主文档：完整满足课程 10 项内容要求
├─ LICENSE                      # MIT，版权归作者
├─ .gitignore / .gitattributes
├─ .github/workflows/build.yml  # GitHub Actions：Linux + Windows 双平台构建测试
├─ build.ps1 / build.bat        # Windows 构建/测试/运行/打包（bat 用于绕过执行策略）
├─ build.sh                     # macOS/Linux 同等功能
├─ run.bat / run.sh             # 已编译后直接启动
├─ docs/
│  ├─ PROJECT_CONTRACT.md       # 本文件（内部契约）
│  ├─ DESIGN.md                 # 程序设计：分层架构、类图、时序图、数据结构
│  ├─ ALGORITHMS.md             # 算法说明：BFS、α-β、迭代加深、置换表、评估函数
│  ├─ IMPLEMENTATION_LOG.md     # 实施过程、问题与解决、验收流程
│  ├─ TESTING.md                # 测试策略、用例清单、真实实测结果
│  └─ REFERENCES.md             # 参考文献与引用声明
├─ src/main/java/com/sunyxc/games/...
├─ src/test/java/com/sunyxc/games/...
├─ src/main/resources/levels/   # 8 个原创关卡 .sok + 预计算最短解 .sol
├─ docs/images/                 # 6 张真实运行截图 PNG
└─ tools/CaptureScreenshots.java# 控制台文本渲染 PNG 的开发工具
```

## 3. 模块与类职责

### 3.1 `com.sunyxc.games.core`（公共层）

| 类 | 职责 |
|---|---|
| `Ansi` | ANSI 颜色常量与启用开关；重定向/CI 时自动关闭颜色 |
| `ConsoleIO` | 统一输入输出封装：UTF-8、EOF 安全、`-Dsunyxc.echo=true` 回显、Locale 格式化 |
| `Direction` | 四方向枚举：`dx/dy`、`key()`、`arrow()`、`opposite()`、`fromKey/fromWord` |
| `Json` | 零依赖 JSON 解析/序列化（对象、数组、字符串、数字、布尔、null，含转义） |
| `GameRecord` | 单局记录：game/player/result/detail/moves/durationMs/timestamp |
| `RecordStore` | `data/records.json` 读写；临时文件原子替换；损坏文件自动备份重建 |
| `StatsService` | 汇总统计：总场次、各游戏胜负、胜率、最少步数、最近 5 局 |
| `TextAlign` | 按显示宽度（CJK=2 列）对齐中英混排表格 |
| `DurationText` | 时长格式化：<1s 显示 ms，否则显示秒 |

### 3.2 `com.sunyxc.games.sokoban`（推箱子）

| 类 | 职责 |
|---|---|
| `Tile` | 地形枚举：`WALL / FLOOR / GOAL` |
| `Level` / `LevelParser` / `LevelFormatException` | 不可变关卡模型；`.sok` 文本解析与合法性校验（唯一玩家、箱数=目标数） |
| `LevelLibrary` | 从 classpath/目录按 `index.txt` 顺序加载 8 关 |
| `SokobanState` / `MoveResult` | 不可变局面（玩家 + 箱子集合 + 步数/推动数）；移动/推箱/阻挡；角落死锁判定 |
| `SokobanSolver` / `SolveResult` | BFS 求最短移动步数解；状态 `char` 编码去重、角落死锁剪枝、时间/状态上限 |
| `SokobanSolutions` | 预计算 `.sol` 解的加载、解析与生成 |
| `SokobanGame` / `SokobanConsole` | 单局交互（移动/undo/restart/hint/quit、死局提醒、通关记录）与关卡菜单 |

### 3.3 `com.sunyxc.games.gomoku`（五子棋）

| 类 | 职责 |
|---|---|
| `Stone` / `Move` | 棋子颜色、落子（行/列/颜色，`H8` 标签） |
| `Board` | 15×15 可变棋盘：落子/撤销、Zobrist 增量哈希、邻域检查、深拷贝 |
| `GomokuJudge` | 四方向五连判定（长连亦胜）、整盘胜者扫描 |
| `PatternCounter` | 单点棋型分：连子长度 + 空端 → 成五/活四/冲四/活三/眠三/活二… |
| `Evaluator` | 五格窗口扫描局面评估（双方窗口分差，防守系数 1.0） |
| `Zobrist` | 固定种子的棋子-位置随机数表 |
| `AiLevel` | 难度：EASY(0 层/80ms/6/4)、NORMAL(2 层/500ms/10/8)、HARD(6 层/2000ms/12/10) |
| `AlphaBetaAi` | 必胜/必防检查 → 候选点生成排序 → Minimax + α-β + 迭代加深 + 置换表（仅缓存精确值） |
| `GomokuGame` / `GomokuConsole` | 人机对战、AI 观战、悔棋/重开、落子耗时展示、记录写入；难度菜单 |

### 3.4 `com.sunyxc.games.cli`（入口）

| 类 | 职责 |
|---|---|
| `Main` | 入口：参数解析（`--no-color`、`--data-dir=`、`--version`、`--help`）、装配、异常兜底 |
| `MainMenu` | 主菜单：推箱子 / 五子棋 / 统计 / 说明 / 退出；玩家名；非法输入与 EOF |
| `HelpText` | 帮助文本（规则、命令、坐标、难度说明） |

## 4. 关键约定

- 坐标输入：五子棋 `行 列`（1 起）或 `H8`；推箱子 `w/a/s/d`（或 up/down/left/right、中文方向）。
- 推箱子命令：`undo/restart/hint/quit`；五子棋命令：`undo/restart/quit`。
- 关卡格式：`#` 墙、`@` 玩家、`+` 玩家在目标、`$` 箱子、`*` 箱子在目标、`.` 目标、空格地板；`;` 开头为元数据。
- 每关一份 `.sol` 预计算最短解（由 `SolutionGenerator` 用 BFS 生成），`hint` 优先读取。
- `data/records.json`：`{"version":1,"records":[{...}]}`；损坏时备份为 `records.corrupt-时间戳.json`。
- 退出码：正常 `0`；参数错误 `2`；内部异常 `1`。
- 无网络、无数据库、无第三方库；代码与文档初版由 AI 编程助手生成，作者贡献与逐文件状态见 `docs/AI_USAGE.md`；未复制网络/开源代码，关卡与截图为原创/真实产出。

## 5. 测试与验收（实测）

- 自研反射测试框架：11 个测试类、**61 个用例、全部通过**（约 1.2 秒）。
- 覆盖：方向、JSON、关卡解析、状态移动/死锁、BFS 全关卡可解与解回放、判胜、棋型序、AI 必胜/必防、记录持久化与损坏恢复、统计报表。
- 求解器：8 关最短解 2/10/7/17/15/16/23/36 步；最难 07 关约 35 万状态、0.5 秒。
- AI 基准：HARD 对 EASY 3:0、对 NORMAL 2:0；NORMAL 对 EASY 3:0；HARD 执白亦胜 NORMAL 执黑（先手优势的体现）。
- 构建：`build.bat compile/test/run/package`、`./build.sh` 对应任务；`package` 产出 `dist/java-game-collection.jar`。

## 6. README 必须覆盖的课程要求（逐条对应）

1. 项目主题与选择理由；2. 相关研究；3. 程序设计；4. 实现；5. 程序运行与结果；
6. 结果分析与讨论；7. 参考文献；8. 源代码与注释说明；9. 附加材料；10. 原创性与引用声明。

## 7. 文档风格要求

- 中文为主，术语保留英文；README 末尾附 English Summary（≤15 行）。
- Mermaid 图（类图/流程图/时序图）在 GitHub 原生渲染；命令示例给 Windows 与 Unix 双版本。
- 所有实测数字以 `docs/TESTING.md` 为准，不得编造；截图来自真实运行输出，可由 `tools/CaptureScreenshots.java` 复现。
- 截图文件：`screenshot-main-menu.png`、`screenshot-sokoban.png`、`screenshot-gomoku.png`（人机对战**中盘**退出）、`screenshot-ai-vs-ai.png`（AI 完整对局终局）、`screenshot-stats.png`、`screenshot-tests.png`。
