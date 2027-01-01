package com.quanye.timeweather;

/** WMO weather code -> 中文描述（1~4 个字）/ emoji 图标 */
final class WeatherCode {
    private WeatherCode() {
    }

    /** 返回 1~4 个汉字，最长 4 个字保证小部件里能完整显示。 */
    static String desc(int code) {
        switch (code) {
            case 0:
                return "晴";
            case 1:
                return "晴间多云";
            case 2:
                return "多云";
            case 3:
                return "阴";
            case 45:
            case 48:
                return "雾";
            case 51:
                return "小毛毛雨";
            case 53:
                return "毛毛雨";
            case 55:
                return "大毛毛雨";
            case 56:
            case 57:
                return "冻毛毛雨";
            case 61:
                return "小雨";
            case 63:
                return "中雨";
            case 65:
                return "大雨";
            case 66:
            case 67:
                return "冻雨";
            case 71:
                return "小雪";
            case 73:
                return "中雪";
            case 75:
                return "大雪";
            case 77:
                return "雪粒";
            case 80:
                return "阵雨";
            case 81:
                return "强阵雨";
            case 82:
                return "暴雨";
            case 85:
                return "阵雪";
            case 86:
                return "强阵雪";
            case 95:
                return "雷阵雨";
            case 96:
                return "雷雨冰雹";
            case 99:
                return "强雷冰雹";
            default:
                return "天气";
        }
    }

    static String emoji(int code) {
        if (code == 0) {
            return "☀️";
        }
        if (code == 1) {
            return "🌤️";
        }
        if (code == 2) {
            return "⛅";
        }
        if (code == 3) {
            return "☁️";
        }
        if (code == 45 || code == 48) {
            return "🌫️";
        }
        if (code == 51 || code == 53 || code == 55 || code == 56 || code == 57) {
            return "🌦️";
        }
        if (code == 61 || code == 63 || code == 65 || code == 66 || code == 67) {
            return "🌧️";
        }
        if (code == 71 || code == 73 || code == 75 || code == 77 || code == 85 || code == 86) {
            return "❄️";
        }
        if (code == 80 || code == 81 || code == 82) {
            return "🌧️";
        }
        if (code == 95 || code == 96 || code == 99) {
            return "⛈️";
        }
        return "🌡️";
    }
}
