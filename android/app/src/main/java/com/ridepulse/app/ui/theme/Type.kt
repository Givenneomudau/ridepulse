package com.ridepulse.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Scale factor applied when the user enables "Larger text" in accessibility settings. */
fun ridePulseTypography(largeText: Boolean): Typography {
    val scale = if (largeText) 1.25f else 1f
    return Typography(
        headlineSmall = TextStyle(fontWeight = FontWeight.Bold, fontSize = 24.sp * scale, lineHeight = 30.sp * scale),
        titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp * scale, lineHeight = 26.sp * scale),
        titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 17.sp * scale, lineHeight = 22.sp * scale),
        bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp * scale, lineHeight = 22.sp * scale),
        bodyMedium = TextStyle(fontWeight = FontWeight.Normal, fontSize = 14.sp * scale, lineHeight = 20.sp * scale),
        labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp * scale, lineHeight = 18.sp * scale),
        labelSmall = TextStyle(fontWeight = FontWeight.Medium, fontSize = 11.sp * scale, lineHeight = 14.sp * scale),
    )
}
