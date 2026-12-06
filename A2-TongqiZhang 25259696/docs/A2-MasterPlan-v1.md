# PROG2004 Assessment 2 — 总方案（Master Plan）

> **文档状态**：方案已定稿，等待确认后执行；尚未改动任何源码。  
> **适用对象**：Tongqi Zhang / 25259696（MySCU username 待确认）  
> **依据**：`docs/PROG2004-T5-2026 A2 Assessment Brief.pdf`（15 页，已全文提取）、Blackboard 提交页、本机环境实测  
> **编制时间**：2026-12-06 16:30（Asia/Shanghai）  
> **目标水位**：High Distinction（85–100%），并作为可讲解、可答辩的优秀学生范例

> **归档说明（2026-12-06 17:05）**：这是早期方案，包含已废弃的 Web/看板设计；最终版本已删除全部 Web 功能，所有呈现改为终端。最终实现与设计说明以 `src/`、`README.md` 和 [A2-设计思路.md](../A2-设计思路.md) 为准。本文件仅作历史记录。

---

## 0. 结论先行

1. **题目本质**：不是做 UI，而是做“主题公园领域模型 + 集合 + 文件持久化 + 并发”的后端骨架；控制台输出就是唯一验收窗口。
2. **技术主线**：`Person` 抽象基类 → `Attraction` 抽象基类 + 模板方法 → `Inspectable` 接口 → `Park` 注册表 → `ParkStorage` 容错 CSV → `ExecutorService` 并发 + `synchronized` 共享计数。
3. **集合选型**：等待线 `Queue`/`LinkedList`；历史 `List`/`ArrayList`；园区索引 `Map`/`HashMap`；去重访客 `Set`/`HashSet`；注册顺序 `List`/`ArrayList`。
4. **最大扣分点已定位**：Part 4 第二种排序若用“姓名 + 年龄”，直接违反 “fully independent of age”；必须用“姓名 + 票种”（或姓名 + 其他非年龄属性）。
5. **最大合规风险**：Brief 明确“无用户界面”，且只允许课程已教概念；任何 Web 服务、控制台菜单、流式 API、NIO、第三方库都可能被学术诚信审查。
6. **时间风险**：截止时间存在时区歧义（见 §1.2）。安全目标：**12 月 7 日 19:00（北京时间）前完成提交**，而不是拖到 23:59。

---

## 1. 任务事实与截止时间

### 1.1 评估事实

| 项目 | 内容 |
|---|---|
| 单元 | PROG2004 Object Oriented Programming（2026 T5） |
| 评估 | Assessment 2 — Portfolio/programming |
| 权重 | **60%** |
| 形式 | Individual（个人） |
| 截止 | **2026-12-07（周一）23:59**，Week 7 |
| ULO | ULO2（OOP 原则）、ULO3（高级集合）、ULO4（并发与 I/O） |
| 覆盖模块 | Module 3、4、5、6 |
| 代码语言 | Java（本机已装 **Temurin JDK 26.0.2.1**，已验证） |
| 重交政策 | 截止前可多次提交；截止后**不允许** resubmit |

### 1.2 时区歧义（必须提前处理）

Brief 写的是“07 Dec 2026 at 11:59 pm”，但未标时区；Blackboard 可能按课程时区（悉尼，12 月为 AEDT，UTC+11）或用户时区（北京时间，UTC+8）显示。

- 若按 **AEDT**：`2026-12-07 23:59 AEDT` = **北京时间 2026-12-07 20:59**
- 若按 **CST**：`2026-12-07 23:59 CST`

> **策略**：以最早可能的截止时间（北京时间 20:59）倒排，**19:00 前提交**。这样无论 Blackboard 用哪个时区，都安全，且留出 2 小时缓冲。距现在约 **28.5–31.5 小时**。

### 1.3 必须提交的五项

| # | 交付物 | 具体要求 |
|---|---|---|
| 1 | Java 项目 | 全部源码，打成 `A2-<username>.zip`；项目名 `A2-<username>` |
| 2 | GitHub 链接 | 写在提交 comments；建议 private，并邀请 tutor 与 unit assessor |
| 3 | WakaTime 报告 | `A2-<username>-WakaTime.png/jpg/pdf`，证明投入时间 |
| 4 | 视频链接 | 最长 **5 分钟**；上传 SCU OneDrive，生成可分享链接，写在 comments |
| 5 | GenAI 声明 | 写在 comments；必须与 Brief 的两种标准表述之一一致 |

### 1.4 评分权重（合计 100%）

| 评分项 | 权重 |
|---|---:|
| Part 1 人物建模 | 5% |
| Part 2 景点与能力 | 15% |
| Part 3 等待线 | 7.5% |
| Part 4 参观历史 | 7.5% |
| Part 5 运营单个景点 | 12.5% |
| Part 6 管理园区 | 7.5% |
| Part 7 备份与恢复 | 15% |
| Part 8 并发运行 | 10% |
| 视频讲解 | 10% |
| 专业实践（GitHub / WakaTime / 代码质量） | 10% |

> 技术部分合计 **80%**，视频 + 专业实践 **20%**；P2（15%）、P5（12.5%）、P7（15%）是三大权重块，必须优先做到“零缺陷”。

---

## 2. 评分标准 → 设计证据映射

| 评分项 | HD 的关键判据（Brief 原文归纳） | 本方案的具体证据 |
|---|---|---|
| P1（5%） | 模型完整、封装严密、可排序、可打印、可判等 | `Person` 抽象 + `final` 字段 + 构造器校验；`toString` 全字段；重载构造器；`equals/hashCode` 按 ID；`Comparable<Visitor>` 按年龄；演示非法值被拒 |
| P2（15%） | 抽象层次正确；ride/show 共享机制但规则不同；接口服务于无关类型；检查期间关闭 | `Attraction` 抽象 + `final runCycle()` 模板方法；`Ride`/`Show` 只实现 `canRun/refusalReason`；`Inspectable` 由 `Ride` 与 `Toilet` 实现；`Staff.performInspection(Inspectable)` 多态调用；检查中 `runCycle` 被拒 |
| P3（7.5%） | 严格 FIFO、无上限、选型有理由、日志清楚 | `Queue<Visitor> = new LinkedList<>()`；`offer/poll/iterator`；空队列提示；与 `ArrayList`、`PriorityQueue` 对比论证 |
| P4（7.5%） | 历史可重复、可查找、可计数、两种排序且第二种**与年龄无关** | `List<Visitor> = new ArrayList<>()`；`contains` 依赖 `equals`；`Collections.sort` 前先复制；`NameTicketComparator` = 姓名（忽略大小写）+ 票种，绝不含年龄 |
| P5（12.5%） | 模板方法、每景点批量数、周期计数、三种拒绝原因、空场演出 | `runCycle()` 统一“检查→取队首→入历史→计数→日志”；`visitorsPerCycle`、`cyclesRun` 在基类；`Ride` 三条拒绝原因；`Show` 空场仍计 1 个 cycle |
| P6（7.5%） | O(1) 按 ID 查找、每景点 seats、全园 distinct | `HashMap<String, Attraction>` + `ArrayList` 注册顺序；`seats = history.size()`；`HashSet<Visitor>` 并集去重 |
| P7（15%） | 完整保存/恢复；缺失、不可读、坏行都能优雅处理；资源必关 | 单文件 CSV；5 种记录类型；分桶加载；逐行 try/catch + 行号诊断；`try-with-resources`；`signature()` 对比证明一致 |
| P8（10%） | 同时运行；等待全部结束；共享总数正确 | `Executors.newFixedThreadPool` + `Callable<Integer>` + `invokeAll`；`synchronized` 计数器；`total == Σ seats` 断言；可选 100 次压力验证 |
| 视频（10%） | 四大支柱逐一指代码；集合选型逐一解释；5 分钟内 | §13 提供 4:30–4:50 逐段脚本，含代码定位点 |
| 专业实践（10%） | 高频有意义的 commit；WakaTime 证据；Javadoc + 风格一致 | §14 给出 commit 节律与消息模板；§11 代码规范；WakaTime 从第一小时开始记录 |

---

## 3. 合规红线（先排除“会挂科”的做法）

### 3.1 Brief 明确要求

- 只用 **Java**；项目名 `A2-<username>`；`src` 下有 `AssignmentTwo` 与 `main`。
- `main` 必须**独立演示八个部分**，用注释分段。
- 任何改变状态的方法都要打印清晰日志；控制台输出是唯一窗口。
- 只用本单元**已教**的概念、技术、库。
- 必须用 GitHub 持续提交、WakaTime 记录、5 分钟视频、GenAI 声明。

### 3.2 Brief 明确禁止 / 高风险

| 禁止项 | 原因 | 本方案处理 |
|---|---|---|
| Web 页面、HTTP 服务、控制台菜单 | Brief 明确 “There is no user interface”；且引入未教 API | **全部删除**，不进入提交 |
| 第三方库（JSON/CSV/JUnit 等） | 未在单元教学中 | 只用 JDK 标准库 |
| `Stream`、`lambda`、`record`、`var` | 若课件未讲，属于“未教概念” | 用显式循环、匿名内部类、传统语法 |
| `java.nio.file.Files/Paths` | 若 Module 5 只讲 `FileReader/FileWriter` | 用 `File` + `BufferedReader/PrintWriter` |
| 全局可变静态状态 | 并发与可测试性差 | 共享计数放在 `Park` 实例中 |
| 用 `setLoggingEnabled` 关闭日志 | 与“日志是唯一窗口”的精神冲突 | **不设日志开关**；压力测试用输出重定向，不改模型 |
| AI 代写代码/注释 | GenAI Level 2 明确禁止 | 见 §18；代码与注释必须由学生本人完成 |

### 3.3 概念清单（实现前逐项对照 Module 3–6 课件）

> 我尚未登录 Blackboard 阅读 Modules 3–6 正文；下表是“本方案要用到的概念”，请在动手前用课件勾选。未教的，改用替代方案或删掉。

| 类别 | 计划使用 | 核对状态 |
|---|---|---|
| OOP | 封装、继承、多态、抽象类、接口、关联、重载构造器、`toString`、`equals/hashCode` | 待核对 |
| 排序 | `Comparable`、`Comparator`、`Collections.sort`（稳定排序） | 待核对 |
| 集合 | `Queue`、`LinkedList`、`ArrayList`、`HashMap`、`HashSet`、增强 for、`Iterator` | 待核对 |
| 异常 | `IllegalArgumentException`、`IllegalStateException`、`NumberFormatException`、`IOException`、`FileNotFoundException` | 待核对 |
| I/O | `File`、`FileReader`、`FileWriter`、`BufferedReader`、`BufferedWriter`、`PrintWriter`、`try-with-resources` | 待核对 |
| 并发 | `Thread`/`Runnable`、`ExecutorService`、`Executors`、`Callable`、`Future`、`invokeAll`、`TimeUnit`、`synchronized` | 待核对 |
| 工具 | `String.split`、`StringBuilder`、`Integer.parseInt`、`Collections.unmodifiableList` | 待核对 |
| **高风险待确认** | `ArrayDeque`、`AtomicInteger`、`Optional`、`enum`、可变参数、`System.setOut` | 若课件未讲，**不用** |

---

## 4. 目标架构

### 4.1 类清单（默认包，12 个文件）

| 类/接口 | 角色 | 关键状态 | 关键方法 | 协作 | 对应 Part |
|---|---|---|---|---|---|
| `AssignmentTwo` | 入口与脚本化演示 | 无 | `main`、8 个 `demoPartX()`、`check()` 断言工具 | 全部 | 1–8 |
| `Person`（abstract） | 人物共同状态与校验 | `id`、`name`、`age`（均 final） | `getXxx`、`getPersonType()`、`equals/hashCode`、`commonDetails()` | `Staff`、`Visitor` | 1 |
| `Visitor` | 游客 | `ticketType` | `compareTo`、重载构造器 | `Attraction`、`Park` | 1、3–8 |
| `Staff` | 员工 | `position`、`inspectionLog` | `beginInspection`、`completeInspection`、`performInspection` | `Inspectable` | 1、2 |
| `Inspectable`（interface） | 可检查物契约 | — | `getInspectionTargetName`、`beginInspection`、`recordInspectionResult`、`endInspection`、`isUnderInspection`、`getLastInspectionResult`、`getStatus` | `Ride`、`Toilet`、`Staff` | 2 |
| `Attraction`（abstract） | 景点共享机制 | `id`、`name`、`waitingLine`、`visitHistory`、`operator`、`visitorsPerCycle`、`cyclesRun`、`park` | `addVisitor`、`serveNextVisitor`、`displayWaitingLine`、`recordVisit`、`hasVisited`、`displayHistory*`、`assignOperator`、`removeOperator`、`runCycle`（final）、`serveBatch` | `Visitor`、`Staff`、`Park` | 2–5 |
| `Ride` | 游乐设施 | `underInspection`、`lastInspectionResult` | `canRun`、`refusalReason`、`Inspectable` 全部方法 | `Attraction`、`Staff` | 2、5 |
| `Show` | 演出 | — | `canRun`、`refusalReason` | `Attraction` | 2、5 |
| `Toilet` | 设施（非景点） | `id`、`location`、`underInspection`、`lastInspectionResult` | `Inspectable` 全部方法 | `Staff` | 2 |
| `NameTicketComparator` | 第二种排序 | — | `compare`（姓名→票种，无年龄） | `Attraction` | 4 |
| `Park` | 全园注册表与并发 | `attractionsById`、`registrationOrder`、`totalVisitorsServed` | `register`、`findById`、`reportSeatCounts`、`countDistinctVisitors`、`totalSeatsServed`、`runAllConcurrently`、`saveTo`、`loadFrom`、`signature` | `Attraction`、`ParkStorage` | 6–8 |
| `ParkStorage` | 备份/恢复 | 常量、静态方法 | `save`、`load`、`loadData`、`split`、`parseInt`、`expect*` | `Park`、`Ride`、`Show`、`Staff`、`Visitor` | 7 |

> 可选第 13 个类：`AttractionTask implements Callable<Integer>`，只负责“跑 N 个 cycle 并返回服务人数”。若不想多一个类，用匿名 `Callable` 亦可；我倾向于具名类，便于视频指代码。

### 4.2 类图

```mermaid
classDiagram
    class Person {
        <<abstract>>
        -String id
        -String name
        -int age
        +getId() String
        +getName() String
        +getAge() int
        +getPersonType()* String
        #commonDetails() String
        +equals(Object) boolean
        +hashCode() int
    }
    class Visitor {
        -String ticketType
        +compareTo(Visitor) int
    }
    class Staff {
        -String position
        -List~String~ inspectionLog
        +beginInspection(Inspectable) boolean
        +completeInspection(Inspectable, String) void
        +performInspection(Inspectable) boolean
    }
    class Comparable {
        <<interface>>
    }
    class Inspectable {
        <<interface>>
        +getInspectionTargetName() String
        +beginInspection(Staff) void
        +recordInspectionResult(String) void
        +endInspection() void
        +isUnderInspection() boolean
        +getLastInspectionResult() String
        +getStatus() String
    }
    class Attraction {
        <<abstract>>
        -String id
        -String name
        -Queue~Visitor~ waitingLine
        -List~Visitor~ visitHistory
        -Staff operator
        -int visitorsPerCycle
        -int cyclesRun
        -Park park
        +runCycle() int
        +canRun()* boolean
        +refusalReason()* String
        +addVisitor(Visitor) boolean
        +serveNextVisitor() Visitor
        +recordVisit(Visitor) void
    }
    class Ride
    class Show
    class Toilet
    class NameTicketComparator
    class Park {
        -Map~String,Attraction~ attractionsById
        -List~Attraction~ registrationOrder
        -int totalVisitorsServed
        +register(Attraction) boolean
        +findById(String) Attraction
        +countDistinctVisitors() int
        +runAllConcurrently(int) void
    }
    class ParkStorage {
        +save(Park, String) boolean
        +load(String) Park
    }

    Person <|-- Staff
    Person <|-- Visitor
    Visitor ..|> Comparable
    Attraction <|-- Ride
    Attraction <|-- Show
    Ride ..|> Inspectable
    Toilet ..|> Inspectable
    Staff ..> Inspectable
    Park o-- Attraction
    Attraction --> Staff
    Attraction --> Visitor
    Park ..> ParkStorage
    Attraction ..> NameTicketComparator
```

### 4.3 设计不变量（写进 README，也写进视频）

1. 任何 `Person` 对象在构造完成时就合法；不存在 setter 能把它变成非法状态。
2. `Park` 内景点 ID 唯一；`register` 拒绝重复 ID。
3. 等待线严格 FIFO；历史只追加、永不因“排序展示”而改变顺序。
4. `Ride` 在 `underInspection == true` 时绝不允许 `runCycle` 成功。
5. 任何一次运行后，`Park.totalVisitorsServed == Σ 各景点 history.size()`。
6. `ParkStorage.load` 永不把异常抛给调用者：失败时记录日志并返回空园或部分园。
7. 所有文件读写都用 `try-with-resources`，异常路径也能关闭资源。

---

## 5. 八个部分的详细设计与演示脚本

> 约定：所有日志用固定前缀，便于评分人跟踪：`LINE  |`、`HIST  |`、`CYCLE |`、`STAFF |`、`INSP  |`、`PARK  |`、`SAVE  |`、`LOAD  |`、`CONC  |`。源码与输出保持 ASCII，避免 Windows 控制台 GBK 乱码。

### Part 1 — 人物建模（5%）

**要求**：Staff 与 Visitor 两个类；数字 ID、姓名、年龄；各自附加信息；可按年龄排序；外部只读、不可置为非法；`println` 显示全部细节；考虑重载构造器；定义“同一个游客”；在 Visitor 内实现排序。

**设计**

- `Person` 抽象基类：`private final String id/name/age`；构造器统一校验：
  - `id`：去空格后非空、长度 ≤ 10、每个字符 `Character.isDigit`；
  - `name`：非空、≤ 60、不含逗号/换行（逗号是备份分隔符）；
  - `age`：0–120。
- 不提供任何 setter；`Person` 不可变 → 天然线程安全，也满足 Part 8。
- `equals`：`getClass()` 相同且 `id` 相同；`hashCode` = 类名 hash + id hash。这样 Staff 1001 与 Visitor 1001 不会误判为同一人。
- `Visitor`：`ticketType`（默认 `"Day Pass"`）；重载构造器 `(id,name,age)` 与 `(id,name,age,ticketType)`；`implements Comparable<Visitor>`，`compareTo` 先年龄后 ID（同年龄仍稳定）。
- `Staff`：`position`（默认 `"Attendant"`）；`inspectionLog` 用 `ArrayList<String>`，`getInspectionLog()` 返回 `Collections.unmodifiableList(...)`（若课件已讲）。
- `toString`：`Visitor{id=..., name=..., age=..., ticket='...'}`；`Staff{..., position='...'}`。

**main 演示步骤**

1. 创建 2 名员工：一名带职位，一名用默认构造器。
2. 创建 4 名游客：其中一名用默认票种；含两名同年龄。
3. 逐个 `System.out.println`，证明 `toString` 显示全字段。
4. 复制到 `ArrayList`，`Collections.sort`，打印排序结果；断言年龄非降序。
5. 用相同 ID 新建一个 Visitor，打印 `equals` 与 `hashCode` 结果；再用同名不同 ID 的对象，证明不相等。
6. 故意构造非法 ID、空姓名、年龄 200，捕获 `IllegalArgumentException` 并打印消息。

**预期证据**

```
Visitor{id=2001, name=Ben Carter, age=12, ticket='Day Pass'}
...
Visitors ordered by age:
    2002 Chloe Nguyen (age 9)
    2001 Ben Carter (age 12)
...
Same id means same visitor: true (hash equal: true)
Invalid visitor rejected: id must contain digits only: 20A1
```

**HD 要点**：不可变 + 构造器校验；`equals` 与 `compareTo` 职责分离；重载构造器体现“合理默认值”；非法输入演示体现防御式设计。

---

### Part 2 — 景点与检查能力（15%）

**要求**：Ride / Show 共性（名称、ID、等待线、批量、历史、员工）与差异（Ride 有人才开，Show 无人也开）；Ride 与 Toilet 可检查，Show 不可；检查期间对象关闭；`Staff.performInspection(Inspectable)` 统一处理；禁止创建“泛化景点”；唯一 ID。

**设计**

- `Attraction` 抽象类承载全部共享状态与行为；构造器 `protected`，类 `abstract` → 无法 `new Attraction(...)`。
- `runCycle()` 为 `final` 模板方法：
  1. `canRun()` 为 false → 打印 `refusalReason()`，返回 0；
  2. 否则 `serveBatch()`：取 `min(visitorsPerCycle, waitingLine.size())`，逐个 `poll()` 入历史，`cyclesRun++`，打印明细。
- `Ride.canRun()`：`operator != null && !underInspection && waitingLine.size() > 0`；`refusalReason()` 按优先级给出三条之一。
- `Show.canRun()`：`operator != null`；空场也执行，`serveBatch()` 服务 0 人但仍 `cyclesRun++`。
- `Inspectable` 只放“检查”相关方法，绝不放 `runCycle/queue/history`；`Ride` 与 `Toilet` 各自持有 `underInspection` 与 `lastInspectionResult`。
- `Staff.beginInspection(target)`：判空、判重复检查；调用 `target.beginInspection(this)`；打印“status is now CLOSED FOR INSPECTION”。
- `Staff.completeInspection(target, result)`：`target.recordInspectionResult(result)` → `target.endInspection()` → 写 `inspectionLog`；建议用 `try/finally` 保证 `endInspection()` 一定执行。
- `Staff.performInspection(Inspectable)`：便捷重载，默认结果 `"PASSED - no defects found"`；另有 `performInspection(Inspectable, String)` 指定结果。
- 操作员用关联（`Staff operator` 字段），不用继承；`assignOperator`/`removeOperator` 允许 null 并打印。

**main 演示步骤**

1. 创建 `Ride R101`（每批 3 人）、`Show S201`（每批 40 人）、`Toilet T301`（Main Plaza）。
2. 给 Ride 分配操作员、再移除、再分配，每次打印 `getOperator()`。
3. 给 Ride 排 2 名游客；打印检查前 `status=OPEN, canRun=true`。
4. `operator.beginInspection(ride)` → 打印 `status=CLOSED FOR INSPECTION, canRun=false`；调用 `ride.runCycle()`，观察被拒日志。
5. `operator.completeInspection(ride, "Brakes and restraints checked - pass")` → 打印恢复 OPEN、最近结果。
6. `host.performInspection(toilet)` → 证明同一个 `Inspectable` 参数可接受 Toilet。
7. 打印 `show instanceof Inspectable` 为 `false`，解释“Show 不是可检查物”；不要写无法编译的 `performInspection(show)`。

**预期证据**

```
INSP  | Alice Brown started inspecting Thunder Run (R101); status is now CLOSED FOR INSPECTION
CYCLE | Thunder Run (R101) did not run: closed for inspection
INSP  | Alice Brown finished inspecting Thunder Run (R101); result: Brakes ... pass; status is now OPEN
Show is inspectable? false
```

**HD 要点**：抽象类 vs 接口的分工清晰；`final` 模板方法防止子类破坏流程；接口最小化（ISP）；检查期间关闭状态与 `canRun` 联动；多态调用同一个 `Inspectable`。

---

### Part 3 — 等待线（7.5%）

**要求**：严格按到达顺序服务；无固定上限；加入、取出下一位、按加入顺序显示；每次操作打印消息；说明为什么该数据结构优于其他。

**设计**

- `private final Queue<Visitor> waitingLine = new LinkedList<>();`
- `addVisitor(Visitor)`：
  - null → 打印拒绝，返回 false；
  - `waitingLine.contains(visitor)` → 打印“已在排队”，返回 false（利用 `equals` 按 ID，防止同一人占两个位置）；
  - `offer(visitor)` → 打印加入及当前人数。
- `serveNextVisitor()`：空 → 打印“nobody waiting”并返回 null；否则 `poll()` 并打印“next to be served”。
- `displayWaitingLine()`：`for (Visitor v : waitingLine)` 按队列迭代顺序打印序号；空队列打印 `<empty>`。
- 另外提供 `getWaitingLineSize()`、`getWaitingLineSnapshot()`（返回 `new ArrayList<>(waitingLine)`，防止外部改内部队列）。

**为什么是 `LinkedList` 而不是别的**

| 结构 | 适不适合 | 理由 |
|---|---|---|
| `LinkedList` 作为 `Queue` | **适合** | `offer/poll` 均 O(1)，无容量上限，天然 FIFO；实现 `Queue` 接口，语义最清楚 |
| `ArrayList` | 不适合 | 头部删除 `remove(0)` 要移动全部元素，O(n)；不符合“队首出” |
| `PriorityQueue` | 不适合 | 按优先级而非到达顺序出队，破坏 FIFO |
| `ArrayDeque` | 可用但待核对 | 性能更好，但若 Module 4 未讲，不用；如课件讲过可替换并说明 |

**main 演示步骤**

1. 向同一 Ride 依次加入 Noah、Mia、Jack、Ella，逐条打印加入日志。
2. 再尝试加入同 ID 的 Noah，打印“already waiting”。
3. `displayWaitingLine()`：顺序必须是 2101→2102→2103→2104。
4. `serveNextVisitor()` 取出 Noah；再次显示，队首变 Mia。
5. 连续取完，显示空队列；再取一次，打印 null 结果。

**HD 要点**：用 `Queue` 接口而非具体类声明（面向接口）；FIFO 有可见证据；空/重复/正常三条路径都覆盖；选型有对比论证。

---

### Part 4 — 参观历史（7.5%）

**要求**：保存已服务游客；记录、判断是否存在、计数、显示；两种排序：按年龄、以及**基于两项游客信息且完全独立于年龄**的排序；每次操作打印。

**设计**

- `private final List<Visitor> visitHistory = new ArrayList<>();`（允许重复：同一游客可多次乘坐；保持服务顺序；尾部追加 O(1)）。
- `recordVisit(Visitor)`：null 拒绝；`add`；打印当前历史人数。
- `hasVisited(Visitor)`：`visitHistory.contains(visitor)`，依赖 `Visitor.equals`（按 ID），打印“is/is not in history”。
- `getHistorySize()`：返回 `size()`（即 P6 的“seats”）。
- `displayHistory()`：按服务顺序遍历打印。
- `displayHistoryByAge()`：`new ArrayList<>(visitHistory)` → `Collections.sort(copy)`（自然序，按年龄）→ 打印。**绝不直接排序 `visitHistory`**，否则历史顺序被破坏。
- `displayHistoryByNameThenTicket()`：复制 → `Collections.sort(copy, new NameTicketComparator())` → 打印。
- `NameTicketComparator`：
  ```java
  int byName = a.getName().compareToIgnoreCase(b.getName());
  if (byName != 0) return byName;
  return a.getTicketType().compareToIgnoreCase(b.getTicketType());
  ```
  **不比较年龄**；若姓名与票种都相同，`Collections.sort` 是稳定排序，保持原服务顺序，结果仍确定。
- 数据设计上安排“同名但票种不同”的游客（如两位 `Zoe Adams`，一位 Day Pass、一位 Annual Pass），让第二种排序的 tie-break 可见。

**main 演示步骤**

1. 记录 Zoe(15, Day Pass)、Zoe(11, Annual Pass)、Liam(15, Day Pass)、Zoe(15, Day Pass) 共 4 条（同一人出现两次）。
2. 打印 `History size: 4`；`hasVisited(Liam)` 为 true；新 Visitor 同 ID 也应为 true（证明按 ID 判等）；陌生 ID 为 false。
3. 按服务顺序显示；再按年龄显示；再按“姓名→票种”显示。
4. 断言：排序展示后，`getHistorySnapshot().get(0)` 仍是第一条服务记录（历史未被排序破坏）。

**预期证据**

```
HIST  | history by name, then ticket (4 visitors):
    1. 3003 Zoe Adams (age 11, ticket='Annual Pass')
    2. 3001 Zoe Adams (age 15, ticket='Day Pass')
    3. 3002 Liam Chen (age 15, ticket='Day Pass')
    4. 3001 Zoe Adams (age 15, ticket='Day Pass')
```
（具体顺序取决于姓名排序；关键是同姓名时票种决定顺序，且不出现年龄参与。）

**HD 要点**：`List` 允许重复 + 保序；排序前复制；`Comparator` 与 `Comparable` 分工；第二种排序严格不含年龄；同名不同票种的可视化证据。

---

### Part 5 — 运营单个景点（12.5%）

**要求**：每个景点按自己的规则跑一个 cycle；Ride 在无操作员/无人/检查中拒绝并说明；Show 无人也演；每批人数因景点而异；记录 cycle 数；队列→历史的移动与日志。

**设计**

- `Attraction` 字段：`visitorsPerCycle`（构造器校验 ≥ 1）、`cyclesRun`。
- `runCycle()`（`final`）：
  ```java
  if (!canRun()) { log("CYCLE | " + name + " did not run: " + refusalReason()); return 0; }
  return serveBatch();
  ```
- `serveBatch()`：
  - `toServe = Math.min(visitorsPerCycle, waitingLine.size())`；
  - 循环 `poll()` → `visitHistory.add()`；
  - `cyclesRun++`；
  - `toServe == 0` 打印 “ran to an empty house; cycles=N”；否则打印服务人数、ID 列表、等待/历史/cycle 计数；
  - 返回 `toServe`（供 Part 8 汇总与断言）。
- `Ride.refusalReason()` 顺序：无操作员 → 检查中 → 无人等待。
- `Show.refusalReason()`：无操作员。
- 说明：`cyclesRun` 与 `visitorsPerCycle` 放基类，因为“每个景点都有”；差异只在 `canRun` 规则。

**main 演示步骤**

1. `Ride R104`（每批 2 人）分配操作员，排 5 人；打印初始 `cycles=0, waiting=5, history=0`。
2. 连续 `runCycle()` 三次：第 1 次 2 人、第 2 次 2 人、第 3 次 1 人；打印 `cycles=3, waiting=0, history=5`。
3. 第 4 次：拒绝，原因 “no visitors are waiting”。
4. 移除操作员，加 1 名游客，`runCycle()`：拒绝 “no operator is assigned”。
5. 重新分配；`beginInspection`；`runCycle()`：拒绝 “closed for inspection”；`completeInspection` 后再跑：成功。
6. `Show S202`（每批 50）分配操作员，空队列 `runCycle()`：成功，`cycles=1, history=0`，日志 “empty house”。
7. `Show S203` 无操作员：拒绝 “no operator is assigned”。

**HD 要点**：模板方法把“流程”与“规则”分离；三种拒绝原因各有日志；空场 show 仍计 cycle；队列与历史在同一 cycle 中衔接；断言覆盖成功与拒绝。

---

### Part 6 — 管理园区（7.5%）

**要求**：持有许多景点；按 ID 直接取；每景点 seats（同一游客多次算多座）；全园 distinct（同一游客只算一次）；注册与查找有日志。

**设计**

- `Park`：
  - `private final Map<String, Attraction> attractionsById = new HashMap<>();`
  - `private final List<Attraction> registrationOrder = new ArrayList<>();`（保证报告顺序稳定；`HashMap` 不保证迭代顺序）
  - `register(Attraction)`：null / 重复 ID 拒绝；`put` + `add`；打印注册日志。
  - `findById(String)`：`attractionsById.get(id.trim())`；找到/找不到都打印；另提供无日志的 `getAttraction(id)` 供程序内部使用。
  - `reportSeatCounts()`：按 `registrationOrder` 打印每个景点的 `getHistorySize()`。
  - `countDistinctVisitors()`：`Set<Visitor> unique = new HashSet<>();` 对每个景点 `unique.addAll(history)`；返回 `size()`。
  - `totalSeatsServed()`：累加各景点历史大小（可重复）。
- `HashSet` 去重依赖 `Visitor.equals/hashCode`（按 ID），这正是 Part 1 的设计目的。
- seats 与 distinct 的区别要在演示中明确：同一游客在两个景点各出现一次 → seats=2、distinct=1。

**main 演示步骤**

1. 创建 Park，注册 `Ride R101`、`Show S201`、`Ride R102`；再注册重复 `R101`，观察拒绝。
2. 编排历史：Mia 在 R101 与 S201 各一次；Jack 在 R101 与 R102 各一次；Ella 在 S201 一次。
3. `findById("R102")` 找到；`findById("X999")` 找不到并打印。
4. `reportSeatCounts()` → R101=2、S201=2、R102=1；`totalSeatsServed()`=5。
5. `countDistinctVisitors()` → 3（Mia、Jack、Ella）。
6. 断言以上数字。

**HD 要点**：Map 的 O(1) 查找 vs List 的 O(n) 扫描；注册顺序列表保证报告确定性；`HashSet` 去重与历史 `List` 允许重复形成对照；seats 与 distinct 两个口径都演示。

---

### Part 7 — 备份与恢复（15%）

**要求**：把景点、操作员、各队列、各历史写入文件；重启后完整恢复；处理文件缺失、不可读、格式坏行；打印成功/失败信息；资源必关；单文件或每景点一文件自选并论证。

**设计选择：单文件 + 类型化记录**

- 文件：`data/park-data.txt`，首行 `#PROG2004 A2 PARK DATA v1`。
- 优点：一次快照一致；操作员/游客只存一份；恢复时不会出现“景点文件之间引用不一致”；文件数量可控。
- 备选“每景点一文件”：隔离性好，但人员重复存储、跨文件一致性难保证、打开文件数多；不选，并在 README/视频中说明理由。

**记录格式**

| 记录 | 格式 | 说明 |
|---|---|---|
| 注释 | `#...` | 加载时跳过 |
| 员工 | `STAFF,<id>,<name>,<age>,<position>` | 只保存操作员；如需保存全部员工，可扩展 |
| 游客 | `VISITOR,<id>,<name>,<age>,<ticketType>` | 所有出现在队列/历史中的游客，按 ID 去重 |
| 景点 | `ATTRACTION,<RIDE\|SHOW>,<id>,<name>,<visitorsPerCycle>,<cyclesRun>,<operatorId?>` | 操作员可为空 |
| 队列 | `QUEUE,<attractionId>,<visitorId>,<visitorId>...` | 顺序即排队顺序 |
| 历史 | `HISTORY,<attractionId>,<visitorId>,...` | 顺序即服务顺序；允许重复 ID |

示例：

```
#PROG2004 A2 PARK DATA v1
STAFF,1101,Nina Rossi,31,Ride Operator
STAFF,1102,Omar Haddad,26,Show Host
VISITOR,4101,Grace Kim,19,Day Pass
VISITOR,4102,Henry Ford,33,Day Pass
VISITOR,4103,Isla Moore,8,Day Pass
VISITOR,4104,Jonas Weber,45,Day Pass
VISITOR,4105,Kira Santos,27,Day Pass
VISITOR,4106,Lena Ortiz,27,Day Pass
ATTRACTION,RIDE,R401,Sky Drop,2,1,1101
ATTRACTION,SHOW,S401,Light Parade,25,1,1102
QUEUE,R401,4103
HISTORY,R401,4105,4101,4102
QUEUE,S401,4106
HISTORY,S401,4101,4104
```

**保存算法**

1. 用 `Map<String, Staff>`、`Map<String, Visitor>` 收集：操作员 + 各队列 + 各历史；按 ID 去重。
2. 按 ID 排序写 `STAFF`、`VISITOR`（输出稳定，便于对比）。
3. 按注册顺序写 `ATTRACTION`。
4. 按注册顺序写非空 `QUEUE` / `HISTORY`。
5. `PrintWriter` 包 `BufferedWriter` 包 `FileWriter`，`try-with-resources`；目录不存在先 `mkdirs()`。
6. 成功后打印“written to ... (N attractions)”。

**加载算法**

1. `File` 判 `exists()`、`isFile()`；缺失/目录 → 打印原因，返回空 `Park`。
2. `BufferedReader` 逐行读；`try-with-resources`；`FileNotFoundException`/`IOException` 分别捕获。
3. 先按记录类型分桶（`STAFF`、`VISITOR`、`ATTRACTION`、`QUEUE`、`HISTORY`），再按依赖顺序处理；这样手改文件的行序不影响恢复。
4. 每条记录：
   - 字段数校验（`expect/expectAtLeast`）；
   - `parseInt` 包 `NumberFormatException`，抛出带字段名的 `IllegalArgumentException`；
   - 构造对象；重复 ID 警告并保留第一个；
   - 未知类型、未知引用、坏数字 → **跳过该行**，打印 `LOAD | line N skipped: ...`，继续。
5. 队列/历史按文件中的 ID 顺序调用 `restoreVisitorToLine` / `restoreVisit`（包内可见，不打印）。
6. 结束打印 `restored X attractions, Y staff, Z visitors`；有跳过则打印 skipped/warnings 汇总。
7. 关键：`load` 永不抛出到 `main`；任何失败都返回可用的 `Park`（可能为空）。

**一致性验证**

- `Park.signature()`：按注册顺序拼接 `id|operatorId|queueIds|historyIds|cycles`，用 `;` 分隔。
- 保存前后、加载后用 `equals` 比较；打印 `State matches after reload: true`。
- 另外逐景点比较 `getWaitingLineSize()`、`getHistorySize()`、`getOperator().getId()`、`getCyclesRun()`。

**main 演示步骤**

1. 构建 2 个景点、2 名操作员、每个景点有等待与历史（含同一游客跨景点）；打印保存前状态。
2. `saveTo("data/park-data.txt")`；打印结果与文件路径。
3. `Park.loadFrom(...)` 到全新 Park；打印恢复后状态；`signature` 对比 → true。
4. 缺失文件 `data/missing-park.txt`：打印 “no backup ... starting with an empty park”，景点数 0。
5. 坏文件：写入一行 `ATTRACTION,RIDE,R402,Broken Ride,not-a-number,0,1101`，加载后该行被跳过，后面的好行仍恢复；打印 skipped 统计。
6. 不可读：把加载路径指向 `data` 目录（`isFile()` 为 false）→ 打印 “is not a file”，返回空园；或用只读/占用文件触发 `IOException`。
7. 打印文件内容（可选），证明格式与人工可读性。

**HD 要点**：容错加载（坏行不拖垮全园）；分桶处理；资源关闭有 `try-with-resources` 证据；缺失/目录/坏行/坏数字/未知引用五类失败都有日志；`signature` 做机器可验证的一致性证明；单文件决策有理由。

---

### Part 8 — 并发运行（10%）

**要求**：多个景点同时跑 cycle；等待全部结束；维护一个全园共享的服务总数；每景点运行时更新；处理共享值的竞争。

**设计**

- 先判空：`registrationOrder.isEmpty()` 时打印并直接返回，避免 `newFixedThreadPool(0)` 抛异常。
- `Park.runAllConcurrently(int rounds)`：
  ```java
  int poolSize = Math.min(registrationOrder.size(), 4);
  ExecutorService pool = Executors.newFixedThreadPool(poolSize);
  List<Callable<Integer>> tasks = new ArrayList<>();
  for (Attraction a : registrationOrder) tasks.add(new AttractionTask(a, rounds));
  try {
      List<Future<Integer>> results = pool.invokeAll(tasks); // 阻塞到全部完成
      int sum = 0;
      for (Future<Integer> f : results) sum += f.get();
      log("CONC | all finished; tasks served " + sum);
  } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      log("CONC | interrupted");
  } catch (ExecutionException e) {
      log("CONC | a task failed: " + e.getCause());
  } finally {
      pool.shutdown();
      try { pool.awaitTermination(30, TimeUnit.SECONDS); }
      catch (InterruptedException e) { Thread.currentThread().interrupt(); }
      if (!pool.isTerminated()) pool.shutdownNow();
  }
  ```
- `AttractionTask implements Callable<Integer>`：循环 `rounds` 次 `attraction.runCycle()`，累加返回值并返回；每次 cycle 打印线程名（或由 `runCycle` 日志自然体现）。
- 共享总数：`Park` 持有 `private int totalVisitorsServed;`，提供
  ```java
  public synchronized void recordVisitorsServed(int served) { ... }
  public synchronized int getTotalVisitorsServed() { ... }
  ```
  `Attraction` 在 `Park.register` 时通过包内方法 `attachPark(this)` 获得 `Park` 引用；`serveBatch()` 成功后调用 `park.recordVisitorsServed(toServe)`。
- 为什么这样安全：
  - 每个景点只被一个 worker 操作，其 `Queue/List/cyclesRun` 不存在并发写；
  - 唯一共享的是 `Park.totalVisitorsServed`，用 `synchronized` 保证读-改-写原子；
  - `invokeAll` 返回时所有任务已完成，主线程再读总数不会读到“半成品”。
- 竞争说明（视频里讲）：`total += served` 是“读—加—写”三步，两个线程可能同时读到旧值，导致丢失更新；`synchronized` 让同一时刻只有一个线程进入。
- 若课件讲了 `AtomicInteger`，可替换为 `AtomicInteger` 并在视频里对比；否则坚持 `synchronized`（Module 6 核心）。

**main 演示步骤**

1. 新建 Park，3 个景点（2 Ride + 1 Show），每个都有操作员；两个 Ride 的等待人数分别不少于 `4 × visitorsPerCycle`（例如每批 2 人配 8 人，每批 3 人配 9 人），保证 4 次 cycle 都能成功；Show 可空场。
2. 打印运行前 `seats`、`cycles`、`park total`（应为 0）。
3. `park.runAllConcurrently(4)`；观察不同线程名交替输出。
4. 打印运行后：每个景点 `cycles == 4`（Ride 已按 4 批配足等待人数；Show 空场也计 cycle）；`park total == 运行后 seats - 运行前 seats`；`park total == Σ history.size()`。
5. 断言全部通过。
6. 可选压力验证：循环 100 次“新建小园 + 并发跑”，统计 `total` 与 `Σ seats` 不一致次数应为 0。为避免刷屏，可把循环内 `System.out` 临时重定向到 `data/stress-log.txt`（`try/finally` 恢复），只打印汇总；若课件未讲 `System.setOut`，则跳过此项，改为 10 次并接受少量输出。

**HD 要点**：线程池而非手写 `Thread`；`invokeAll` 同时解决“并发”与“等待全部完成”；共享计数器有明确同步策略；用两个独立口径（任务返回值和园内计数）交叉验证；能解释竞争条件。

---

## 6. 关键设计决策（视频与答辩的“为什么”）

| # | 决策 | 备选 | 选择理由（可直接用于视频） |
|---|---|---|---|
| 1 | `Person` 不可变，校验放构造器 | setter + 运行时校验 | 对象一旦存在就合法；无非法状态窗口；线程安全；符合“外部只读” |
| 2 | `Person` 抽象基类 | Staff/Visitor 各自重复 id/name/age | 消除重复；共享 `equals/hashCode/toString` 骨架；体现继承 |
| 3 | `Attraction` 抽象类，构造器 `protected` | 普通类 + `type` 字段 | 禁止“泛化景点”；共享状态只写一次；子类强制实现规则 |
| 4 | `runCycle()` 模板方法 `final` | Ride/Show 各自复制一套服务流程 | 流程只写一次；子类只提供 `canRun/refusalReason`；防止破坏顺序 |
| 5 | `Inspectable` 接口 | 让 `Ride` 与 `Toilet` 共有一个基类 | 二者无语义亲缘；接口支持“无关类型同一契约”；契约最小化 |
| 6 | 操作员用关联字段 | 让 Attraction 继承 Staff | 景点不是员工；关联可替换、可移除；符合现实 |
| 7 | `equals/hashCode` 按“类 + ID” | 按姓名+年龄 | ID 才是身份；同名同年龄可能是两个人；Staff/Visitor 同号也不能混 |
| 8 | `compareTo` 按年龄 | 按姓名 | Brief 明确要求按年龄排序；ID 仅作同年龄稳定 tie-break |
| 9 | 第二种排序用“姓名 + 票种” | 姓名 + 年龄 | Brief 要求“fully independent of age”；年龄已在 `compareTo`，不能复用 |
| 10 | 排序前复制历史 | 直接 `Collections.sort(visitHistory)` | 历史必须保持服务顺序；展示排序是“视图”，不是“改数据” |
| 11 | 等待线 `Queue` + `LinkedList` | `ArrayList` / `PriorityQueue` | FIFO、O(1) 出队、无上限；接口表达意图 |
| 12 | 历史 `List` + `ArrayList` | `Set` / `LinkedList` | 允许重复、保序、尾部追加快；`Set` 会丢重复，违背“同一游客可多次” |
| 13 | 园区 `HashMap` + 注册顺序 `List` | 只用一个 `List` 或 `HashMap` | Map 提供 O(1) 按 ID 查找；List 保证报告顺序稳定 |
| 14 | 单文件 CSV + 类型化记录 | 每景点一个文件 | 快照一致、人员去重、恢复简单；坏行可跳过 |
| 15 | 加载“分桶 + 逐行容错” | 全有或全无 | 一行坏数据不应丢整园数据；符合 Brief 的 graceful 要求 |
| 16 | 并发用固定线程池 + `invokeAll` | 手写 `Thread` + `join` | 复用线程、结构化等待；Brief 提示“ready-made pool” |
| 17 | 共享计数用 `synchronized` | 裸 `int++` | 防止丢失更新；Module 6 核心机制；易解释 |
| 18 | 不设日志开关 | 压力测试时关日志 | 日志是唯一验收窗口；关闭会削弱证据；用输出重定向代替 |

---

## 7. 集合选型总表

| 集合 | 声明类型 | 用途 | 关键操作复杂度 | 为什么不是别的 |
|---|---|---|---|---|
| `LinkedList` | `Queue<Visitor>` | 等待线 | `offer/poll` O(1) | `ArrayList` 头部删除 O(n)；`PriorityQueue` 非 FIFO |
| `ArrayList` | `List<Visitor>` | 参观历史 | 尾部 `add` 均摊 O(1)；`contains` O(n) | `HashSet` 去重会丢“同一游客多次”；`LinkedList` 内存开销大、随机访问慢 |
| `ArrayList` | `List<Attraction>` | 注册顺序 | `add` O(1)，遍历 O(n) | `HashMap` 迭代顺序不稳定，报告会变 |
| `HashMap` | `Map<String,Attraction>` | 按 ID 查找 | `get/put` 平均 O(1) | `ArrayList` 查找 O(n)；`TreeMap` O(log n) 且无必要 |
| `HashSet` | `Set<Visitor>` | 全园去重 | `add` 平均 O(1) | `ArrayList.contains` O(n)；`TreeSet` 需要排序且 O(log n) |
| `ArrayList` | `List<String>` | 员工检查日志 | 尾部 `add` O(1) | 无需按键查找，`List` 足够 |

> 视频里每个集合都要“指代码 + 说一句为什么”，这张表就是提词器。

---

## 8. 持久化失败矩阵（Part 7 的评分点）

| 失败场景 | 触发方式 | 期望行为 | 日志示例 |
|---|---|---|---|
| 文件不存在 | 路径指向未创建文件 | 返回空 Park，不崩溃 | `LOAD  \| no backup at data/missing-park.txt; starting with an empty park` |
| 路径是目录 | 传入 `data` | 识别 `!isFile()`，返回空 Park | `LOAD  \| data is not a file` |
| 无读权限/被占用 | 只读或锁文件 | 捕获 `IOException`，返回空 Park | `LOAD  \| could not read ...: ...` |
| 坏数字 | `not-a-number` | 跳过该行，保留其他记录 | `LOAD  \| line 3 skipped: visitors per cycle is not a number: not-a-number` |
| 字段数不对 | 少一列 | 跳过该行 | `LOAD  \| line 5 skipped: expected 6 to 7 fields, found 5` |
| 未知记录类型 | `ALIEN,...` | 跳过并警告 | `LOAD  \| line 7 skipped: unknown record type 'ALIEN'` |
| 未知景点引用 | `QUEUE,X999,...` | 跳过该记录 | `LOAD  \| line 8 skipped: queue refers to unknown attraction X999` |
| 未知游客引用 | `QUEUE,R401,9999` | 跳过该 ID，保留其他 | `LOAD  \| line 9: visitor 9999 not found in the queue record` |
| 重复员工/游客 ID | 两行同 ID | 保留第一个，警告 | `LOAD  \| line 4: duplicate visitor id 4101; first one kept` |
| 重复景点 ID | 两行同 ID | 第二个跳过 | `LOAD  \| line 6 skipped: duplicate attraction id R401` |
| 写文件失败 | 目录只读/磁盘满 | 捕获 `IOException`，返回 false | `SAVE  \| could not write ...: ...` |

**资源关闭**：保存与加载都用 `try-with-resources`；即使 `parseInt` 抛异常，流也会关闭。演示时可在视频里指这一行说明“编译器保证 close”。

---

## 9. 并发设计补充

### 9.1 线程模型

- 主线程：创建园、注册景点、调用 `runAllConcurrently`。
- 工作线程池：`newFixedThreadPool(min(n, 4))`；每个景点一个 `Callable<Integer>`。
- 每个景点内部状态（队列、历史、cyclesRun）只被一个 worker 访问 → 无需为它们加锁。
- 唯一共享：`Park.totalVisitorsServed` → `synchronized` 方法。
- `invokeAll` 返回即“全部完成”；`shutdown + awaitTermination` 保证线程池收尾。

### 9.2 为什么 `int++` 会错

`totalVisitorsServed += served` 等价于：
1. 读 `totalVisitorsServed`；
2. 加 `served`；
3. 写回。
两个线程可能同时读到同一个旧值，后写者覆盖先写者 → 丢失更新。`synchronized` 让三步成为一个原子临界区。

### 9.3 验证口径

| 口径 | 来源 | 期望 |
|---|---|---|
| 任务返回值和 | `Future<Integer>.get()` 累加 | `S1` |
| 园内计数器 | `park.getTotalVisitorsServed()` | `S2` |
| 历史增量 | 运行后 `totalSeatsServed()` - 运行前 | `S3` |
| 断言 | `S1 == S2 == S3` | 全部相等 |

三个口径独立，能同时发现“任务没跑完”“计数器丢更新”“历史没记上”三类错误。

---

## 10. `AssignmentTwo` 结构与自检

### 10.1 main 骨架

```java
public static void main(String[] args) {
    System.out.println("PROG2004 Assignment 2 - Theme Park Management");
    System.out.println("Tongqi Zhang 25259696");

    // ================= PART 1 - PEOPLE =================
    demoPart1();

    // ================= PART 2 - ATTRACTIONS =================
    demoPart2();

    // ================= PART 3 - WAITING LINE =================
    demoPart3();

    // ================= PART 4 - VISIT HISTORY =================
    demoPart4();

    // ================= PART 5 - OPERATING AN ATTRACTION =================
    demoPart5();

    // ================= PART 6 - MANAGING THE PARK =================
    demoPart6();

    // ================= PART 7 - BACKUP AND RESTORE =================
    demoPart7();

    // ================= PART 8 - CONCURRENCY =================
    demoPart8();

    printCheckSummary();
}
```

- 每部分一个 `private static void demoPartX()`，但 `main` 内的八段注释是“分段证据”，不要省。
- 每个 demo 内部用 `check("...", condition)` 做轻量断言，输出 `[PASS]`/`[FAIL]`；末尾汇总。
- 不使用 JUnit（未教）；自检工具是普通静态方法：
  ```java
  private static int passed = 0;
  private static int failed = 0;
  private static void check(String label, boolean ok) {
      System.out.println((ok ? "[PASS] " : "[FAIL] ") + label);
      if (ok) passed++; else failed++;
  }
  ```
- 数据固定、无随机、无当前时间 → 每次输出一致，便于视频与复核。
- 全部输出 ASCII；不打印中文，避免 GBK 控制台乱码。

### 10.2 输出风格

- 每部分标题：
  ```
  ============================================================
  PART 3 - WAITING LINE
  ============================================================
  ```
- 关键行带前缀；断言行单独 `[PASS]/[FAIL]`。
- 结尾：
  ```
  ============================================================
  DEMONSTRATION COMPLETE: 42 passed, 0 failed
  ============================================================
  ```

---

## 11. 代码规范与 Javadoc 标准

| 项 | 标准 |
|---|---|
| 缩进 | 4 空格；行宽 ≤ 100 |
| 命名 | 类 `PascalCase`；方法/变量 `camelCase`；常量 `UPPER_SNAKE` |
| 修饰符 | 字段尽量 `private final`；工具方法 `private static`；不必要不用 `public` |
| 魔法值 | 提取常量：`MAX_AGE`、`DEFAULT_TICKET`、`HEADER`、`TYPE_RIDE` 等 |
| 导入 | 逐个导入，不用 `*`；删除未使用导入 |
| 异常 | 构造器非法参数抛 `IllegalArgumentException`；状态错误抛 `IllegalStateException`；I/O 捕获并转日志 |
| 日志 | 统一前缀；一条日志说清“谁、做了什么、结果、当前计数” |
| 注释 | Javadoc 解释“意图/契约/参数/返回/异常”；行内注释解释“为什么”，不复述代码 |
| 编码 | 源文件 UTF-8；输出 ASCII；换行 LF |
| 类文件 | 一个文件一个 public 类；默认包（与 Brief 的 `src/AssignmentTwo` 一致） |

**Javadoc 模板**

```java
/**
 * Adds a visitor to the back of this attraction's waiting line.
 *
 * <p>The line is a FIFO queue, so the visitor who has waited longest is the
 * next one served. A visitor already in the line is rejected: one person must
 * not occupy two places.</p>
 *
 * @param visitor the visitor joining the line; must not be {@code null}
 * @return {@code true} if the visitor was added, {@code false} if it was
 *         {@code null} or already waiting
 */
public boolean addVisitor(Visitor visitor) { ... }
```

**行内注释只写“为什么”**

```java
// Copy before sorting: the history must keep the order visitors were served.
List<Visitor> ordered = new ArrayList<>(visitHistory);
Collections.sort(ordered);
```

---

## 12. 验证矩阵（提交前逐项打勾）

| ID | 要求 | 操作 | 期望 | Part |
|---|---|---|---|---|
| T01 | 人物全字段可打印 | `println(visitor)` | 含 id/name/age/ticket | 1 |
| T02 | 游客按年龄排序 | `Collections.sort` | 年龄非降序；同龄按 ID | 1 |
| T03 | 同一人按 ID 判等 | 同 ID 两对象 | `equals=true`，hash 相同 | 1 |
| T04 | 非法人物被拒 | 非数字 ID / 空名 / 年龄 200 | 抛 `IllegalArgumentException` | 1 |
| T05 | 不能创建泛化景点 | 尝试 `new Attraction(...)` | 编译失败（抽象类） | 2 |
| T06 | Ride 检查中关闭 | begin → status | `CLOSED FOR INSPECTION` | 2 |
| T07 | 检查中不能运行 | begin → `runCycle` | 拒绝，日志含 “closed for inspection” | 2 |
| T08 | 同一接口处理 Ride/Toilet | `performInspection(ride/toilet)` | 两次都成功，日志正确 | 2 |
| T09 | Show 不可检查 | `show instanceof Inspectable` | `false` | 2 |
| T10 | 等待线 FIFO | 加 4 人 → 取 1 人 | 取出的正是第 1 个 | 3 |
| T11 | 空队列取人 | 空 → `serveNextVisitor` | 返回 null + 提示 | 3 |
| T12 | 历史允许重复 | 同一游客记录两次 | size=2 | 4 |
| T13 | 历史查找 | `hasVisited` | 同 ID 为 true，陌生为 false | 4 |
| T14 | 按年龄展示 | `displayHistoryByAge` | 年龄非降序 | 4 |
| T15 | 第二种排序不含年龄 | 同名不同票种 | 票种决定顺序；年龄不参与 | 4 |
| T16 | 排序不破坏历史 | 排序后再看快照 | 首条仍是原第一条 | 4 |
| T17 | Ride 批量正确 | 每批 2，5 人 | 2/2/1，cycles=3 | 5 |
| T18 | Ride 三种拒绝 | 无操作员/无人/检查中 | 三种原因都出现 | 5 |
| T19 | Show 空场 | 空队列 + 有操作员 | 成功，cycles=1，history=0 | 5 |
| T20 | Show 无操作员 | 空队列 + 无操作员 | 拒绝 | 5 |
| T21 | 按 ID 查找 | `findById("R102")` | 返回正确对象 | 6 |
| T22 | 重复注册拒绝 | 同 ID 两次 | 第二次 false | 6 |
| T23 | seats 可重复 | 同一游客两景点 | seats 合计 2 | 6 |
| T24 | distinct 去重 | 同上 | distinct=1（该游客） | 6 |
| T25 | 保存/恢复一致 | save → load → signature | `true` | 7 |
| T26 | 缺失文件 | load 不存在路径 | 空园 + 提示 | 7 |
| T27 | 坏行跳过 | 一行坏数字 | 其他景点仍加载 | 7 |
| T28 | 目录路径 | load `data` | 提示 not a file | 7 |
| T29 | 并发全部完成 | 3 景点 × 4 cycles（Ride 配足等待人数） | 每景点 cycles=4 | 8 |
| T30 | 总数正确 | 运行后比较三口径 | S1=S2=S3 | 8 |

---

## 13. 视频脚本（≤ 5:00，建议 4:40）

| 时间 | 内容 | 屏幕/代码定位 |
|---|---|---|
| 0:00–0:20 | 自我介绍、题目、整体架构一句话 | 类图 / `src` 目录 |
| 0:20–0:50 | **封装**：`Person` 的 `private final` + 构造器校验；为什么不可变 | `Person.java` 构造器 |
| 0:50–1:20 | **继承**：`Person → Staff/Visitor`；`Attraction → Ride/Show` | 类声明行 |
| 1:20–1:50 | **多态**：`Staff.performInspection(Inspectable)` 同时接受 Ride 与 Toilet；`runCycle` 的模板方法 | `Staff.java`、`Ride.java`、`Show.java` |
| 1:50–2:20 | **抽象**：`Attraction` 抽象类禁止泛化；`Inspectable` 接口只放检查契约 | `Attraction.java` 类声明、`Inspectable.java` |
| 2:20–3:20 | **集合**：`LinkedList` 队列、`ArrayList` 历史、`HashMap` 园区、`HashSet` 去重；逐个指字段并说理由 | `Attraction.java`、`Park.java` 字段 |
| 3:20–3:50 | **I/O**：单文件 CSV、`try-with-resources`、坏行跳过 | `ParkStorage.java` save/load |
| 3:50–4:20 | **并发**：线程池 + `invokeAll`；`synchronized` 计数；为什么 `int++` 会丢更新 | `Park.java` runAllConcurrently / recordVisitorsServed |
| 4:20–4:40 | 运行结果：8 部分全过，`DEMONSTRATION COMPLETE: N passed, 0 failed` | 控制台末尾 |

**录制注意**

- 先写逐字稿并计时彩排 2 次；语速约 150 词/分钟。
- 代码字体 ≥ 18pt；只展示关键行，不滚动全文件。
- 不照读 Javadoc；说“为什么这样设计”。
- 结尾留 2 秒，确保不超过 5:00。
- 上传 SCU OneDrive → 共享 → “任何有链接的人可查看” → 复制链接 → 无痕窗口验证。

---

## 14. 提交清单与模板

### 14.1 目录与压缩

```
A2-<username>/
├── src/
│   ├── AssignmentTwo.java
│   ├── Person.java
│   ├── Visitor.java
│   ├── Staff.java
│   ├── Inspectable.java
│   ├── Attraction.java
│   ├── Ride.java
│   ├── Show.java
│   ├── Toilet.java
│   ├── NameTicketComparator.java
│   ├── Park.java
│   └── ParkStorage.java
├── data/
│   └── park-data.txt          (示例/生成物)
└── README.md                  (运行方式、设计摘要、集合选型)
```

- 压缩包命名：`A2-<username>.zip`；压缩的是**项目根目录**，解压后能看到 `src/`。
- 删除 `out/`、`.idea/`、`.class`、临时日志；保留 `README.md` 与 `data/` 示例。
- 验证：解压到临时目录，`javac -encoding UTF-8 -d out src/*.java`，`java -cp out AssignmentTwo`，确认无路径依赖。

### 14.2 提交 comments 模板

```
GitHub repository: <link>   (private; tutor + unit assessor invited)
Video (SCU OneDrive): <link>
WakaTime report: attached as A2-<username>-WakaTime.png

GenAI declaration:
I acknowledge that I have used Generative AI tools to complete this assessment
in accordance with the conditions outlined in the Assessment Brief. I used
<tool name> to <research ideas / assist with learning / assist with debugging>.
```

> 若未使用 GenAI，则用 Brief 的另一句：`I acknowledge that I have not knowingly used GenAI to complete this assessment.`

### 14.3 WakaTime

- 第一小时就安装 IDE 插件并登录，项目名设为 `A2-<username>`。
- 截止前导出 dashboard 截图/PDF：显示日期范围、项目、总时长、每日分布。
- 文件名：`A2-<username>-WakaTime.png`（或 `.pdf`）。
- 建议时间 ≥ 8–10 小时，且分布在至少两天；今天就应开始产生记录。

### 14.4 GitHub

- 仓库名建议 `PROG2004-A2-ThemePark`；private；邀请 tutor 与 unit assessor。
- `.gitignore`：`out/`、`.idea/`、`*.class`、`data/stress-log.txt`。
- 提交节律：每个 Part 至少 2–3 次 commit；消息用英文、说清“做了什么”。
- 示例：
  ```
  chore: scaffold A2 project and README
  feat(part1): add immutable Person, Visitor and Staff with validation
  test(part1): demonstrate age ordering and id equality
  feat(part2): add abstract Attraction and Inspectable contract
  feat(part2): close rides during inspection and reject cycles
  feat(part3): implement FIFO waiting line with LinkedList
  feat(part4): add visit history and name/ticket comparator
  feat(part5): add template-method cycle with per-kind rules
  feat(part6): add Park registry with HashMap and distinct visitor count
  feat(part7): add tolerant CSV backup and restore
  test(part7): cover missing, malformed and unreadable files
  feat(part8): run attractions on a fixed thread pool with synchronized total
  docs: add Javadoc and README design rationale
  chore: final clean build and submission package
  ```
- **不要**最后一次性 `git add .` 冲历史；评分看“持续进度”。

---

## 15. 执行时间表（按北京时间，含时区缓冲）

> 假设从 12-06 17:00 开始；目标 12-07 19:00 提交，留 2 小时缓冲。

| 时间 | 任务 | 产出/提交 |
|---|---|---|
| 12-06 17:00–18:00 | 装 WakaTime、建 GitHub、建项目骨架、README、`.gitignore` | `chore: scaffold` |
| 18:00–21:00 | Part 1 + Part 2（重点：抽象/接口/模板方法） | `feat(part1)`、`feat(part2)` |
| 21:00–00:00 | Part 3 + Part 4（重点：集合选型、排序不含年龄） | `feat(part3)`、`feat(part4)` |
| 12-07 07:00–09:30 | Part 5（三种拒绝 + 空场 show） | `feat(part5)` |
| 09:30–12:00 | Part 6（Map/Set、seats vs distinct） | `feat(part6)` |
| 12:00–15:00 | Part 7（保存/恢复/坏行/缺失/目录） | `feat(part7)`、`test(part7)` |
| 15:00–16:30 | Part 8（线程池、synchronized、三口径验证） | `feat(part8)` |
| 16:30–17:30 | 全量运行、自检断言、Javadoc/风格、修 bug | `docs: ...`、`fix: ...` |
| 17:30–18:30 | 录视频（彩排→正式）、上传 OneDrive、拿链接 | 视频链接 |
| 18:30–19:00 | 导出 WakaTime、打 zip、写 comments、提交、解压复验 | **提交完成** |
| 19:00–20:59 | 缓冲：修最后问题、必要时重新提交 | 安全余量 |

**若进度落后，优先级**：P2（15%）→ P7（15%）→ P5（12.5%）→ 其余；但**八个部分都必须能运行**，不能缺段。视频宁可一遍过稿，也不要挤占 P7 的调试时间。

---

## 16. 风险登记

| # | 风险 | 可能性 | 影响 | 缓解 |
|---|---|---|---|---|
| R1 | GenAI Level 2 违规（AI 写代码/注释） | 高 | 学术不端 | 代码/注释本人写；AI 只做方案、评审、调试；按实际使用声明 |
| R2 | 时区误判导致迟交 | 中 | 0 分 | 以北京时间 20:59 为最坏截止；19:00 提交 |
| R3 | 使用未教概念（Web/NIO/stream/ArrayDeque） | 中 | 学术诚信审查/扣分 | §3.3 清单逐项核对；删 UI；用传统 API |
| R4 | Part 4 第二种排序含年龄 | 中 | 直接丢 P4 分 | `NameTicketComparator` 不含 age；断言检查 |
| R5 | 恢复不完整（操作员/顺序丢失） | 中 | 丢 P7 分 | `signature` 对比；逐景点计数；坏行测试 |
| R6 | 并发丢更新/死等 | 中 | 丢 P8 分 | `synchronized`；`invokeAll`；`awaitTermination`；三口径断言 |
| R7 | GitHub 历史太薄 | 中 | 丢专业实践分 | 每完成一个小功能就 commit；从今天开始 |
| R8 | 视频超 5 分钟 | 中 | 扣分/不接受 | 逐字稿 + 两次彩排；4:40 为目标 |
| R9 | zip 命名/内容错误 | 低 | 返工 | 解压到临时目录复验；命名 `A2-<username>.zip` |
| R10 | 废弃版本复用引发“无法解释” | 中 | 面试/学术不端 | 只把它当参考；每一行都要能讲；优先 clean-room 重写 |

---

## 17. 对“废弃版本”的审计（重要参考，不是提交物）

> 位置：`..\A2-TongqiZhang 25259696 废弃\`。已实测：`javac` 全量编译通过（JDK 26）。它覆盖了八个部分，质量不低，但**不能直接作为提交物**。

| 文件/部分 | 审计结论 | 处理建议 |
|---|---|---|
| `Person` / `Visitor` / `Staff` / `Inspectable` | 设计扎实：不可变、校验、接口最小化 | 可作为设计参考；若要复用，逐行改写并确保能讲解 |
| `Attraction` / `Ride` / `Show` / `Toilet` | 模板方法、关闭检查、空场 show 都正确 | 可参考；把 `ArrayDeque` 换成 `LinkedList`（若课件如此） |
| `NameAgeComparator` | **实质错误**：注释说“independent of age”，实现却按 name→age；违反 Brief | 必须改为 `NameTicketComparator`（name→ticketType，不含 age） |
| `Park` | HashMap + 注册顺序 + synchronized 计数，方向正确；但 total 只在并发 worker 中更新，顺序运行时可能陈旧 | 改为 `Attraction` 每次 `serveBatch` 通知 Park，保证 `total == Σ seats` |
| `ParkStorage` | 容错解析、分桶、行号诊断、`try-with-resources` 都很强 | 可参考；去掉 `setLoggingEnabled` 相关耦合 |
| `AssignmentTwo` | 八部分齐全；但带 `console`/`web` 模式；无自检断言；P4 排序调用了错误 comparator | **重写 main**：删 UI 模式；加 `check()`；修 P4 |
| `ParkOffice` / `ConsoleMenu` / `ParkWebServer` / `web/*` | **超出 Brief**：Brief 明确“no user interface”；`com.sun.net.httpserver` 未在单元教学中 | **全部删除**，不进入新项目 |
| `AttractionWorker` | `Runnable` 版本可用，但 `invokeAll + Callable` 更能体现“等待全部完成” | 改为 `Callable<Integer>` |
| `data/*.txt` | 示例格式清晰，坏行样例有用 | 保留思路，重建到新项目 |

**结论**：废弃版本约 60–70% 的设计可复用，但必须做四件事：① 删除全部 UI/Web；② 修 P4 排序；③ 重写 `main` 加断言；④ 重新梳理 `Park` 计数与日志。若时间允许，**clean-room 重写**更安全——因为视频答辩要求你能解释每一行，而复用来源不明的代码会在面试中暴露。

---

## 18. GenAI 合规与“优秀学生案例”的处理

### 18.1 Brief 的硬性规定（Level 2）

| 允许 | 禁止 |
|---|---|
| 研究想法 | **写解决方案代码** |
| 辅助学习 | **写代码注释/文档** |
| 辅助调试 | **制作讲解视频** |

> 原句：“You may not use GenAI to: Write the code for your solution; Write the comments to document the code; Create the video to explain your solution.”

### 18.2 这份方案是什么

- 本文件是**方案、架构与评审意见**，属于“研究想法 / 辅助学习”范畴，不包含提交用代码。
- 如果下一步让我生成完整实现，那将越过 Level 2 的“不得代写代码/注释”红线；若提交，必须声明，且可能被要求面试解释。
- 若这是**教师用的优秀案例**（而非学生提交件），应明确标注 “Teaching exemplar — not a student submission”，不要以学生名义提交。

### 18.3 建议的三种协作模式（请选择）

| 模式 | 我做什么 | 你做什么 | 合规性 |
|---|---|---|---|
| **A. 教练模式（推荐）** | 设计、伪代码、逐行评审、调试、测试用例 | 自己敲全部代码与 Javadoc；自己录视频 | 合规 |
| **B. 参考实现模式** | 生成一份明确标注“教学参考、不可提交”的完整实现 | 自己重写一遍并理解每一行；视频自己讲 | 若提交需声明，仍有风险 |
| **C. 代写模式** | 生成可提交代码与注释 | 直接提交 | **违反 Level 2，不建议** |

### 18.4 如果实际使用了 AI，声明模板

```
I acknowledge that I have used Generative AI tools to complete this assessment
in accordance with the conditions outlined in the Assessment Brief. I used
DeepSeek to research design ideas, review my code and assist with debugging.
I wrote all submitted code and comments myself and can explain every part of
the solution.
```

> 声明必须与事实一致；不要写“未使用”而实际使用了。

---

## 19. 待确认问题（回复后即可开工）

1. **提交主体**：这份作业是以 Tongqi Zhang（学生）名义提交，还是教师用“优秀学生案例”？这决定 GenAI 合规策略。
2. **MySCU username**：是 `25259696`，还是另有 username？zip 与项目名必须是 `A2-<username>`。
3. **IDE**：IntelliJ / VS Code / Eclipse？影响项目结构、WakaTime 插件与运行配置。
4. **GitHub / WakaTime**：仓库是否已建？WakaTime 是否已安装并登录？若没有，第一步就做。
5. **废弃版本来源**：是否为你本人所写、是否允许参考/复用？若来源不明，建议 clean-room 重写。
6. **课件范围**：是否允许我在 DSH 浏览器（蓝色边框窗口）登录一次 SCU Learn，核对 Modules 3–6 的具体 API？这能避免“用了未教概念”。
7. **下一步指令**：A) 只做方案与评审；B) 出详细伪代码/接口骨架；C) 生成教学参考实现（明确标注不可直接提交）；D) 其他。

---

## 附录 A：交付前 10 分钟 checklist

- [ ] `javac -encoding UTF-8 -d out src/*.java` 零错误零警告
- [ ] `java -cp out AssignmentTwo` 八部分全部输出，末尾 `0 failed`
- [ ] 控制台无乱码、无 `Exception in thread "main"`
- [ ] `data/park-data.txt` 可被重新加载，`signature` 一致
- [ ] 缺失文件、坏行、目录路径三种失败都有清晰日志
- [ ] 并发运行 `cycles` 与 `total` 断言通过
- [ ] Javadoc 覆盖所有 public 类/方法；无未使用导入
- [ ] `README.md` 含运行命令、类图/说明、集合选型
- [ ] zip 解压后能独立编译运行；命名 `A2-<username>.zip`
- [ ] WakaTime 截图/PDF 已附；GitHub 链接可访问（tutor 已邀请）
- [ ] 视频 ≤ 5:00，OneDrive 链接无痕窗口可打开
- [ ] comments 含 GitHub、视频、WakaTime、GenAI 声明
- [ ] 已在截止前至少 2 小时提交，并保留提交回执截图
