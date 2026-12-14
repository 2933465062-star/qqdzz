# 球球大作战（Ball Arena）· 原生 Android

本地单机吞噬竞技小游戏，Kotlin + Jetpack Compose 原生实现；联机层按约定协议预留，当前为单机本地 AI。

## 快速开始

### 方式一：直接安装 APK

将 `app-debug.apk` 传到 Android 手机（系统开启「允许安装未知来源应用」）后点击安装即可运行。

### 方式二：源码编译

环境要求：JDK 17、Android SDK（compileSdk 34 / minSdk 24）。

```bash
./gradlew assembleDebug
```

产物路径：`app/build/outputs/apk/debug/app-debug.apk`

## 技术栈

- 语言：Kotlin 1.9.24
- UI：Jetpack Compose（BOM 2024.06.00）
- 架构：MVVM —— ViewModel + StateFlow/Flow，页面与引擎解耦
- 导航：Navigation Compose（命名页 → 游戏页 → 结算排行页）
- 存储：Room（KSP 编译），昵称与历史排行本地持久化
- 异步：Kotlin Coroutines + Flow
- 联机预留：OkHttp WebSocket，按 `{ "cmd": ..., "data": ... }` JSON 协议封装，单机默认不建连

## 目录结构

```
app/src/main/java/com/example/ballarena/
├─ MainActivity.kt                 入口，挂载导航图
├─ ui/
│  ├─ navigation/                  Routes + AppNavGraph（多页面跳转）
│  ├─ name/                        命名页 + NameViewModel
│  ├─ game/                        游戏页 + GameViewModel + UiState
│  └─ rank/                        结算排行页 + RankViewModel
├─ data/                           Room 实体、DAO、AppDatabase、Repository
├─ engine/                         纯 Kotlin 游戏引擎（实体/AI/碰撞/相机/排行）
└─ net/                            SocketClient 联机预留层
```

## 玩法

- 拖动控制移动，吞噬食物、刺球与比自己小的球体变大；
- 分身、吐孢子；AI 球具备觅食、追猎、逃跑决策；
- 相机跟随玩家并随质量缩放；结束后本局质量写入本地历史排行。

## 说明

- 当前为单机本地 AI，不依赖后端；`net/SocketClient` 仅作联机接口预留。
- 引擎层不依赖 Android/Compose，可单独单元测试。
