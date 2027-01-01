# 时间天气 4×1

小米 13 Ultra（澎湃 OS 4.0 / Android 17）上的 4×1 桌面小部件：左侧时钟 + 日期，右侧天气图标 + 温度 + 天气描述。点时钟进时钟/闹钟，点日期进日历，点天气进小米天气。

## 当前版本：v1.8

- **时钟区**：时间 52sp，日期 15sp 居中在时间正下方（marginTop -11dp，与时间留有间距）
- **天气区**（固定 120dp，右对齐，左右外缘留白与左侧时钟对称）：
  - 上排：天气 emoji 图标（30sp，完整显示不裁切）+ 右侧 44sp 大温度数字 + 独立 26sp 小度数圈
  - 温度按两位数预留空间：数字右对齐、外缘固定，两位数（如 18°、88°）时图标自动向左让位，不裁切不挤压时钟
  - 下排：天气描述 15sp（与日期同字号、同一行、底边齐平），支持 1~4 个汉字全部显示
  - 温度大数字顶部与左侧时钟顶部平齐；温度与描述间距收紧到约 45px（之前 69px）
- **点击跳转**：
  - 时间 → `com.android.deskclock/.DeskClockTabActivity`
  - 日期 → `com.android.calendar/.homepage.AllInOneActivity`
  - 天气 → `com.miui.weather2/.ActivityWeatherMain`
- **天气数据**：Open-Meteo 免费接口（免 key），粗定位失败时回退长沙；JobScheduler 约 30 分钟刷新一次

## 构建

纯 Android SDK 命令行构建（不依赖 Gradle）：

```powershell
$env:JAVA_HOME='C:\Android\jdk-17.0.2'
$env:Path="C:\Android\jdk-17.0.2\bin;"+$env:Path
.\build.ps1
```

要求本机有 `C:\Android\sdk`（build-tools 37.0.0、platforms android-37.2）。脚本会生成 `build\` 和 `TimeWeather-<版本>.apk`，并自动用项目目录的 `keystore.jks` 签名。

## 目录

- `app/AndroidManifest.xml`、`app/res/`：清单、布局、资源
- `app/src/com/quanye/timeweather/`：小部件 Provider、渲染、天气请求、诊断页等
- `build.ps1`：一键构建脚本（aapt2 → javac → d8 → zipalign → apksigner）

## 备注

- 小米 HIP 小部件布局不支持 `<View>`，占位需用空 `TextView`（`0dp` 宽 + `weight=1`）。
- 天气图标/温度文字用固定高度盒子配合 `gravity=center`，避免小米字体的大行高把天气区域撑开导致描述被裁切。
- 温度数字和度数圈是两个独立 TextView：数字 44sp 只显示数字，度数圈单独 26sp，避免大号数字把度数圈一起放大。
