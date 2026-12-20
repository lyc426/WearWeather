package com.wearweather.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Card
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import androidx.wear.compose.material.scrollAway
import com.wearweather.AppState
import com.wearweather.data.HourWeather

/** 时段详情：空气质量/气象详情 + 每日日出日落 */
@Composable
fun DetailScreen(app: AppState, hour: HourWeather) {
    val suns by app.suns.collectAsState()
    val listState = rememberScalingLazyListState()

    Scaffold(
        timeText = { TimeText(modifier = Modifier.scrollAway(listState)) },
        vignette = { Vignette(vignettePosition = VignettePosition.TopAndBottom) },
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) },
    ) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            autoCentering = androidx.wear.compose.foundation.lazy.AutoCenteringParams(itemIndex = 0),
        ) {
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = hour.hourLabel,
                        style = MaterialTheme.typography.title1,
                        color = MaterialTheme.colors.primary,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${hour.temp}°C  ${hour.weather}",
                        style = MaterialTheme.typography.body1,
                        color = MaterialTheme.colors.onSurface,
                    )
                }
            }

            item {
                Text(
                    text = "空气质量与气象",
                    style = MaterialTheme.typography.caption2,
                    color = MaterialTheme.colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
            }

            val d = hour.detail
            if (d == null) {
                item {
                    Text(
                        text = "该时段暂无详情数据",
                        style = MaterialTheme.typography.caption1,
                        color = MaterialTheme.colors.onSurfaceVariant,
                    )
                }
            } else {
                item {
                    DetailCard(
                        listOf(
                            "空气质量指数" to fmtInt(d.aqi),
                            "PM2.5" to fmtFloat(d.pm25, 0, " μg/m³"),
                            "紫外线指数" to fmtFloat(d.uvIndex, 1, ""),
                            "湿度" to fmtInt(d.humidity, "%"),
                            "露点" to fmtFloat(d.dewPoint, 0, "°C"),
                            "风" to fmtFloat(d.windSpeed, 0, " km/h"),
                            "气压" to fmtFloat(d.pressure, 0, " hPa"),
                            "能见度" to fmtVisibility(d.visibility),
                        ),
                    )
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "日出日落",
                    style = MaterialTheme.typography.caption2,
                    color = MaterialTheme.colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
            }

            if (suns.isEmpty()) {
                item {
                    Text(
                        text = "暂无日出日落数据",
                        style = MaterialTheme.typography.caption1,
                        color = MaterialTheme.colors.onSurfaceVariant,
                    )
                }
            } else {
                items(suns, key = { it.date }) { s ->
                    SunRow(s.date, s.sunrise, s.sunset)
                }
            }
        }
    }
}

@Composable
private fun DetailCard(rows: List<Pair<String, String>>) {
    Card(onClick = {}, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            rows.forEachIndexed { idx, (label, value) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.caption1,
                        color = MaterialTheme.colors.onSurfaceVariant,
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.body1.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colors.onSurface,
                        textAlign = TextAlign.End,
                    )
                }
                if (idx != rows.lastIndex) Spacer(Modifier.height(2.dp))
            }
        }
    }
}

@Composable
private fun SunRow(date: String, sunrise: String, sunset: String) {
    Card(onClick = {}, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = date.substring(5).replace('-', '/'),
                style = MaterialTheme.typography.caption1,
                color = MaterialTheme.colors.onSurfaceVariant,
            )
            Text(
                text = "↑$sunrise  ↓$sunset",
                style = MaterialTheme.typography.caption1,
                color = MaterialTheme.colors.onSurface,
            )
        }
    }
}

private fun fmtInt(v: Int?, suffix: String = ""): String =
    if (v == null) "—" else "$v$suffix"

private fun fmtFloat(v: Float?, digits: Int, suffix: String): String =
    if (v == null) "—" else String.format("%." + digits + "f", v) + suffix

private fun fmtVisibility(v: Float?): String =
    if (v == null) "—" else String.format("%.1f km", v / 1000f)
