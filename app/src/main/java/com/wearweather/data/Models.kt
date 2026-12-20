package com.wearweather.data

/** 一座城市：名称 + 经纬度 + 行政区描述 */
data class City(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val admin: String = "", // 省/直辖市，用于搜索结果区分同名城市
) {
    val displayName: String get() = if (admin.isBlank()) name else "$name · $admin"
}

/** 单个时段的空气质量与气象详情 */
data class HourDetail(
    val aqi: Int? = null,        // 美国 AQI 空气质量指数
    val pm25: Float? = null,     // PM2.5 μg/m³
    val uvIndex: Float? = null,  // 紫外线指数
    val humidity: Int? = null,   // 相对湿度 %
    val dewPoint: Float? = null, // 露点 °C
    val windSpeed: Float? = null,// 风速 km/h
    val pressure: Float? = null, // 海平面气压 hPa
    val visibility: Float? = null,// 能见度 m
)

/** 一个时段的天气：时间(本地) + 温度(摄氏度，整数) + 天气中文 + 详情 */
data class HourWeather(
    val time: String,      // "2026-12-20T14:00"
    val hourLabel: String, // "14:00" 或 "明天 14:00"
    val temp: Int,         // 温度，四舍五入取整
    val weather: String,   // "晴" / "多云" / "小雨" ...
    val detail: HourDetail? = null,
)

/** 某天的日出日落（本地时间 HH:mm） */
data class DaySun(
    val date: String,    // "2026-12-20"
    val sunrise: String, // "07:31"
    val sunset: String,  // "16:52"
)

/** 一次预报结果 */
data class Forecast(
    val city: City,
    val hours: List<HourWeather>,
    val suns: List<DaySun> = emptyList(),
    val fetchedAt: Long = System.currentTimeMillis(),
)

/** 气象预警（来自中央气象台） */
data class Alert(
    val title: String,      // 完整标题，如"辽宁省沈阳市新民市气象台发布大雾黄色预警信号"
    val signal: String,     // 预警类型，如"大雾黄色预警信号"
    val issueTime: String,  // 发布时间
) {
    /** 公告栏展示文本：去掉"XX气象台发布"前缀，保留地区+预警类型 */
    val display: String get() = title
        .replace(Regex("气象台发布"), " · ")
        .removeSuffix("信号")
}
