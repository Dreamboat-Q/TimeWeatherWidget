# 时间天气 4×1

小米 13 Ultra（澎湃 OS 4.0 / Android 17）上的 4×1 桌面小部件：左侧时钟 + 日期，右侧大温度 + 底部“图标 + 天气文字”。点时钟进时钟/闹钟，点日期进日历，点天气进小米天气。

## 当前版本：v2.0

- **时钟区**：时间 52sp，日期 15sp 居中在时间正下方（marginTop -11dp，与时间留有间距）
- **天气区**（固定 120dp，右对齐，左右外缘留白与左侧时钟对称）：
  - 上排：只放温度数字，44sp 大数字 + 独立 26sp 小度数圈，不再把天气图标放上排；两位数字间距收紧、度数圈更贴近数字（整体右对齐锚点不变）
  - 下排：天气图标（30sp，36dp 高盒，完整显示）+ 天气描述（15sp，与日期同行，1~2 个汉字）组合成一组放在底部右侧，图标在文字左边
  - 两位数的第一位数字自带一层黑色描边/暗影：因为图标上移后太阳光线会与第一位数字底部轻微重叠，这层暗边只在压到亮色图标的地方显出来，其他数字不描边，也不缩小字号
  - 温度大数字顶部与左侧时钟顶部平齐；描述底部与日期底部齐平
  - 一位数时不再有单独飘在左边的天气图标，整个天气区只有大数字 + 下方图标和文字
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
- 温度拆成“十位（含描边层）+ 个位 + 独立度数圈”三个 TextView：两位数的第一位单独叠一层黑字+暗影当局部描边，一位数时隐藏十位，个位与度数圈位置不变。
- 底部“图标 + 天气描述”是横排右对齐组合；WeatherCode.desc 统一映射为 1~2 个汉字，避免字数长短变化导致排版跳动。
