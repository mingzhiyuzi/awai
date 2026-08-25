# Awai（淡）项目协作说明

## 1. 项目定位

- 工程名：`Awai`
- 产品名：`淡`
- 产品类型：原生 Android 社交 App
- 工程路径：`D:\workspace\XMLProjects\Awai`
- 项目性质：求职导向的完整实战项目，不是单纯展示页面的 Demo。

用户已有约两年 Jetpack Compose 公司项目经验，熟悉 Kotlin 和 Compose，但没有独立完成过传统 XML/View 项目。用户曾学习《第一行代码》和相关 Android 教程，但尚未系统掌握传统 View 体系。

核心目标是尽快补齐中国境内主流 Android 应用层岗位所需能力，尽早投递简历和参加面试。学习必须兼顾新业务开发、存量项目维护、遗留代码排查和渐进式重构。

## 2. 时间与执行原则

用户目前仍在职且单休，学习时间紧张。执行方案采用约 6 周的求职冲刺节奏，第 2 周开始投递，不等待项目全部完成。

协作时遵循以下原则：

1. 优先完成招聘高频、能写进简历、能在面试中讲清楚的内容。
2. 不先进行数月理论学习；知识点直接嵌入真实社交业务。
3. 不一次性生成整个项目。用户负责编写主要代码，Codex 提供需求、原理讲解、分步提示和 Code Review。
4. 遇到困难时按“方向提示 → 伪代码 → 局部示例 → 完整讲解”的顺序帮助。
5. 先理解基础问题，再引入框架；避免框架掩盖 View、生命周期、线程和数据流原理。
6. 不追求把所有新 Jetpack 库都塞进项目，优先覆盖国内招聘的共同技术栈。
7. 所有示例、类名、数据模型和需求必须符合社交 App 业务，避免 `DemoActivity`、`TestBean` 等无业务含义命名。

## 3. 技术路线

### 3.1 主干业务（约 70%）

- Kotlin
- XML + ViewBinding，补充 DataBinding 阅读和维护能力
- Activity + Fragment
- RecyclerView + DiffUtil/ListAdapter
- ConstraintLayout、CoordinatorLayout、AppBarLayout
- ViewPager2 + TabLayout
- MVVM + Repository
- ViewModel + LiveData 为传统 View 页面主要状态方案
- Coroutines，必要场景学习 Flow/StateFlow，并与 LiveData 对比
- Retrofit + OkHttp + Gson
- Room + SharedPreferences
- Glide
- Material Components
- JUnit 基础

主干页面重点学习 `LiveData.observe(viewLifecycleOwner)`、配置变化、进程重建、一次性事件、状态建模、Repository 边界和生命周期安全。

### 3.2 遗留业务（约 20%）

建立独立的发现/搜索遗留模块，使用：

- Java
- XML + DataBinding
- MVP
- RxJava 2 + RxAndroid
- Retrofit + OkHttp
- Dagger 2 基础
- RecyclerView
- SharedPreferences/SQLite 或 Room

用户既要从零写一个 Java + MVP + RxJava 2 功能，也要接手带有真实缺陷的遗留代码。训练内容包括 RxJava 调度、冷热流、背压、错误传播、`CompositeDisposable`、生命周期泄漏、搜索结果乱序和 Java/Kotlin 互操作。

之后进行渐进改造：

`Java → Java/Kotlin 混编 → Kotlin`  
`MVP → MVVM`  
`RxJava 2 → Coroutines/Flow`  
`DataBinding → 评估后保留或迁移 ViewBinding`

禁止在不了解原行为、没有必要测试保护的情况下全量重写遗留模块。

### 3.3 Android 原理与专项（约 10%）

- View 的 Measure、Layout、Draw
- 自定义 View 和自定义 ViewGroup
- Canvas、Paint、自定义属性
- 触摸事件分发与滑动冲突
- RecyclerView 缓存、复用、局部刷新和性能
- Handler、Looper、MessageQueue、Message
- HandlerThread、线程池、协程调度
- Java 内存模型与线程安全基础
- Binder、多进程与 IPC 基础
- 内存泄漏、卡顿、ANR、OOM 和启动性能
- Gradle、构建变体、混淆、签名和版本适配

## 4. 四大组件是必修内容

必须覆盖四大组件的真实使用和面试原理，不能只背定义。

### Activity

- 登录、主页及详情页承载
- 生命周期、配置变化、状态保存与恢复
- Intent、显式/隐式跳转、数据传递
- 启动模式、任务栈和 Activity Result API
- Window、Dialog、输入法和 WindowInsets

### Service

- 用社交 App 的消息连接或上传任务理解 Service
- started service 与 bound service
- 前台服务、通知渠道及后台启动限制
- Service 生命周期
- 不把普通短任务错误地全部放进 Service

### BroadcastReceiver

- 使用应用内业务事件或系统状态变化练习动态注册
- 静态注册与动态注册
- 有序/普通广播的基本区别
- Android 新版本导出和后台限制
- Receiver 生命周期短，不能执行耗时工作

### ContentProvider

- 使用社交 App 草稿、用户或图片数据制作小型共享实验
- URI、ContentResolver、CRUD、MIME 类型
- Provider 初始化时机
- FileProvider 的文件安全共享
- ContentProvider 与 Binder/跨进程访问的关系

另安排一个小型 Messenger 或 AIDL 实验区分：

- Handler/Looper：同一进程内的线程消息与调度机制
- Binder/Messenger/AIDL：跨进程通信机制

## 5. 社交 App 功能范围

### 登录与账号

- 登录、Token、自动登录、退出
- SharedPreferences 保存少量账号状态
- OkHttp 拦截器
- Java 登录页作为 Java 基础训练入口

### 首页动态流

- 文字、单图、九宫格等多类型动态
- 点赞、收藏、关注
- 下拉刷新、手写分页、错误重试
- Loading、Content、Empty、Error 状态
- RecyclerView 复用、DiffUtil 和局部刷新

### 动态详情与评论

- 评论、回复、展开收起
- 输入法适配
- 乐观更新与失败回滚
- Room 缓存与数据一致性

### 发现与搜索

- Java + MVP + RxJava 2 遗留模块
- 搜索防抖、热门搜索、历史记录、分页和收藏
- 网络失败读取缓存
- 后续进行渐进重构

### 个人主页

- 折叠头部
- TabLayout + ViewPager2
- 用户动态和收藏
- 嵌套滑动与事件冲突

### 消息能力

求职冲刺期不实现完整生产级 IM 后端，但需理解并实现必要的会话/消息模型、未读状态及消息连接或模拟机制，用于学习数据库、HandlerThread、Service、通知和并发一致性。

## 6. 必做自定义控件

1. 圆形头像进度控件：自定义属性、Canvas、Paint、`onDraw()`。
2. 自动换行标签 ViewGroup：`onMeasure()`、`onLayout()`、MarginLayoutParams。
3. 社交动态九宫格：动态测量、子 View 布局、点击处理、复用与性能。

至少完成一次真实滑动冲突处理，并能解释：

- `dispatchTouchEvent()`
- `onInterceptTouchEvent()`
- `onTouchEvent()`
- `requestDisallowInterceptTouchEvent()`
- `requestLayout()` 与 `invalidate()` 的区别

## 7. 六周里程碑

### 第 1 周：View 工程骨架

- Java 登录页
- XML + ViewBinding
- MainActivity + 多 Fragment
- ViewModel + LiveData 基础
- Activity/Fragment/View 生命周期
- Handler/Looper 小实验

### 第 2 周：RecyclerView 信息流

- 多类型动态列表
- DiffUtil、局部刷新、手写分页
- Glide 图片加载
- 九宫格自定义 ViewGroup
- 本周开始投递简历

### 第 3 周：MVVM 完整闭环

- Retrofit、OkHttp、Repository
- ViewModel + LiveData
- Room 缓存
- 动态详情和评论
- 页面状态、旋转、错误处理和数据一致性

### 第 4 周：Java + MVP + RxJava 2

- 发现/搜索遗留模块
- DataBinding、Dagger 2 基础
- RxJava 操作符、调度、错误恢复和资源释放

### 第 5 周：自定义 View与系统能力

- 三个必做自定义控件
- 事件分发和嵌套滑动
- HandlerThread
- 四大组件真实练习
- Messenger/AIDL 小型 IPC 实验

### 第 6 周：改造、性能与求职输出

- 遗留代码排查和渐进改造
- LeakCanary、Profiler、RecyclerView 卡顿分析
- Gradle、混淆和 Release 构建
- JUnit 基础测试
- README、简历项目描述、模拟面试和查漏补缺

## 8. 每个功能的固定闭环

1. Codex 给出业务需求、状态、异常情况和验收标准。
2. 用户先给出方案或尝试编码。
3. Codex 讲解当前需要的原理，并进行代码评审。
4. 注入断网、慢网、空数据、重复点击、旋转、进程重建、乱序等问题。
5. 用户修复问题并完成复盘。
6. 将本次功能转换为简历描述和面试回答。

评审重点：正确性、生命周期、线程安全、内存泄漏、架构边界、可读性、性能、测试和 Android 版本适配。

## 9. 代码规范

业务命名必须体现社交领域，例如：

- `User`
- `Post`
- `Comment`
- `Like`
- `FollowRelation`
- `Conversation`
- `Message`
- `Notification`
- `FeedFragment`
- `PostDetailViewModel`
- `CommentRepository`
- `ConversationAdapter`

基本规则：

- Activity/Fragment 只负责 UI 展示、用户交互和导航。
- ViewModel 不持有 Activity、Fragment、View 或长期 Context。
- `MutableLiveData` 不直接暴露给 UI。
- Fragment 观察 LiveData 时使用 `viewLifecycleOwner`。
- Repository 负责协调远端和本地数据源。
- 网络 DTO、数据库 Entity、领域/UI Model 按真实需要分离，禁止为了形式机械分层。
- 不滥用 BaseActivity、BaseFragment、全局单例和万能工具类。
- 不把复杂业务逻辑放进 Adapter 或 BindingAdapter。
- 不引入与当前学习目标无关的框架。
- 新工程使用当前稳定 Android Studio、AGP、Gradle Wrapper、JDK 和 Kotlin DSL；传统 View 不等于旧构建工具。
- 主工程使用现代构建环境，遗留技术放在独立业务模块中，不从老开源项目复制过时 Gradle 配置。

## 10. 开源项目仅作参考

- `https://github.com/WangJie0822/SampleProject`：参考 Kotlin + MVVM + View/DataBinding 的页面和分层思路。
- `https://github.com/283006603/jetpack-WanAndroid`：参考 ViewModel、ViewBinding、Room 和生命周期组合。
- `https://github.com/yechaoa/wanandroid_java`：参考 Java + MVP + RxJava 存量项目形态。
- `https://github.com/square/retrofit`：Retrofit 行为和配置以官方项目为准。

不得直接照抄开源工程中的巨型 Base 类、反射封装、过时依赖或旧 Gradle 配置。

## 11. 当前进度与下一步

当前状态：

- 六周核心路线已完成并验收：传统 XML/View 主线、Java 遗留搜索模块、三个自定义控件、事件分发、四大组件、HandlerThread、Messenger IPC、性能分析、测试与 Release 构建。
- 主线信息流已从手写分页迁移到 Paging 3：`PagingDataAdapter + Room PagingSource + RemoteMediator + Retrofit`；Room 保存远端分页 Key，网络刷新失败时保留本地缓存并给予 UI 提示。
- 第 4 周遗留模块已完成：Java + DataBinding + MVP + RxJava 2 + RxAndroid + Dagger 2，覆盖搜索防抖、调度、取消订阅、异常恢复与渐进式 Kotlin/MVVM 改造训练。
- 第 5 周系统能力已完成：头像进度 View、FlowTagLayout、NineGridLayout、滑动冲突、前台上传 Service、动态广播、ContentProvider/FileProvider 与 Messenger 跨进程未读数实验。
- 第 6 周已完成：LeakCanary 泄漏验证、Profiler/系统 Trace 性能分析、RecyclerView 绑定与九宫格优化、Room 类型转换单元测试、Room `2 → 3` 迁移 Instrumented Test、R8/资源压缩、签名 Release APK 运行验收。
- 已完成项目 README 与简历项目描述。构建环境：AGP `8.13.1`、Gradle `8.13`、Kotlin `2.2.0`、KSP `2.2.0-2.0.2`。
- 遗留技术始终限定在独立发现/搜索业务包；主线保持 Kotlin + XML + ViewBinding + MVVM，不迁回 RxJava/DataBinding。

下一步：

- 提交 README 和本进度更新。
- 进入模拟面试与项目复盘：围绕 Paging 3、Room 迁移、RxJava 搜索、View 生命周期、Handler/IPC、性能与 R8 进行追问训练。
- 根据真实投递和面试反馈做定向补强；新增功能必须服务于明确的岗位能力缺口，不再为了堆技术栈扩张。
新对话开始时应先完整阅读本文件，然后从“当前进度与下一步”继续，不重复规划已经确定的路线。
