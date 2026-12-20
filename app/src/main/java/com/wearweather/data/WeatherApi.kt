package com.wearweather.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

/**
 * Open-Meteo 免费天气接口（无需 API Key，非商业用途免费）。
 * - 预报：数据源上限 16 天逐时温度 + WMO 天气代码
 * - 城市选择：内置全国地级市，本地模糊搜索（见 Cities）
 */
class WeatherApi {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    /**
     * 取某城市从当前小时起、数据源上限 16 天（384 小时）的逐时天气 + 逐时详情 + 日出日落。
     * 同时请求空气质量接口（AQI/PM2.5），按时间轴对齐合并；空气质量失败不影响主天气。
     */
    suspend fun forecast(city: City): Forecast = withContext(Dispatchers.IO) {
        val url = "https://api.open-meteo.com/v1/forecast" +
            "?latitude=${city.latitude}&longitude=${city.longitude}" +
            "&hourly=temperature_2m,weather_code,relative_humidity_2m,dew_point_2m," +
            "wind_speed_10m,pressure_msl,visibility,uv_index" +
            "&daily=sunrise,sunset" +
            "&timezone=Asia%2FShanghai&forecast_days=16"

        // 空气质量（AQI / PM2.5），按时间对齐；失败则视为空
        val airByTime = HashMap<String, Pair<Int?, Float?>>()
        try {
            // 空气质量接口上限 7 天（超出会报错），前 7 天有 AQI/PM2.5，之后显示为空
            val airUrl = "https://air-quality-api.open-meteo.com/v1/air-quality" +
                "?latitude=${city.latitude}&longitude=${city.longitude}" +
                "&hourly=us_aqi,pm2_5&timezone=Asia%2FShanghai&forecast_days=7"
            val air = JSONObject(get(airUrl)).getJSONObject("hourly")
            val at = air.getJSONArray("time")
            val aqi = air.getJSONArray("us_aqi")
            val pm = air.getJSONArray("pm2_5")
            for (i in 0 until at.length()) {
                val a = if (aqi.isNull(i)) null else aqi.getInt(i)
                val p = if (pm.isNull(i)) null else pm.getDouble(i).toFloat()
                airByTime[at.getString(i)] = a to p
            }
        } catch (_: Exception) {
            // 空气质量不可用：详情里 AQI/PM2.5 显示为空
        }

        val json = JSONObject(get(url))
        val hourly = json.getJSONObject("hourly")
        val times = hourly.getJSONArray("time")
        val temps = hourly.getJSONArray("temperature_2m")
        val codes = hourly.getJSONArray("weather_code")
        val humidity = hourly.getJSONArray("relative_humidity_2m")
        val dew = hourly.getJSONArray("dew_point_2m")
        val wind = hourly.getJSONArray("wind_speed_10m")
        val pressure = hourly.getJSONArray("pressure_msl")
        val visibility = hourly.getJSONArray("visibility")
        val uv = hourly.getJSONArray("uv_index")
        val n = minOf(times.length(), temps.length(), codes.length())

        // 数据源从当天 00:00 起给 16 天，跳过已过去的小时，只保留从当前小时起的未来时段
        val zone = java.time.ZoneId.of("Asia/Shanghai")
        val nowHour = java.time.LocalDateTime.now(zone).withMinute(0).withSecond(0).withNano(0)
        val out = ArrayList<HourWeather>(n)
        for (i in 0 until n) {
            val iso = times.getString(i) // 2026-12-20T14:00
            // 末尾可能出现 null（超出可用预报范围），跳过
            if (temps.isNull(i) || codes.isNull(i)) continue
            val t = java.time.LocalDateTime.parse(iso)
            if (t.isBefore(nowHour)) continue
            val air = airByTime[iso]
            val detail = HourDetail(
                aqi = air?.first,
                pm25 = air?.second,
                uvIndex = if (uv.isNull(i)) null else uv.getDouble(i).toFloat(),
                humidity = if (humidity.isNull(i)) null else humidity.getInt(i),
                dewPoint = if (dew.isNull(i)) null else dew.getDouble(i).toFloat(),
                windSpeed = if (wind.isNull(i)) null else wind.getDouble(i).toFloat(),
                pressure = if (pressure.isNull(i)) null else pressure.getDouble(i).toFloat(),
                visibility = if (visibility.isNull(i)) null else visibility.getDouble(i).toFloat(),
            )
            val temp = temps.getDouble(i).roundToInt()
            val code = codes.getInt(i)
            out.add(HourWeather(iso, hourLabel(iso, out.size), temp, WeatherCode.toChinese(code), detail))
        }

        // 日出日落
        val suns = ArrayList<DaySun>()
        try {
            val daily = json.getJSONObject("daily")
            val ds = daily.getJSONArray("time")
            val sr = daily.getJSONArray("sunrise")
            val ss = daily.getJSONArray("sunset")
            for (i in 0 until ds.length()) {
                if (sr.isNull(i) || ss.isNull(i)) continue
                suns.add(DaySun(ds.getString(i), sr.getString(i).substring(11), ss.getString(i).substring(11)))
            }
        } catch (_: Exception) {
        }

        Forecast(city, out, suns)
    }

    /**
     * 查询某城市当前有效的气象预警（中央气象台免费数据）。
     * 拉取全国预警列表，按"城市名出现在标题中"匹配；返回最新一条。
     * 无预警返回 null。网络失败也返回 null（预警是锦上添花，不影响天气主流程）。
     */
    suspend fun alert(city: City): Alert? = withContext(Dispatchers.IO) {
        try {
            val url = "https://www.nmc.cn/rest/findAlarm?pageNo=1&pageSize=1000"
            val json = JSONObject(get(url))
            val arr = json.optJSONObject("data")
                ?.optJSONObject("page")
                ?.optJSONArray("list") ?: return@withContext null
            val key = city.name.removeSuffix("市").removeSuffix("地区").removeSuffix("盟")
            var best: Alert? = null
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val title = o.optString("title")
                // 标题须含城市名（如"新民市"含"新民"），避免同名误匹配
                if (!title.contains(key)) continue
                val signal = Regex("发布(.+?预警信号)").find(title)?.groupValues?.get(1) ?: continue
                val a = Alert(title, signal, o.optString("issuetime"))
                // 列表按发布时间倒序，第一条即最新
                best = a
                break
            }
            best
        } catch (_: Exception) {
            null
        }
    }

    private fun get(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "WearWeather/1.0")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) throw java.io.IOException("HTTP ${resp.code}")
            return resp.body?.string().orEmpty()
        }
    }

    /** 首条显示"现在"，同日显示"HH:mm"，跨日显示"明天/后天 HH:mm" */
    private fun hourLabel(iso: String, index: Int): String {
        if (index == 0) return "现在"
        val hhmm = iso.substring(11, 16)
        val day = iso.substring(0, 10)
        val today = java.time.LocalDate.now(java.time.ZoneId.of("Asia/Shanghai"))
        val d = java.time.LocalDate.parse(day)
        val diff = java.time.temporal.ChronoUnit.DAYS.between(today, d)
        val prefix = when (diff) {
            0L -> ""
            1L -> "明天 "
            2L -> "后天 "
            else -> "${d.monthValue}/${d.dayOfMonth} "
        }
        return prefix + hhmm
    }
}
