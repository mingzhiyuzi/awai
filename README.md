# Awai（淡）

一款使用传统 XML / View 体系实现的原生 Android 社交应用，用于系统补齐国内 Android 应用层岗位常见技术栈。

## 技术栈

- Kotlin + XML + ViewBinding
- Activity + Fragment
- MVVM + ViewModel + LiveData
- RecyclerView：多类型动态、DiffUtil、局部刷新
- Paging 3：Room PagingSource + RemoteMediator
- Retrofit + OkHttp + Gson
- Room：缓存、数据库迁移、离线回退
- Glide：图片加载
- Material Components
- JUnit 与 Room Migration Instrumented Test
- Release：R8 混淆、资源压缩、签名 APK

遗留模块单独使用：

- Java + DataBinding
- MVP
- RxJava 2 + RxAndroid
- Dagger 2

## 核心功能

- 登录与本地会话状态
- 多类型社交动态流：文字、单图、九宫格
- Paging 3 分页加载、下拉刷新、加载失败重试
- Room 缓存与断网回退提示
- 动态详情、评论、回复、点赞一致性
- Java + MVP + RxJava 2 的发现页搜索模块
- 个人主页折叠头部、TabLayout + ViewPager2
- 消息未读数模拟、前台服务上传、BroadcastReceiver、ContentProvider、Messenger IPC 实验
- 自定义头像进度控件、自动换行标签 ViewGroup、九宫格布局

## 信息流数据流

```text
RecyclerView
  ↓
PagingDataAdapter
  ↓
Room PagingSource
  ↑
RemoteMediator
  ↓
Retrofit / OkHttp 网络接口

```

## 构建与测试

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
./gradlew assembleRelease
```

Release 已开启 R8 混淆与资源压缩，并已生成签名 APK 完成运行验收。