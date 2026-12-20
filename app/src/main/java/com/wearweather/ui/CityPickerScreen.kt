package com.wearweather.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.Chip
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.PositionIndicator
import androidx.wear.compose.material.Scaffold
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.TimeText
import androidx.wear.compose.material.Vignette
import androidx.wear.compose.material.VignettePosition
import androidx.wear.compose.material.scrollAway
import com.wearweather.AppState
import com.wearweather.data.Cities
import com.wearweather.data.City

@Composable
fun CityPickerScreen(app: AppState) {
    val listState = rememberScalingLazyListState()
    var query by remember { mutableStateOf("") }

    // 本地模糊搜索：输入即时过滤，无需网络、无歧义结果
    val isSearching = query.isNotBlank()
    val results = remember(query) { if (isSearching) Cities.search(query) else emptyList() }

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
                Text(
                    text = "选择城市",
                    style = MaterialTheme.typography.title1,
                    color = MaterialTheme.colors.primary,
                )
            }

            item {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = MaterialTheme.colors.onSurface,
                        fontSize = 14.sp,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colors.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .background(
                            MaterialTheme.colors.surface,
                            RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                )
                if (query.isEmpty()) {
                    Text(
                        "输入城市名，如 南京",
                        style = MaterialTheme.typography.caption3,
                        color = MaterialTheme.colors.onSurfaceVariant,
                    )
                }
            }

            if (isSearching) {
                item {
                    Text(
                        text = if (results.isEmpty()) "未找到匹配城市" else "搜索结果（${results.size}）",
                        style = MaterialTheme.typography.caption2,
                        color = MaterialTheme.colors.onSurfaceVariant,
                    )
                }
                items(results, key = { "${it.name}-${it.admin}" }) { city ->
                    CityChip(city, app)
                }
            } else {
                item {
                    Text(
                        text = "热门城市",
                        style = MaterialTheme.typography.caption2,
                        color = MaterialTheme.colors.onSurfaceVariant,
                    )
                }
                items(Cities.builtin, key = { "${it.name}-${it.admin}" }) { city ->
                    CityChip(city, app)
                }
            }
        }
    }
}

@Composable
private fun CityChip(city: City, app: AppState) {
    Chip(
        onClick = { app.selectCity(city) },
        label = { Text(city.displayName, maxLines = 1) },
    )
}
