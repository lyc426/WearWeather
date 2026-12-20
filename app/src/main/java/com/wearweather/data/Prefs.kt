package com.wearweather.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** 选中城市与最近一次预报的本地缓存（首次打开无网络也能看到上次结果） */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("weather_pref", Context.MODE_PRIVATE)

    fun saveCity(city: City) {
        sp.edit()
            .putString("city_name", city.name)
            .putString("city_admin", city.admin)
            .putString("city_lat", city.latitude.toString())
            .putString("city_lon", city.longitude.toString())
            .apply()
    }

    fun loadCity(): City? {
        val name = sp.getString("city_name", null) ?: return null
        val lat = sp.getString("city_lat", null)?.toDoubleOrNull() ?: return null
        val lon = sp.getString("city_lon", null)?.toDoubleOrNull() ?: return null
        return City(name, lat, lon, sp.getString("city_admin", "") ?: "")
    }

    fun saveForecast(forecast: Forecast) {
        val arr = JSONArray()
        for (h in forecast.hours) {
            val o = JSONObject()
            o.put("time", h.time)
            o.put("label", h.hourLabel)
            o.put("temp", h.temp)
            o.put("weather", h.weather)
            h.detail?.let { d ->
                val dobj = JSONObject()
                d.aqi?.let { dobj.put("aqi", it) }
                d.pm25?.let { dobj.put("pm25", it) }
                d.uvIndex?.let { dobj.put("uv", it) }
                d.humidity?.let { dobj.put("hum", it) }
                d.dewPoint?.let { dobj.put("dew", it) }
                d.windSpeed?.let { dobj.put("wind", it) }
                d.pressure?.let { dobj.put("pres", it) }
                d.visibility?.let { dobj.put("vis", it) }
                o.put("detail", dobj)
            }
            arr.put(o)
        }
        val sunsArr = JSONArray()
        for (s in forecast.suns) {
            val so = JSONObject()
            so.put("date", s.date)
            so.put("sunrise", s.sunrise)
            so.put("sunset", s.sunset)
            sunsArr.put(so)
        }
        sp.edit()
            .putString("forecast", arr.toString())
            .putString("suns", sunsArr.toString())
            .apply()
    }

    fun loadForecast(): List<HourWeather>? {
        val raw = sp.getString("forecast", null) ?: return null
        return try {
            val arr = JSONArray(raw)
            val out = ArrayList<HourWeather>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val d = o.optJSONObject("detail")
                val detail = if (d != null) HourDetail(
                    aqi = if (d.isNull("aqi")) null else d.optInt("aqi"),
                    pm25 = if (d.isNull("pm25")) null else d.optDouble("pm25").toFloat(),
                    uvIndex = if (d.isNull("uv")) null else d.optDouble("uv").toFloat(),
                    humidity = if (d.isNull("hum")) null else d.optInt("hum"),
                    dewPoint = if (d.isNull("dew")) null else d.optDouble("dew").toFloat(),
                    windSpeed = if (d.isNull("wind")) null else d.optDouble("wind").toFloat(),
                    pressure = if (d.isNull("pres")) null else d.optDouble("pres").toFloat(),
                    visibility = if (d.isNull("vis")) null else d.optDouble("vis").toFloat(),
                ) else null
                out.add(
                    HourWeather(
                        time = o.getString("time"),
                        hourLabel = o.getString("label"),
                        temp = o.getInt("temp"),
                        weather = o.getString("weather"),
                        detail = detail,
                    )
                )
            }
            out.ifEmpty { null }
        } catch (_: Exception) {
            null
        }
    }

    fun loadSuns(): List<DaySun> {
        val raw = sp.getString("suns", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val out = ArrayList<DaySun>(arr.length())
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(DaySun(o.getString("date"), o.getString("sunrise"), o.getString("sunset")))
            }
            out
        } catch (_: Exception) {
            emptyList()
        }
    }
}
