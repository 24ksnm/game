# 贪吃蛇 · Snake Game

基于 **Java 17 + Swing + Maven** 的桌面贪吃蛇小游戏。选择简单、中等或困难难度，使用方向键或 WASD 控制蛇吃食物，避开墙壁和自身身体。游戏包含菜单、实时计分、死亡结算、重新开始及返回菜单的完整流程。

仓库地址：[24ksnm/game](https://github.com/24ksnm/game)。本文件集中记录选题、相关研究、设计、实现、运行结果、分析、参考文献与附件索引。

![主菜单与难度选择](docs/images/menu.png)

## 目录

- [1. 项目选题理由](#1-项目选题理由)
- [2. 相关研究与技术调研](#2-相关研究与技术调研)
- [3. 程序设计](#3-程序设计)
- [4. 程序实现](#4-程序实现)
- [5. 程序的运行与结果](#5-程序的运行与结果)
- [6. 结果分析与讨论](#6-结果分析与讨论)
- [7. 源代码及注释](#7-源代码及注释)
- [8. 参考文献](#8-参考文献)
- [9. 补充附件与开发记录](#9-补充附件与开发记录)

## 1. 项目选题理由

贪吃蛇的操作规则直观，但程序需要同时处理定时更新、键盘输入、动态数据结构、随机生成、碰撞检测和页面状态切换。这些问题覆盖了桌面应用开发的主要环节，适合在有限范围内完成一个可以实际运行、展示和分析的项目。

本项目的目标是实现规则明确、结构清晰的单机小游戏，重点解决三个问题：一是让游戏状态与绘图逻辑分离；二是让难度仅由移动速度决定，保持计分与碰撞规则一致；三是让游戏结束、重开和返回菜单形成完整流程，避免旧计时器或旧分数影响下一局。

界面采用浅灰白背景、炭黑文字、橙色强调色及蓝灰色蛇身。菜单插画、棋盘、食物和蛇身均由 Java 2D 绘制，减少对外部素材和图片文件的依赖。项目不需要数据库、账号系统或服务器，打包后可在具备图形桌面和兼容 Java 运行环境的电脑上运行。

## 2. 相关研究与技术调研

本节围绕实现所需的官方技术资料展开，不进行未经实验支持的同类产品性能排名。

| 研究方向 | 资料与结论 | 本项目中的应用 |
| --- | --- | --- |
| Swing 线程模型 | 官方教程要求在事件调度线程中操作大多数 Swing 组件，并保持任务简短 [1] | 入口通过 `SwingUtilities.invokeLater` 创建窗口，输入和移动更新在同一事件线程处理 |
| 定时游戏循环 | `javax.swing.Timer` 的监听器在事件调度线程执行 [2] | 计时器每次推进一格，同时更新分数和重绘 |
| 键盘处理 | 官方教程指出，Key Bindings 适合响应独立按键，也便于控制生效范围 [3] | 使用 `InputMap`、`ActionMap` 绑定方向键和 WASD |
| 页面切换 | `CardLayout` 可让多个页面共享同一显示区域 [4] | 主菜单、游戏和结算页面由一个窗口管理 |
| 蛇身数据结构 | `ArrayDeque` 支持队首、队尾操作，`contains` 为线性查找 [5] | 队首表示蛇头，普通移动时添加新头并移除尾部 |
| 自绘界面 | `Graphics2D` 提供几何图形、颜色和坐标变换能力 [6] | 绘制菜单插画、按钮、网格、蛇身和食物 |
| 项目组织 | Maven 推荐统一的源码与资源目录约定 [7] | 使用标准 `src/main`、`src/test` 目录及 `pom.xml` |

Swing 已包含在 JDK 的桌面模块中，本项目无需添加第三方游戏引擎。对于 30×20 格的二维棋盘，定时事件与 Java 2D 足以表达当前玩法；同时，事件线程中的工作量必须受控，不能据此推断其适合复杂大型游戏。

## 3. 程序设计

### 3.1 功能与规则

| 项目 | 设计规则 |
| --- | --- |
| 棋盘 | 30 列 × 20 行，共 600 格；窗口缩放不改变逻辑格数 |
| 初始状态 | 蛇长 3 格，位于棋盘中央附近，朝右移动，得分为 0 |
| 食物 | 同时存在一份，随机生成在未被蛇身占据的格子中 |
| 成长与得分 | 吃到食物增加 1 格、加 10 分，然后生成新食物 |
| 方向控制 | ↑↓←→ 或 WASD，禁止直接反向；每个移动周期最多接受一次有效转向 |
| 难度 | 只改变移动速度；一局中速度固定，吃食物不加速 |
| 死亡 | 撞墙或蛇头碰到自身身体，包括当前尾巴所在格 |
| 填满棋盘 | 不再生成食物，停止移动，显示完成结算 |
| 重开 | 沿用当前难度，重新生成蛇和食物，得分归零 |
| 返回菜单 | 结束当前游戏、清理旧页面与计时器，保留菜单中的难度选择 |

### 3.2 难度参数

| 难度 | 每格移动间隔 | 理论速度 |
| --- | ---: | ---: |
| 简单 | 180 ms | 约 5.6 格/秒 |
| 中等 | 120 ms | 约 8.3 格/秒 |
| 困难 | 75 ms | 约 13.3 格/秒 |

界面速度通过 `1000 / 移动间隔` 换算，保留一位小数。它是配置值对应的理论速度，并非逐帧实测结果；系统负载和事件线程调度会影响实际时间间隔。

### 3.3 模块划分

```mermaid
flowchart TD
    Entry[SnakeApplication 应用入口] --> Window[GameWindow 页面管理]
    Window --> Menu[MainMenuPanel 主菜单]
    Window --> Game[GamePanel 输入与计时]
    Window --> Result[ResultPanel 结束界面]
    Menu --> Difficulty[Difficulty 难度参数]
    Game --> Model[SnakeModel 游戏规则与状态]
    Game --> Board[BoardPanel 棋盘绘制]
    Board --> Model
    Model --> Data[Cell / Direction / GameStatus]
    Game --> Snapshot[GameResult 结算结果]
    Snapshot --> Result
```

`model` 包不依赖 Swing，负责格子、方向、蛇身、食物、得分与状态；`ui` 包负责展示和输入，将每次操作交给模型。`GameResult` 使用不可变记录保存结束瞬间的结果，结算页不再依赖正在变化的模型。

### 3.4 页面与状态流程

```mermaid
flowchart LR
    Menu[主菜单] -->|选择难度并开始| Playing[游戏中]
    Playing -->|重新开始：沿用难度| Playing
    Playing -->|返回菜单：清理当前局| Menu
    Playing -->|撞墙 / 碰到身体 / 棋盘填满| Result[结束结算]
    Result -->|再来一局：沿用难度| Playing
    Result -->|返回菜单| Menu
```

模型状态为 `RUNNING`、`WALL_COLLISION`、`SELF_COLLISION`、`BOARD_FILLED`。后三种属于终止状态，终止后不再接受方向变化或继续推进。

## 4. 程序实现

### 4.1 定时移动与方向控制

`GamePanel` 根据难度创建 `javax.swing.Timer`。每次事件调用 `SnakeModel.advance()`，刷新得分并请求重绘；模型结束时停止计时器并传递结算结果。

`SnakeModel` 分别保存当前方向和待生效方向。输入与当前方向相反、方向相同或本周期已经接收转向时，忽略本次输入。这样可以避免同一移动周期内连续输入“上、左”，让原本向右的蛇立即向左反转。

### 4.2 碰撞、成长与计分

每次更新按以下顺序执行：

1. 如果游戏已经结束，直接返回。
2. 应用待生效方向，计算下一蛇头坐标。
3. 判断坐标是否越界，越界则记录撞墙死亡。
4. 判断坐标是否属于当前蛇身，命中则记录自身碰撞死亡。
5. 将新蛇头加入队首。
6. 如果新蛇头与食物重合，保留尾部、加 10 分并重新生成食物；否则移除队尾。

碰撞检查发生在移除尾巴之前，因此进入尾巴当前所在格也算死亡，符合本项目约定。碰撞时不将非法位置写入蛇身，分数也不会继续增加。

### 4.3 食物生成

先用 `HashSet<Cell>` 记录蛇身占据的位置，再遍历全部格子，得到可选空格列表。通过 `ThreadLocalRandom.current().nextInt(空格数量)` 选择一格 [8]。相比不断随机坐标直到命中空格，这种方式在棋盘接近填满时仍有明确的工作量。

若列表为空，食物置为 `null`，状态改为 `BOARD_FILLED`。600 格棋盘从初始 3 格增长到填满，需要吃到 597 份食物，规则推导的最高分为 **5970 分**；这不是本次游玩获得的实测成绩。

### 4.4 绘图与页面生命周期

`BoardPanel` 根据可用宽高计算整数格子尺寸，居中绘制棋盘；逻辑位置始终以格子保存，因此改变窗口大小不会改变蛇的位置、食物位置或难度。蛇身相邻格之间补齐连接，蛇头眼睛按方向绘制。

每次开始或重开都创建新的 `GamePanel` 和 `SnakeModel`。`GameWindow.releaseGame()` 统一停止旧计时器、移除旧页面并释放引用。定时回调还会检查计时器是否运行，避免离开页面后残留事件重复结算。

重开不弹出额外确认框；游戏中的“重新开始”和“返回菜单”会直接放弃当前局。当前版本不保存历史分数，也不提供暂停功能。

## 5. 程序的运行与结果

### 5.1 运行环境

本次构建和截图验证日期：**2026 年 12 月 10 日**。

| 项目 | 本次验证环境 / 要求 |
| --- | --- |
| 操作系统 | Windows 11，amd64 |
| JDK | Oracle JDK 17.0.6；项目编译目标为 Java 17 |
| Maven | Apache Maven 3.6.3 |
| 编码 | 源码和 Maven 编译配置均为 UTF-8 |
| 图形环境 | 需要可用桌面，不能在无显示服务的纯命令行环境中直接展示 Swing 窗口 |
| 窗口 | 默认 1000×720，最小 960×680 |
| 运行依赖 | JDK 桌面模块；无第三方运行库、数据库或后台服务 |

### 5.2 下载、构建和启动

安装 JDK 17 及 Maven，将二者加入 `PATH`，先检查版本：

```powershell
java -version
mvn -version
```

然后在 PowerShell 中执行：

```powershell
git clone https://github.com/24ksnm/game.git
cd game
mvn clean package
java -jar target/snake-game-1.0.0-SNAPSHOT.jar
```

首次构建可能需要联网下载 Maven 插件。成功后 JAR 位于 `target/`，该目录已被 Git 忽略。也可以使用 IntelliJ IDEA 导入 `pom.xml`，选择 JDK 17，运行 `io.github.sn24ksnm.snake.SnakeApplication.main`。

本次实际执行了 `mvn -B -DskipTests package`，结果为 `BUILD SUCCESS`，并启动打包后的 JAR 检查主菜单。仓库目前没有自动化测试用例，构建成功不能替代玩法验证。

### 5.3 操作说明

1. 启动后默认选中简单，点击难度卡片可切换为中等或困难。
2. 点击“开始游戏”，蛇会按所选难度自动移动。
3. 使用方向键或 WASD 转向，吃橙色食物增长并得分。
4. 游戏中可点击“重新开始”或“返回菜单”，当前分数不保存。
5. 碰撞后查看最终分数；选择“再来一局”沿用当前难度，或返回菜单重新选择。
6. 菜单点击“退出”，也可以关闭窗口结束程序。

### 5.4 实际运行画面

**主菜单**：见文首截图。三张难度卡片展示理论速度，选中项以边框和圆点标识，右上摘要随难度选择更新。

**吃到食物后的游戏页面**：蛇身为蓝灰色，食物为橙色，右上角显示 10 分。

![游戏页面：吃食物后得分为 10](docs/images/gameplay.png)

**撞墙后的结束页面**：显示撞墙原因、最终分数 10 分和本局难度，提供“再来一局”“返回菜单”。

![结束页面：撞墙后结算 10 分](docs/images/result.png)

截图来自当前代码创建的真实 Swing 窗口，没有通过图像编辑修改分数或蛇身。为可重复地展示吃食物过程，临时组件验证入口将第一份食物放在蛇头右侧一格，之后由原游戏计时器执行移动、成长和计分；生成下一份食物仍走原随机逻辑。捕获游戏画面时临时停止计时器，随后恢复并让蛇向右撞墙。**截图中的停止计时仅用于采集，不是发布版本的暂停功能**。临时入口位于被忽略的 `target/`，不属于应用源码或正常启动流程。

### 5.5 验证记录与范围

| 检查内容 | 验证方式 | 实际结果 |
| --- | --- | --- |
| Maven 打包 | 执行打包命令 | `BUILD SUCCESS`，生成可执行 JAR |
| 普通启动 | 启动打包后的 JAR，截取窗口 | 菜单、难度卡片、按钮完整显示 |
| 吃食物增长与计分 | 组件验证预设第一份食物位置，使用原移动计时器 | 读回 `score=10, length=4`，界面显示 10 分 |
| 撞墙结算 | 恢复计时器后不转向 | 显示撞墙结束，保留 10 分 |
| 结束后再来一局 | 触发实际“再来一局”按钮，读取新模型 | 读回 `score=0, length=3` |
| 返回菜单 | 触发实际“返回菜单”按钮并读取窗口状态 | 旧游戏引用为空，菜单重新显示 |
| 难度速度 | 检查枚举参数及计时器构造代码 | 三档对应 180 / 120 / 75 ms；未进行实时速度测量 |
| 自身和尾巴碰撞 | 检查移动顺序与 `body.contains` 分支 | 检查位于移除尾巴之前；本次未通过手动游玩复现 |
| 棋盘填满 | 检查空格列表为空的分支 | 状态进入 `BOARD_FILLED`；本次未实玩至填满 |

组件验证不等同于键盘端到端测试。本次未完整验证全部方向键、WASD 连续操作、游戏中重开、全部难度实玩或长时间运行；这些仍应通过人工试玩补充，不据此声称所有场景已经通过。

## 6. 结果分析与讨论

### 6.1 功能结果分析

从本次运行可以确认，项目能够完成“主菜单 → 游戏 → 吃食物加分 → 撞墙结算 → 重开或返回菜单”的主要流程。增长验证中 10 分对应蛇长 4 格，与初始 3 格、每份食物增长一格的规则一致；结算仍保留该分数，重开则恢复 0 分和 3 格，说明这条流程没有沿用上一局的分数与蛇身。

难度只改变计时器间隔，因此同一份食物在三个难度下均计 10 分。理论上，相同输入策略在更短时间内需要完成更多转向决策，构成速度难度差异；本次没有玩家样本、平均存活时间或统计实验，不能据此给出难度平衡性结论。

### 6.2 算法开销与取舍

设蛇身长度为 L，棋盘格数为 B=600。普通移动的队首插入、队尾移除是摊销 O(1)，但自身碰撞查找使用 `contains`，为 O(L)；绘图遍历蛇身，返回绘图快照也为 O(L)。生成食物构造占用集合并扫描棋盘，预期为 O(L+B)，额外空间为 O(B)。

当前规模下使用这些直观结构有利于阅读和维护。若扩大棋盘，可考虑持续维护占用集合以减少碰撞查找开销，但必须同步维护头尾变化，增加状态一致性负担。本文未做性能基准，不提供 FPS、内存峰值等未经测量的数据。

### 6.3 局限与改进方向

- 仅在本次 Windows 11 和 JDK 17 环境下构建、运行；其他平台、字体替代和高 DPI 显示仍需验证。
- 速度是定时器配置值，事件线程繁忙时实际移动可能延迟；启用事件合并可避免积压大量移动事件，但不保证严格实时。
- 每周期只接受一次转向可以防止瞬间反向，也会忽略该周期内的第二次有效转向，需要玩家适应节奏。
- 无暂停、排行榜、历史分数持久化、音效和联网功能，保持当前约定范围。
- 后续验证应优先补齐自身碰撞、尾巴碰撞、满棋盘、快速连按和反复页面切换，再考虑扩展玩法。

## 7. 源代码及注释

完整源码保存在 [`src/main/java/io/github/sn24ksnm/snake`](src/main/java/io/github/sn24ksnm/snake)。README 提供职责与关键实现索引，不重复粘贴全部文件，避免文档中的代码副本与真实源码不一致。

| 源文件 | 职责与关键注释 |
| --- | --- |
| [SnakeApplication.java](src/main/java/io/github/sn24ksnm/snake/SnakeApplication.java) | Swing 事件调度线程中的应用入口 |
| [SnakeModel.java](src/main/java/io/github/sn24ksnm/snake/model/SnakeModel.java) | 蛇身、移动、食物、计分；注释解释保留尾巴增长、尾巴碰撞顺序及空格采样 |
| [Cell.java](src/main/java/io/github/sn24ksnm/snake/model/Cell.java) | 不可变格子坐标与下一格计算 |
| [Direction.java](src/main/java/io/github/sn24ksnm/snake/model/Direction.java) | 屏幕坐标方向及反向判断 |
| [Difficulty.java](src/main/java/io/github/sn24ksnm/snake/model/Difficulty.java) | 三种难度间隔及理论速度换算 |
| [GameStatus.java](src/main/java/io/github/sn24ksnm/snake/model/GameStatus.java) | 运行、撞墙、自身碰撞、填满棋盘四种状态 |
| [GameResult.java](src/main/java/io/github/sn24ksnm/snake/model/GameResult.java) | 难度、分数与结束状态的不可变结果 |
| [GameWindow.java](src/main/java/io/github/sn24ksnm/snake/ui/GameWindow.java) | 页面切换、重开、计时器和旧页面清理 |
| [GamePanel.java](src/main/java/io/github/sn24ksnm/snake/ui/GamePanel.java) | 定时更新、按键映射、操作按钮与结束回调 |
| [BoardPanel.java](src/main/java/io/github/sn24ksnm/snake/ui/BoardPanel.java) | 棋盘缩放、食物、蛇身连接及眼睛方向绘制 |
| [MainMenuPanel.java](src/main/java/io/github/sn24ksnm/snake/ui/MainMenuPanel.java) | 难度选择、速度摘要、开始与退出入口 |
| [ResultPanel.java](src/main/java/io/github/sn24ksnm/snake/ui/ResultPanel.java) | 结算分数、原因、再来一局与返回菜单 |
| [DifficultyButton.java](src/main/java/io/github/sn24ksnm/snake/ui/DifficultyButton.java) | 难度卡片自绘、互斥选中与辅助文字 |
| [ActionButton.java](src/main/java/io/github/sn24ksnm/snake/ui/ActionButton.java) | 统一圆角按钮、悬停、按下与焦点绘制 |
| [GameTheme.java](src/main/java/io/github/sn24ksnm/snake/ui/GameTheme.java) | 共用配色、字体与抗锯齿设置 |
| [SnakeIllustration.java](src/main/java/io/github/sn24ksnm/snake/ui/SnakeIllustration.java) | 菜单蛇形插画的 Java 2D 绘制 |

源代码中的类注释说明职责，方法及行内注释集中说明规则和边界处理。参考文献用于解释技术选择；JDK API 调用、Maven 构建插件和外部源码复制不是同一概念。当前项目未引入其他贪吃蛇仓库或第三方游戏引擎，未使用外部图片素材；若后续引入外部代码或素材，应在对应位置记录实际来源、许可和修改范围。

## 8. 参考文献



1. Oracle. [The Event Dispatch Thread](https://docs.oracle.com/javase/tutorial/uiswing/concurrency/dispatch.html). 用于理解 Swing 的事件线程约束。
2. Oracle. [Timer — Java SE 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.desktop/javax/swing/Timer.html). 用于定时更新及事件合并机制。
3. Oracle. [How to Use Key Bindings](https://docs.oracle.com/javase/tutorial/uiswing/misc/keybinding.html). 用于键盘映射与焦点范围设计。
4. Oracle. [How to Use CardLayout](https://docs.oracle.com/javase/tutorial/uiswing/layout/card.html). 用于同一窗口中的页面切换。
5. Oracle. [ArrayDeque — Java SE 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/ArrayDeque.html). 用于蛇身队列与复杂度讨论。
6. Oracle. [Graphics2D — Java SE 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.desktop/java/awt/Graphics2D.html). 用于自绘图形与坐标变换。
7. Apache Software Foundation. [Introduction to the Standard Directory Layout](https://maven.apache.org/guides/introduction/introduction-to-the-standard-directory-layout.html). 用于项目目录组织。
8. Oracle. [ThreadLocalRandom — Java SE 17 API](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ThreadLocalRandom.html). 用于空格列表中的随机索引选择。

## 9. 补充附件与开发记录

### 9.1 项目结构与附件

```text
game/
├── README.md                  # 项目说明、报告与运行结果
├── pom.xml                    # Java 17、UTF-8、编译及可执行 JAR 配置
├── .gitignore                 # 忽略 target、IDE 设置和临时文件
├── .gitattributes             # 文本换行及二进制资源规则
├── .editorconfig              # 编码、缩进和换行约定
├── docs/images/               # 本文使用的真实窗口截图
│   ├── menu.png
│   ├── gameplay.png
│   └── result.png
└── src/
    ├── main/
    │   ├── java/io/github/sn24ksnm/snake/
    │   │   ├── SnakeApplication.java
    │   │   ├── model/         # 游戏数据和规则
    │   │   └── ui/            # 页面与绘图
    │   └── resources/         # 资源目录占位
    └── test/
        ├── java/             # 测试目录占位，目前没有测试用例
        └── resources/
```

截图原文件位于 [`docs/images`](docs/images)。`target/` 包含本地构建产物，不属于提交的附件；运行 JAR 可按第 5 节自行构建。本次没有提供演示视频，不将截图视作视频附件。

### 9.2 分阶段开发记录

下表取自仓库现有 Git 历史，时间为北京时间。完整差异可通过提交链接查看，不以本文替代提交历史。

| 时间 | 提交 | 完成内容 |
| --- | --- | --- |
| 2026-12-08 18:59 | [e7a11c9](https://github.com/24ksnm/game/commit/e7a11c9) | Maven 骨架与 Git 配置 |
| 2026-12-08 19:41 | [aa88d46](https://github.com/24ksnm/game/commit/aa88d46) | 游戏菜单和难度选择 |
| 2026-12-08 23:06 | [871de55](https://github.com/24ksnm/game/commit/871de55) | 棋盘绘制与移动控制 |
| 2026-12-09 13:24 | [24a8a03](https://github.com/24ksnm/game/commit/24a8a03) | 食物生成、蛇身增长与计分 |
| 2026-12-09 16:14 | [2294b55](https://github.com/24ksnm/game/commit/2294b55) | 难度与速度提示完善 |
| 2026-12-09 18:39 | [e53176e](https://github.com/24ksnm/game/commit/e53176e) | 碰撞状态与结束界面 |
| 2026-12-09 21:32 | [3caa0e5](https://github.com/24ksnm/game/commit/3caa0e5) | 重开与返回菜单流程 |

可用 `git log --oneline` 查看提交列表，或使用 `git show <提交编号>` 阅读某阶段实际变更。
