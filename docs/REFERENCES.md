# 参考文献与引用声明

> 本文档列出项目文档（`README.md`、`docs/DESIGN.md`、`docs/ALGORITHMS.md`）中引用的全部资料。
> 正文引用编号与本文件编号一一对应。所有条目均为真实出版或可公开查证的书籍、论文与官方文档；
> 本项目未使用任何无法核实的链接，也没有从上述资料中直接复制代码。

## 引用编号对照

| 编号 | 资料 | 在本项目中的用途 |
|---|---|---|
| [1] | 《算法导论》 | BFS 图搜索、最短路径性质、复杂度分析 |
| [2] | A* 原始论文 | 启发式搜索与 BFS 的关系、最优性条件 |
| [3] | 迭代加深原始论文 | 五子棋 AI 的迭代加深与时间预算 |
| [4] | Sokoban PSPACE-complete 论文 | 推箱子问题计算复杂度的界定 |
| [5] | Sokoban 领域知识论文 | 死锁剪枝与单智能体搜索优化 |
| [6] | 《人工智能：一种现代的方法》 | 博弈树、Minimax、α-β 剪枝 |
| [7] | α-β 剪枝分析论文 | 剪枝正确性、复杂度上界 |
| [8] | 五子棋/连珠求解博士论文 | 五子棋搜索、威胁空间与棋型概念 |
| [9] | Zobrist 哈希技术报告 | 置换表键与增量式哈希 |
| [10] | IDA* 节点排序论文 | 候选点排序对搜索效率的影响 |
| [11] | OpenJDK 17 API 文档 | Java 标准库 API 使用依据 |
| [12] | 《设计模式》 | 分层、门面、策略等设计思想 |

---

## 详细条目

### [1] 算法与图搜索基础

**Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C. (2009). _Introduction to Algorithms_ (3rd ed.). MIT Press.**

中文常译《算法导论》。本书第 22 章系统给出广度优先搜索（BFS）的算法框架、正确性证明与 `O(V + E)` 复杂度分析，并讨论了 BFS 求无权图最短路径的最优性。
**本文用到了什么：** 推箱子求解器采用 BFS 求最短解，其"逐层扩展 ⇒ 首次到达目标即为最短"的论证、队列与访问集合的复杂度分析均以本书为理论依据；同时借鉴了本书对图搜索中"已访问集合"作用的说明。

### [2] 启发式搜索

**Hart, P. E., Nilsson, N. J., & Raphael, B. (1968). A formal basis for the heuristic determination of minimum cost paths. _IEEE Transactions on Systems Science and Cybernetics_, 4(2), 100–107.**

A* 算法的原始文献，给出了启发式函数、可采纳性（admissibility）与最优性的形式化定义。
**本文用到了什么：** 用于说明"BFS 是启发式项恒为 0 的特例"，以及为什么在本项目的小规模关卡上直接使用 BFS 即可保证最优，而不必引入 A* 的启发式设计；同时为"改进方向"中引入启发式搜索提供依据。

### [3] 迭代加深

**Korf, R. E. (1985). Depth-first iterative-deepening: An optimal admissible tree search. _Artificial Intelligence_, 27(1), 97–109.**

提出迭代加深（iterative deepening）思想：以逐层增加的深度上限反复进行深度优先搜索，在保持最优性的同时把空间复杂度控制在深度线性量级。
**本文用到了什么：** 五子棋 AI 的"迭代加深 + 时间预算"策略直接来源于此；本文用该思想解释为什么在有限时间内总是先拿到较浅深度的完整结果，再逐步加深。

### [4] 推箱子的计算复杂度

**Culberson, J. (1998). Sokoban is PSPACE-complete. In _Proceedings of the International Conference on Fun with Algorithms (FUN'98)_ (pp. 65–76).**

证明了推箱子（Sokoban）的一般判定问题是 PSPACE-complete 的，说明不存在已知的多项式时间通用求解算法。
**本文用到了什么：** 用于界定项目的算法定位——对课程规模的小关卡使用 BFS 精确求解，并通过状态去重、死锁剪枝和状态数上限保护来控制搜索规模；同时提醒读者不要期望该求解器能处理任意大的关卡。

### [5] 推箱子的领域知识与死锁

**Junghanns, A., & Schaeffer, J. (2001). Sokoban: Enhancing general single-agent search methods using domain knowledge. _Artificial Intelligence_, 129(1–2), 219–251.**

系统研究了如何把推箱子领域知识（死锁识别、宏动作、推箱顺序约束等）融入通用单智能体搜索，显著提升求解效率。
**本文用到了什么：** 本项目的角落死锁检测（箱子被推入非目标角落即不可逆）直接受该文启发；该文关于"状态空间爆炸与剪枝必要性"的讨论也用于解释本项目设置状态数上限的原因。

### [6] 人工智能教材中的博弈搜索

**Russell, S., & Norvig, P. (2020). _Artificial Intelligence: A Modern Approach_ (4th ed.). Pearson.**

经典人工智能教材，其中对抗搜索（adversarial search）一章完整讲解了 Minimax、α-β 剪枝、评估函数、迭代加深与置换表等博弈搜索技术。
**本文用到了什么：** 五子棋 AI 的整体框架（博弈树、极大极小、α-β 剪枝、评估函数、候选走法生成）以该书为教科书级依据；文档中的术语与伪代码风格也参照该书。

### [7] α-β 剪枝的理论分析

**Knuth, D. E., & Moore, R. W. (1975). An analysis of alpha-beta pruning. _Artificial Intelligence_, 6(4), 293–326.**

对 α-β 剪枝进行了严格的数学分析，给出了剪枝不影响最终结果（在走法排序任意时仍得到 Minimax 值）的证明，以及最佳情况下复杂度约为 `O(b^(d/2))` 的结论。
**本文用到了什么：** 用于说明本项目 α-β 实现的正确性依据，以及走法排序（候选点排序）为何能显著提高剪枝效率；[ALGORITHMS.md](ALGORITHMS.md) 中的剪枝条件与复杂度推导参照该文。

### [8] 五子棋（连珠）的求解与搜索

**Allis, L. V. (1994). _Searching for Solutions in Games and Artificial Intelligence_ (PhD thesis). University of Limburg, Maastricht.**

博士论文，系统讨论了五子棋/连珠的搜索方法（包括威胁空间搜索），并给出了五子棋（Gomoku）先手必胜的求解结果。
**本文用到了什么：** 用于说明五子棋作为完全信息博弈已被严格求解，本项目实现的是教学级 α-β AI，而非追求棋力上限；文中关于棋型、威胁与候选点筛选的讨论为评估函数与候选生成提供背景。

### [9] Zobrist 哈希

**Zobrist, A. L. (1970). _A New Hashing Method with Application for Game Playing_ (Technical Report 88). Computer Sciences Department, University of Wisconsin, Madison.**
（后重印于 _ICCA Journal_, 13(2), 69–73, 1990。）

提出用随机数异或维护棋局哈希值的方法，可在落子/撤子时以 `O(1)` 增量更新，广泛用于置换表。
**本文用到了什么：** 五子棋置换表的键采用 Zobrist 哈希：为每个（位置，棋色）组合预生成随机数，落子/撤销时异或更新，从而在搜索中快速判断"同一局面是否已经搜索过"。

### [10] 节点排序与 IDA*

**Reinefeld, A. (1993). Complete solution of the eight-puzzle and the benefit of node ordering in IDA*. In _Proceedings of the 13th International Joint Conference on Artificial Intelligence (IJCAI-93)_.**

研究了在迭代加深 A*（IDA*）中节点扩展顺序对搜索量的影响，说明良好的排序可以大幅减少扩展节点数。
**本文用到了什么：** 用于解释五子棋 AI 中"候选点排序"（先搜索更可能好的走法）为何能提高 α-β 剪枝率；也用于讨论推箱子求解中若引入启发式搜索时的改进方向。

### [11] Java 标准库官方文档

**Oracle. _Java SE 17 API Specification_. <https://docs.oracle.com/en/java/javase/17/docs/api/>**

Java 平台标准库的官方 API 文档，覆盖集合框架、I/O、正则表达式、时间日期等模块。
**本文用到了什么：** 本项目所有标准库调用（`List`/`Set`/`Map`、`Files`/`Path`/`BufferedReader`、`java.time`、`String` 相关 API 等）均以该文档为准；项目按 Java 11 语法编写、在 JDK 17 上实测，API 使用范围不超出 Java 11 已提供的标准库。

### [12] 面向对象设计模式

**Gamma, E., Helm, R., Johnson, R., & Vlissides, J. (1994). _Design Patterns: Elements of Reusable Object-Oriented Software_. Addison-Wesley.**

经典的 GoF 设计模式著作，归纳了可复用面向对象设计的常见模式与取舍。
**本文用到了什么：** 项目的分层结构、`ConsoleIO` 作为统一 I/O 门面（Facade 思想）、以 `AiLevel` 参数化 AI 难度（策略参数化思想）、自研 `TestRunner` 以反射收集测试方法（模板方法/框架回调思想）均参考了该书的设计原则；项目未直接套用复杂模式，而是按课程规模做简化实现。

---

## 引用声明

1. **代码原创性：** 本项目 `src/` 下的 Java 源码**初版由 AI 编程助手（DeepSeek）生成**，作者负责选题、需求、运行验证与审核修改；逐文件来源与贡献状态见 [AI_USAGE.md](AI_USAGE.md)。项目未复制任何第三方项目、开源仓库或教材示例代码。
2. **第三方依赖：** 项目零第三方依赖，构建与测试不依赖 Maven/Gradle/JUnit，仅使用 JDK 标准库。
3. **关卡原创性：** `src/main/resources/levels/` 下的推箱子关卡与 `.sol` 预计算解均为作者原创设计或由本项目求解器对原创关卡计算生成，未取自商业游戏或网络关卡包。
4. **截图真实性：** `docs/images/` 下的运行截图均由本项目程序真实运行输出生成，未做内容伪造；如对显示效果做了缩放或拼接，仅用于排版，不改变程序输出内容。
5. **引用方式：** 上述文献仅用于理论背景、术语规范与设计论证，未直接引用其代码实现；若正文描述与文献原文有出入，以文献原文为准。
