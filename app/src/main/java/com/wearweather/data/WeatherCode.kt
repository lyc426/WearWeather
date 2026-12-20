package com.wearweather.data

/**
 * WMO 天气代码 -> 中文天气。
 * https://open-meteo.com/en/docs#weathercode
 */
object WeatherCode {
    fun toChinese(code: Int): String = when (code) {
        0 -> "晴"
        1 -> "多云"
        2 -> "多云"
        3 -> "阴"
        45, 48 -> "雾"
        51, 53, 55 -> "毛毛雨"
        56, 57 -> "冻雨"
        61, 63, 65 -> "小雨"
        // 63=中雨 65=大雨，下面细分
        66, 67 -> "冻雨"
        71, 73, 75 -> "小雪"
        77 -> "米雪"
        80, 81, 82 -> "阵雨"
        85, 86 -> "阵雪"
        95 -> "雷雨"
        96, 99 -> "雷暴"
        else -> "未知"
    }.let {
        // 对 61/63/65 与 71/73/75 做强度细分，输出更准确
        when (code) {
            63 -> "中雨"
            65 -> "大雨"
            73 -> "中雪"
            75 -> "大雪"
            81 -> "中阵雨"
            82 -> "强阵雨"
            else -> it
        }
    }
}
