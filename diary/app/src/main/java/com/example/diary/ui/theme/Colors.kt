package com.example.diary.ui.theme

import androidx.compose.ui.graphics.Color

// iOS-inspired minimalist color palette
val White = Color(0xFFFFFFFF)
val LightGray = Color(0xFFF5F5F7)
val MediumGray = Color(0xFFE5E5EA)
val DarkGray = Color(0xFF8E8E93)
val TextColor = Color(0xFF1C1C1E)
val PrimaryBlue = Color(0xFF007AFF)
var PrimaryGreen = Color(0xFF34C759)
val WarningOrange = Color(0xFFFF9500)
var Red = Color(0xFFFF3B30)
val SeparatorGray = Color(0xFFD2D2D7)

// Card background
val CardBackground = Color(0xFFFFFFFF)

// Typography helpers
object Typography {
    val LargeTitle = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontWeight.ExtraBold,
        fontSize = androidx.compose.ui.unit.TextUnit(34f),
        color = TextColor
    )
    val Title1 = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = androidx.compose.ui.unit.TextUnit(28f),
        color = TextColor
    )
    val Title2 = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontWeight.SemiBold,
        fontSize = androidx.compose.ui.unit.TextUnit(22f),
        color = TextColor
    )
    val Body = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontWeight.Regular,
        fontSize = androidx.compose.ui.unit.TextUnit(17f),
        color = TextColor
    )
    val Caption = androidx.compose.ui.text.TextStyle(
        fontFamily = androidx.compose.ui.text.font.FontWeight.Regular,
        fontSize = androidx.compose.ui.unit.TextUnit(13f),
        color = DarkGray
    )
}
