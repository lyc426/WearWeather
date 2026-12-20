# 腕象（WearWeather）1.0 首个版本

一块手表上的逐时天气 App。打开即看当前城市的**未来 16 天逐时天气**，每行只有「时间 + 温度 + 天气」，干净、规整、一目了然。

这是腕象的第一个版本，从零构建，只做一件事：在手表上把逐时天气看得清清楚楚。

## 它做什么

- **16 天逐时天气**：从当前小时起，每小时一行（数据源上限 16 天 / 384 小时），显示温度（摄氏度整数，如 26°C / -4°C）与天气（晴 / 多云 / 阴 / 小雨 / 雷雨 / 小雪 ……）。
- **规范排版**：时间靠左、温度居中、天气靠右，逐行对齐；Wear OS 圆屏渐晕与安全区适配，边缘文字自然淡出。
- **气象预警公告栏**：当前城市有预警时（如暴雪蓝色预警、大雾黄色预警），在天气列表最顶部以红色半透明渐晕公告栏显示预警内容，带玻璃反光质感；无预警时该栏完全隐藏。预警与天气并发加载，预警获取失败不影响天气显示。
- **选择国内任意城市**：
  - 内置全国 337 个地级市、4 个直辖市、5 个民族自治区及港澳台地区城市，覆盖全部省级行政区，滚动即选，无需联网；
  - 支持模糊搜索——输入即过滤，城市名或省份包含关键字即命中。例如输入「南」会列出南京、南通、南昌、济南、南阳、南宁、南充等；输入省份名（如「河南」）列出该省全部城市。搜索完全在本地进行，离线可用、结果准确无歧义。
- **时段详情**：点击任意时段行进入详情页，显示空气质量指数、PM2.5、紫外线指数、湿度、露点、风、气压、能见度，以及逐日日出日落时间。
- **记住城市**：选中后自动保存，下次打开直接显示；同时会缓存最近一次成功获取的预报，冷启动无网络时也能先看到已缓存的数据。
- **全局返回**：任意页面从边缘右滑返回；首页右滑退出到应用列表；物理返回键 / 表冠侧键同样可用。
- **点击重试**：无网络或加载失败时，点错误卡片即可重新加载。

## 数据来自哪里

免费天气服务 [Open-Meteo](https://open-meteo.com/)（无需 API Key、非商业用途免费）：
- 预报：`api.open-meteo.com/v1/forecast`，`forecast_days=16` 逐时温度与 WMO 天气码（数据源上限为 16 天 / 384 小时）；
- 气象预警：中央气象台 `www.nmc.cn/rest/findAlarm`，按城市名匹配当前有效预警（免费公开数据）；
- 时段详情：`api.open-meteo.com/v1/forecast` 附加逐时湿度/露点/风/气压/能见度/紫外线 + `daily=sunrise,sunset` 日出日落；空气质量 `air-quality-api.open-meteo.com/v1/air-quality` 提供 AQI/PM2.5（该接口上限 7 天，超出显示"—"）；

天气码按 WMO 标准转换为中文（晴 / 多云 / 阴 / 雾 / 毛毛雨 / 小雨 / 中雨 / 大雨 / 阵雨 / 雷雨 / 小雪 / 中雪 / 大雪 / 雷暴 等）。温度四舍五入取整并以摄氏度符号显示（如 26°C / -4°C，-4°C 即零下 4 度）。

> 需要网络（Wi-Fi 或手表 eSIM）获取实时数据。应用不内置服务器、不收集个人信息。

| 项目 | 说明 |
|---|---|
| 应用名 | 腕象 |
| 包名 | `com.wearweather` |
| 版本 | 1.0（首个版本，versionCode 1） |
| 运行要求 | Wear OS 3+（Android 11 / API 30+） |
| 技术栈 | Kotlin + Jetpack Compose for Wear OS（Material 2）+ OkHttp，org.json |
| 体积 | release 经 R8 压缩，约 2.2 MB，仅 arm64-v8a / armeabi-v7a |

## 安装

```bash
adb install -r 腕象-v1.0.apk
```

或在手表开启无线 ADB 后从电脑推送安装。

## 自己编译（可选）

标准 Gradle Android 项目（AGP 8.13.2、Kotlin 2.1.20、compileSdk 36、minSdk 30）：

```bash
cd WearWeather
ANDROID_HOME=/你的/Android/Sdk /path/to/gradle-8.13/bin/gradle assembleRelease
# app/build/outputs/apk/release/app-release.apk
```

需要 JDK 17+、Android SDK Platform 36 与 Build-Tools 36.0.0、Gradle 8.13+。工程未附带 gradle wrapper，使用本机 Gradle 即可。

## 源码结构

```
WearWeather/app/src/main/
├── AndroidManifest.xml
├── java/com/wearweather/
│   ├── WeatherApp.kt            # Application、全局状态、页面栈、加载/缓存
│   ├── MainActivity.kt          # 入口、Compose 根布局、全局返回手势
│   ├── data/
│   │   ├── Models.kt            # City / HourWeather / HourDetail / DaySun / Forecast / Alert 模型
│   │   ├── Cities.kt            # 内置全国地级市 + 本地模糊搜索
│   │   ├── WeatherCode.kt       # WMO 天气码 -> 中文
│   │   ├── WeatherApi.kt        # Open-Meteo 逐时预报 + 中央气象台预警
│   │   └── Prefs.kt             # 选中城市与预报缓存
│   └── ui/
│       ├── Theme.kt             # Wear Material 2 主题
│       ├── WeatherScreen.kt     # 16 天逐时列表
│       ├── CityPickerScreen.kt  # 城市选择（热门 + 搜索）
│       └── DetailScreen.kt      # 时段详情（AQI/PM2.5/湿度/日出日落等）
└── res/                         # 主题、颜色、字符串、自适应图标
```

## 说明

- 腕象 1.0 是首个版本，从零构建，无历史版本。
- 当前为 debug 签名，适合个人安装使用。
- 天气数据来自第三方免费服务，准确性与可用性取决于 Open-Meteo 及网络状况。
