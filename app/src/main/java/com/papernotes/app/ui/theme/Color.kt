package com.papernotes.app.ui.theme

import androidx.compose.ui.graphics.Color

/** 纸墨编辑风：暖纸、墨黑、朱砂。不使用通用 AI 渐变。 */
object LightPalette {
    val paper = Color(0xFFF6F1E7)      // 页面底色：米黄纸
    val surface = Color(0xFFFFFDF7)    // 卡片：纸面
    val ink = Color(0xFF1E1A15)        // 墨：主文字
    val muted = Color(0xFF6F6558)      // 次要文字
    val line = Color(0xFFE3DACA)       // 分隔线/描边
    val accent = Color(0xFFB0432B)     // 朱砂：印章/主按钮
    val accentSoft = Color(0xFFF4DED5) // 朱砂浅底：选中/标签
    val success = Color(0xFF2E6B4F)    // 已保存/置顶
    val danger = Color(0xFFA12B2B)     // 删除
}

object DarkPalette {
    val paper = Color(0xFF131210)
    val surface = Color(0xFF1D1A15)
    val ink = Color(0xFFEDE5D7)
    val muted = Color(0xFFA79D8D)
    val line = Color(0xFF353027)
    val accent = Color(0xFFE2876B)
    val accentSoft = Color(0xFF3B241C)
    val success = Color(0xFF7FC39D)
    val danger = Color(0xFFE08A8A)
}

fun paperLightScheme() = androidx.compose.material3.lightColorScheme(
    primary = LightPalette.accent,
    onPrimary = Color.White,
    primaryContainer = LightPalette.accentSoft,
    onPrimaryContainer = LightPalette.ink,
    secondary = LightPalette.ink,
    onSecondary = Color.White,
    background = LightPalette.paper,
    onBackground = LightPalette.ink,
    surface = LightPalette.surface,
    onSurface = LightPalette.ink,
    surfaceVariant = LightPalette.line,
    onSurfaceVariant = LightPalette.muted,
    outline = LightPalette.line,
    error = LightPalette.danger,
    onError = Color.White,
    tertiary = LightPalette.success,
)

fun paperDarkScheme() = androidx.compose.material3.darkColorScheme(
    primary = DarkPalette.accent,
    onPrimary = Color(0xFF1A0E09),
    primaryContainer = DarkPalette.accentSoft,
    onPrimaryContainer = DarkPalette.ink,
    secondary = DarkPalette.ink,
    onSecondary = Color.White,
    background = DarkPalette.paper,
    onBackground = DarkPalette.ink,
    surface = DarkPalette.surface,
    onSurface = DarkPalette.ink,
    surfaceVariant = DarkPalette.line,
    onSurfaceVariant = DarkPalette.muted,
    outline = DarkPalette.line,
    error = DarkPalette.danger,
    onError = Color(0xFF1A0808),
    tertiary = DarkPalette.success,
)
