# TimeWeatherWidget（时间天气 4×1）

给小米澎湃 OS（HyperOS）桌面做的 **4×1 一行小部件**：同一行里显示 **时间 + 日期 + 天气**，三块分别可以点：

- 点时间 → 时钟（闹钟页）
- 点日期 → 日历
- 点天气 → 小米天气

标准 Android AppWidget（不是 MAML 主题），纯 Android SDK 手写，无第三方依赖，支持 minSdk 30 / targetSdk 34。

## 当前布局（v1.5）

- 左侧：时间 52sp（从 58sp 略缩，给日期留出约 7dp 的清晰间距），日期 15sp 在时间正下方水平居中，下方贴着内容区底部。
- 右侧：固定 104dp 宽的天气块，不会被温度位数或文字长短推着跑：上排左边是温度（30sp，左对齐）、右边是天气图标（22sp，不算大）；下面是天气描述，固定 2 个汉字（如「多云」「暴雨」「小雨」「晴天」「少云」），水平居中。
- 天气区所有 WMO 天气码都映射成 2 个字，不会再出现 1 个字或 4 个字来回换的情况。
- 界面只用 RemoteViews 允许的控件（`LinearLayout`/`TextView`/`TextClock`）；注意不能用 `<View>` 做占位，HIP（HyperOS 桌面）会报 `InflateException: Unsupported view type`，占位改用空 `TextView` + `layout_weight`。

## 仓库结构

```
build.ps1                          不依赖 Gradle 的一键构建脚本（aapt2 → javac → d8 → zipalign → apksigner）
app/AndroidManifest.xml
app/res/layout/widget_time_weather.xml   小部件布局（时间/日期/天气三块）
app/res/xml/time_weather_widget_info.xml AppWidget 尺寸与刷新周期（4×1）
app/res/drawable/ic_launcher_foreground.xml
app/res/mipmap-anydpi-v26/ic_launcher.xml
app/res/values/{strings,colors}.xml
app/src/com/quanye/timeweather/
  MainActivity.java            说明页：状态、手动刷新、诊断信息
  WeatherWidgetProvider.java   AppWidgetProvider：注册定时任务 + 渲染
  WidgetRenderer.java          生成 RemoteViews、绑定三块点击目标
  WeatherJobService.java       JobScheduler 每 30 分钟刷新
  WeatherRepository.java       刷新节流/并发收口
  WeatherFetcher.java          粗定位 + Open-Meteo 当前天气
  WeatherStore.java            天气与位置缓存（SharedPreferences）
  WeatherCode.java             WMO 天气码 → 固定两字中文描述 / emoji
  BootReceiver.java            开机与升级后重新注册任务并刷新
```

## 构建

环境：Windows + JDK 17 + Android SDK（build-tools 37.0.0、platform android-37.2）。如 SDK 路径不同，改 `build.ps1` 顶部 `$sdk`。

```powershell
$env:JAVA_HOME = 'C:\Android\jdk-17.0.2'
$env:Path = "$env:JAVA_HOME\bin;" + $env:Path
.\build.ps1
```

首次构建会自动生成 `keystore.jks`（别名/密码均为 `timeweather`，仅自用签名，不在仓库里）。产物 `TimeWeather-<versionName>.apk`。

## 安装与添加到桌面

1. `adb install -r TimeWeather-1.5.apk`；小米可能弹「继续安装」确认。
2. 可选：`adb shell pm grant com.quanye.timeweather android.permission.ACCESS_COARSE_LOCATION` 授权粗定位，不授权则按长沙取天气。
3. 桌面长按空白 → 左下角「添加小部件」→ 全部应用 → 拉到底「安卓小部件」→「时间天气 4×1」。
4. 首次点小部件会弹「启动应用」确认框，选「始终允许」后三块点击即直达对应 App。

## 权限

| 权限 | 用途 |
| --- | --- |
| INTERNET | 请求 Open-Meteo 天气 |
| ACCESS_NETWORK_STATE | JobScheduler 仅在联网时触发刷新 |
| ACCESS_COARSE_LOCATION | 取所在城市天气（可选） |
| RECEIVE_BOOT_COMPLETED | 重启后恢复定时刷新 |

## 说明与限制

- 天气来自 Open-Meteo（免 Key、免登录），与小米天气的数据源不同，数值/文案可能差 1° 左右。
- 点击目标写死了澎湃 OS 的小米组件名：`com.android.deskclock/.DeskClockTabActivity`、`com.android.calendar/.homepage.AllInOneActivity`、`com.miui.weather2/.ActivityWeatherMain`；找不到时用系统 Intent 兜底（天气无兜底）。仅适配小米桌面，其它品牌需按实际组件修改。
- 定时刷新：`updatePeriodMillis=1800000` + JobScheduler 3001；系统省电策略可能延后触发，可在 App 说明页点「立即刷新天气」。
- 系统会强制给桌面小部件内容区加内边距（实测 MIUI host 左右缩 52px、底部缩 58px），这部分改不了；本工程已把我们能控的 padding 全部归零。
