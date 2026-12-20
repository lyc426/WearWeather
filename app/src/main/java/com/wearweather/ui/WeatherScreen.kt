package com.wearweather.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Card
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import androidx.wear.compose.material.scrollAway
import com.wearweather.AppState
import com.wearweather.data.Alert
import com.wearweather.data.HourWeather

@Composable
fun WeatherScreen(app: AppState) {
    val city by app.city.collectAsState()
    val hours by app.hours.collectAsState()
    val alert by app.alert.collectAsState()
    val loading by app.loading.collectAsState()
    val error by app.error.collectAsState()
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
            // 预警公告栏：有预警时置顶显示；红色半透明渐变 + 玻璃反光，无预警则完全隐藏
            if (alert != null) {
                item { AlertBanner(alert!!) }
            }

            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = city.displayName,
                        style = MaterialTheme.typography.title1,
                        color = MaterialTheme.colors.primary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "未来 16 天逐时天气",
                        style = MaterialTheme.typography.caption3,
                        color = MaterialTheme.colors.onSurfaceVariant,
                    )
                }
            }

            item {
                Chip(
                    onClick = { app.push(com.wearweather.Screen.CityPicker) },
                    label = { Text("切换城市") },
                )
                Spacer(Modifier.height(4.dp))
            }

            if (error != null) {
                item {
                    Card(onClick = { app.refresh() }) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(text = error ?: "", color = MaterialTheme.colors.onSurface)
                            Spacer(Modifier.height(6.dp))
                            Text("点击重试", style = MaterialTheme.typography.caption2, color = MaterialTheme.colors.primary)
                        }
                    }
                }
            }

            if (loading && hours.isEmpty()) {
                item {
                    Spacer(Modifier.height(12.dp))
                    CircularProgressIndicator()
                }
            }

            items(hours, key = { it.time }) { h ->
                HourRow(h, app)
            }

            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "数据：Open-Meteo",
                    style = MaterialTheme.typography.caption3,
                    color = MaterialTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HourRow(h: HourWeather, app: AppState) {
    Card(
        onClick = { app.push(com.wearweather.Screen.Detail(h)) },
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            Text(
                text = h.hourLabel,
                style = MaterialTheme.typography.caption1,
                color = MaterialTheme.colors.onSurfaceVariant,
                modifier = Modifier.width(90.dp),
                maxLines = 1,
            )
            Text(
                text = "${h.temp}°C",
                style = MaterialTheme.typography.body1.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colors.primary,
                modifier = Modifier.width(52.dp),
                textAlign = TextAlign.Start,
                maxLines = 1,
            )
            Text(
                text = h.weather,
                style = MaterialTheme.typography.body1,
                color = MaterialTheme.colors.onSurface,
                maxLines = 1,
            )
        }
    }
}

/**
 * 预警公告栏：红色半透明渐变底 + 顶部白色高光形成玻璃反光质感（非纯红），
 * 圆角卡片，⚠ 图标 + 预警文本。Scaffold 的 Vignette 仍覆盖全屏，边缘渐晕保留。
 */
@Composable
private fun AlertBanner(alert: Alert) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xCCB3261E), // 顶部亮红（半透明）
                        Color(0xE68B0000), // 底部深红（半透明）
                    )
                ),
                shape = shape,
            )
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x33FFFFFF), // 左上玻璃高光
                        Color(0x00FFFFFF), // 右下透明
                    )
                ),
                shape = shape,
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "⚠",
                fontSize = 18.sp,
                color = Color(0xFFFFFFFF),
            )
            Spacer(Modifier.width(8.dp))
            Column {
                Text(
                    text = "气象预警",
                    style = MaterialTheme.typography.caption2,
                    color = Color(0xFFFFCDD2),
                )
                Text(
                    text = alert.display,
                    style = MaterialTheme.typography.body1,
                    color = Color(0xFFFFFFFF),
                    maxLines = 3,
                )
            }
        }
    }
    Spacer(Modifier.height(6.dp))
}
