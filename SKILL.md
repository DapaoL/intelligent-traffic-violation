---
name: create-mvvm-app
description: 生成 Android Kotlin MVVM 项目骨架，包含 BaseActivity/BaseFragment/BaseViewModel、Application、启动页、MainActivity、多 Fragment 导航、Retrofit/OkHttp/协程网络层、DataBinding/ViewBinding、通用工具类与示例页面跳转。用于用户提出“创建 MVVM 项目”“生成安卓基础架构”“搭一个 Kotlin + MVVM 脚手架”“生成 Base 层和网络层模板”等需求时。
---

# Create MVVM App

## Workflow

1.
2. 在生成任何代码前，确认项目使用 Kotlin、MVVM、`dataBinding`、`viewBinding`
   、Retrofit2、OkHttp3、Coroutines。
3. 按下面的顺序输出或落地代码，保持包结构、类名、资源名一致。
4. 所有新建的 `Activity`、`Fragment`、`ViewModel` 优先继承对应 Base 类。
5. 对协程、泛型封装、网络结果包装等不明显的逻辑，补充简洁中文注释。

## Mandatory Confirmation

拿到包名后：

- 在所有 Kotlin 文件的 `package` 声明中统一使用该包名
- 按该包名组织目录结构
- 如用户未指定模块名、接口域名、主题色等，使用合理占位实现并明确标注可替换位置

## Required Output

### 1. Base Classes

优先生成以下基础类：

- `BaseActivity`：封装 `ViewDataBinding` 与 `ViewModel` 初始化
- `BaseFragment`：封装视图创建、参数获取、通用 UI 生命周期逻辑
- `BaseViewModel`：提供 `Loading`、`Error` 等通用状态管理

要求：

- Base 类设计要支持后续页面复用
- 避免把具体业务逻辑写进 Base 层
- 如项目使用 `LiveData` 或 `StateFlow`，保持整套写法统一

### 2. App Level

生成以下应用层组件：

- `MyApplication`：初始化全局上下文、日志、网络等基础能力
- `SplashActivity`：作为启动页，完成初始化后跳转 `MainActivity`

要求：

- 启动流程清晰
- 初始化逻辑可扩展
- 不把大量业务逻辑直接堆在 `Application`

### 3. Networking

生成统一网络模块：

- `RetrofitClient`
- `ApiService`
- `BaseResponse`
- `NetworkResult`

要求：

- 使用 Retrofit2 + OkHttp3 + Coroutines
- 使用单例方式管理 Retrofit 实例
- 统一封装成功、失败、异常状态
- 为后续 Repository 层保留扩展点

### 4. Navigation And Main Flow

生成以下主流程页面与导航示例：

- `MainActivity` 作为宿主容器
- 使用 `BottomNavigationView + ViewPager2` 或 `FragmentContainerView` 实现 Tab 切换
- 提供 `HomeFragment` 跳转到 `DetailFragment` 的示例
- 通过 `Bundle` 或接近 `SafeArgs` 的风格演示带参跳转

要求：

- 导航示例必须是可复用模式，不只写一次性代码
- 参数读取与空值处理清晰
- Fragment 命名、布局命名、资源命名一一对应

### 5. Utilities

生成通用工具类：

- `LogUtils`
- `ToastUtils`

要求：

- `LogUtils` 支持开关控制
- `ToastUtils` 保证主线程安全

## Quality Rules

生成代码时必须满足：

- 所有 `Activity` / `Fragment` 继承对应 Base 类
- 需要 DataBinding 的布局文件必须包含 `<layout>` 根标签
- 文件命名与类名严格对应，例如 `MainActivity` 对应 `activity_main.xml`
- 目录结构清晰，便于继续扩展 Repository、Model、UI、Utils 等层级
- 复杂逻辑写必要的中文注释，不写无意义注释

## Output Style

当用户要求“直接生成项目骨架”时：

- 先要包名
- 再按模块分组输出文件清单
- 然后依次生成核心代码
- 明确哪些内容是占位实现，方便用户后续替换

当用户只要求“先给架构方案”时：

- 先给目录结构
- 再给关键类职责
- 最后再询问是否继续生成完整代码
