package com.alkisstam.taskbar.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.sp

private val Baseline = Typography()

// Titles and tab labels sit on glass, where regular weights wash out. Small text runs a step larger
// than Material's, with tighter tracking so labels in narrow tiles stay about as wide.
val Typography = Typography(
    headlineMedium = Baseline.headlineMedium.copy(lineBreak = LineBreak.Heading),
    titleLarge = Baseline.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = Baseline.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = Baseline.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = Baseline.bodyLarge.copy(letterSpacing = 0.15.sp),
    bodySmall = Baseline.bodySmall.copy(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp,
        lineBreak = LineBreak.Paragraph
    ),
    labelMedium = Baseline.labelMedium.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = Baseline.labelSmall.copy(fontSize = 12.sp, letterSpacing = 0.1.sp)
)

val TileBadgeTextStyle = Typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 12.sp)
