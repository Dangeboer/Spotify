# 🎵 安卓音乐播放应用

一款基于 **Kotlin** 开发的音乐收藏播放器，采用 **Android Jetpack** 全家桶与 **Hilt** 构建 MVVM 架构，结合 ExoPlayer 实现流畅的音乐播放体验，并支持收藏与离线缓存。

## ✨ 功能特性

- **模块化架构**：基于 MVVM + Hilt 构建，提升可维护性与可测试性  
- **导航交互**：采用 Jetpack Navigation 构建底部导航，支持页面间平滑路由  
- **现代化 UI**：使用 Jetpack Compose 构建推荐与收藏界面，优化渲染性能与交互体验  
- **网络访问**：通过 Retrofit + OkHttp + 协程，实现高效的异步网络请求  
- **数据缓存**：Room 数据库存储用户收藏，实现收藏持久化与离线可用  
- **音乐播放**：集成 ExoPlayer，支持全局播放、播放控制与生命周期联动  
- **模拟后端**：使用 JSON Server 模拟 RESTful API，便于开发与调试  

## 🛠 技术栈

- **语言**：Kotlin  
- **框架与架构**：Android Jetpack (ViewModel, LiveData, Navigation, Room, Compose), Hilt, MVVM  
- **网络**：Retrofit, OkHttp, Kotlin Coroutines  
- **播放器**：Google ExoPlayer  
- **数据存储**：Room Database (本地缓存)  
- **模拟 API**：JSON Server  

## 📐 系统架构

```mermaid
graph TD
    UI[Jetpack Compose 界面] --> ViewModel[ViewModel]
    ViewModel --> Repository[Repository]
    Repository -->|网络请求| API[Retrofit + OkHttp + JSON Server]
    Repository -->|本地缓存| Room[(Room Database)]
    UI --> ExoPlayer[(ExoPlayer - 全局音乐播放)]
